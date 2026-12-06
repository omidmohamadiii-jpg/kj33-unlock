import 'dart:async';
import 'dart:convert';
import 'dart:io';

import 'package:flutter/services.dart';

import '../models/models.dart';
import 'log_service.dart';

/// Detects a ZLT KJ33 modem on the current machine.
///
/// Windows: PowerShell `Get-PnpDevice` for USB, `adb devices`, and HTTP
/// reachability of the modem web admin (192.168.0.1 / 192.168.1.1).
/// Android: USB host API via a platform channel + the same HTTP checks.
/// No step pretends to find a device it did not actually see.
class DeviceDetector {
  static const _usbChannel = MethodChannel('kj33_unlock/usb');

  static const List<String> gatewayCandidates = [
    '192.168.0.1',
    '192.168.1.1',
  ];

  static const List<String> webAdminPaths = [
    '/',
    '/index.html',
    '/login.html',
    '/api/deviceinfo',
    '/goform/getStatus',
  ];

  final LogService _log = LogService.instance;

  Future<List<String>> detectUsbWindows() async {
    if (!Platform.isWindows) return <String>[];
    try {
      final r = await Process.run('powershell', [
        '-NoProfile',
        '-Command',
        "Get-PnpDevice -PresentOnly | Where-Object { \$_.FriendlyName -match 'Unisoc|Spreadtrum|SPD|ADB|Modem|Qualcomm|ZLT' } | Select-Object -ExpandProperty FriendlyName",
      ]).timeout(const Duration(seconds: 25));
      final lines = (r.stdout as String)
          .split('\n')
          .map((e) => e.trim())
          .where((e) => e.isNotEmpty)
          .toList();
      _log.log('USB', 'Windows PnP matches: ${lines.length}');
      return lines;
    } catch (e) {
      _log.log('USB', 'Windows USB scan failed: $e');
      return <String>[];
    }
  }

  Future<List<String>> detectUsbAndroid() async {
    if (!Platform.isAndroid) return <String>[];
    try {
      final List<dynamic>? devs =
          await _usbChannel.invokeMethod<List<dynamic>>('listUsbDevices');
      final list = (devs ?? []).map((e) => e.toString()).toList();
      _log.log('USB', 'Android USB host devices: ${list.length}');
      return list;
    } on PlatformException catch (e) {
      _log.log('USB', 'Android USB host API unavailable: ${e.message}');
      return <String>[];
    }
  }

  Future<List<String>> detectAdb() async {
    if (!Platform.isWindows && !Platform.isLinux && !Platform.isMacOS) {
      return <String>[];
    }
    try {
      final r = await Process.run(
        'adb',
        ['devices', '-l'],
      ).timeout(const Duration(seconds: 15));
      final lines = (r.stdout as String)
          .split('\n')
          .map((e) => e.trim())
          .where((e) => e.isNotEmpty && !e.startsWith('List of devices'))
          .toList();
      _log.log('ADB', 'adb devices: ${lines.length}');
      return lines;
    } catch (e) {
      _log.log('ADB', 'adb not available: $e');
      return <String>[];
    }
  }

  /// GET one URL with a short timeout. Returns (status, first 400 chars).
  Future<(int?, String)> httpGet(String url) async {
    final client = HttpClient()
      ..connectionTimeout = const Duration(seconds: 5);
    try {
      final req = await client.getUrl(Uri.parse(url));
      final resp = await req.close().timeout(const Duration(seconds: 5));
      final body =
          await resp.transform(utf8.decoder).join().timeout(const Duration(seconds: 5));
      return (resp.statusCode, body.substring(0, body.length.clamp(0, 400)));
    } catch (e) {
      return (null, e.toString());
    } finally {
      client.close(force: true);
    }
  }

  /// POST a form to a URL. Returns (status, first 400 chars of body).
  Future<(int?, String)> httpPostForm(
      String url, Map<String, String> fields) async {
    final client = HttpClient()
      ..connectionTimeout = const Duration(seconds: 5);
    try {
      final req = await client.postUrl(Uri.parse(url));
      req.headers.contentType =
          ContentType('application', 'x-www-form-urlencoded');
      req.write(Uri(queryParameters: fields).query);
      final resp = await req.close().timeout(const Duration(seconds: 5));
      final body =
          await resp.transform(utf8.decoder).join().timeout(const Duration(seconds: 5));
      return (resp.statusCode, body.substring(0, body.length.clamp(0, 400)));
    } catch (e) {
      return (null, e.toString());
    } finally {
      client.close(force: true);
    }
  }

  /// Full detection pass. Never throws; missing pieces are reported as such.
  Future<DeviceInfo> detect() async {
    _log.log('DETECT', 'Starting device detection…');
    final usb = Platform.isWindows
        ? await detectUsbWindows()
        : await detectUsbAndroid();
    final adb = await detectAdb();

    String? gateway;
    bool webOk = false;
    String? firmware;
    String? imei;
    String? carrier;
    LockStatus lock = LockStatus.unknown;

    for (final host in gatewayCandidates) {
      final (status, body) = await httpGet('http://$host/');
      if (status != null) {
        gateway = host;
        webOk = true;
        _log.log('WEB', '$host/ -> HTTP $status');
        final fw = RegExp(r'KJ33|ZLT|firmware[^<]{0,40}', caseSensitive: false)
            .firstMatch(body);
        if (fw != null) {
          _log.log('WEB', 'Web admin looks like a ZLT device: ${fw.group(0)}');
        }
        break;
      } else {
        _log.log('WEB', '$host/ unreachable: $body');
      }
    }

    if (gateway != null) {
      // Best-effort info endpoints (read-only).
      for (final path in ['/api/deviceinfo', '/goform/getStatus']) {
        final (status, body) = await httpGet('http://$gateway$path');
        if (status == 200) {
          _log.log('WEB', '$path -> $body');
          firmware ??= _extract(body, ['firmware', 'sw_version', 'version']);
          imei ??= _extract(body, ['imei']);
          carrier ??= _extract(body, ['carrier', 'operator']);
          final lockVal = _extract(body, ['simlock', 'lock', 'locked']);
          if (lockVal != null) {
            lock = lockVal == '1' || lockVal.toLowerCase() == 'true'
                ? LockStatus.locked
                : LockStatus.unlocked;
          }
        }
      }
    }

    final info = DeviceInfo(
      imei: imei,
      firmwareVersion: firmware,
      carrier: carrier,
      lockStatus: lock,
      gatewayIp: gateway,
      usbPresent: usb.isNotEmpty,
      adbPresent: adb.isNotEmpty,
      webAdminReachable: webOk,
      usbDevices: usb,
      adbDevices: adb,
    );
    _log.log('DETECT',
        'Done: usb=${usb.length} adb=${adb.length} web=${webOk ? gateway : 'none'}');
    return info;
  }

  String? _extract(String body, List<String> keys) {
    for (final key in keys) {
      final m = RegExp('"$key"\\s*:\\s*"?([^",}]{1,60})"?',
              caseSensitive: false)
          .firstMatch(body);
      if (m != null) return m.group(1)?.trim();
      final m2 = RegExp('$key=([^&\\s]{1,60})', caseSensitive: false)
          .firstMatch(body);
      if (m2 != null) return m2.group(1)?.trim();
    }
    return null;
  }
}
