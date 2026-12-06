import '../models/models.dart';
import 'device_detector.dart';
import 'log_service.dart';

/// Read-only diagnostic probe — the Dart port of the original probe.py.
///
/// It checks, in order:
///   1. USB devices (Windows PnP / Android USB host)
///   2. ADB devices
///   3. Gateway scan (192.168.0.1 / 192.168.1.1)
///   4. Web-admin endpoints: /, /index.html, /login.html,
///      /api/deviceinfo, /goform/getStatus
///
/// The probe changes NOTHING on the modem. Every check reports its real
/// result; a check that cannot run on this platform is marked "skipped".
class ProbeService {
  final DeviceDetector _detector = DeviceDetector();
  final LogService _log = LogService.instance;

  Future<ProbeResult> run() async {
    final started = DateTime.now();
    final checks = <ProbeCheck>[];
    _log.log('PROBE', 'Probe started (read-only)');

    // 1. USB
    checks.add(const ProbeCheck(
        name: 'usb', status: CheckStatus.running, detail: ''));
    final usb = await _detector.detectUsbWindows().then((v) async =>
        v.isEmpty ? await _detector.detectUsbAndroid() : v);
    checks[checks.length - 1] = ProbeCheck(
      name: 'usb',
      status: usb.isEmpty ? CheckStatus.failed : CheckStatus.passed,
      detail: usb.isEmpty
          ? 'No matching USB device found (Unisoc / SPD / ADB / modem)'
          : usb.join('\n'),
    );
    _log.log('PROBE', 'USB: ${usb.length} device(s)');

    // 2. ADB
    final adb = await _detector.detectAdb();
    checks.add(ProbeCheck(
      name: 'adb',
      status: adb.isEmpty ? CheckStatus.failed : CheckStatus.passed,
      detail: adb.isEmpty
          ? 'No ADB device attached (or adb not installed)'
          : adb.join('\n'),
    ));
    _log.log('PROBE', 'ADB: ${adb.length} device(s)');

    // 3. Gateway scan
    String? gateway;
    final gwDetails = <String>[];
    for (final host in DeviceDetector.gatewayCandidates) {
      final (status, _) = await _detector.httpGet('http://$host/');
      if (status != null) {
        gateway = host;
        gwDetails.add('$host — HTTP $status');
      } else {
        gwDetails.add('$host — unreachable');
      }
    }
    checks.add(ProbeCheck(
      name: 'gateway',
      status: gateway != null ? CheckStatus.passed : CheckStatus.failed,
      detail: gwDetails.join('\n'),
    ));
    _log.log('PROBE', 'Gateway: ${gateway ?? 'none'}');

    // 4. Web-admin endpoints
    final epDetails = <String>[];
    var anyEndpointOk = false;
    if (gateway != null) {
      for (final path in DeviceDetector.webAdminPaths) {
        final (status, body) =
            await _detector.httpGet('http://$gateway$path');
        if (status != null) {
          anyEndpointOk = true;
          epDetails.add('$path — HTTP $status :: ${_short(body)}');
        } else {
          epDetails.add('$path — error');
        }
      }
    } else {
      epDetails.add('Skipped — no gateway reachable');
    }
    checks.add(ProbeCheck(
      name: 'webAdmin',
      status: gateway == null
          ? CheckStatus.skipped
          : (anyEndpointOk ? CheckStatus.passed : CheckStatus.failed),
      detail: epDetails.join('\n'),
    ));

    final device = await _detector.detect();
    _log.log('PROBE',
        'Probe finished: ${checks.where((c) => c.status == CheckStatus.passed).length}/${checks.length} passed');
    return ProbeResult(
      startedAt: started,
      finishedAt: DateTime.now(),
      checks: checks,
      device: device,
    );
  }

  String _short(String s) {
    final one = s.replaceAll(RegExp(r'\s+'), ' ').trim();
    return one.length > 90 ? '${one.substring(0, 90)}…' : one;
  }
}
