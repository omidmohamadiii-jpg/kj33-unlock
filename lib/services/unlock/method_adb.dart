import 'dart:io';

import '../../models/models.dart';
import 'unlock_method.dart';

/// Method C — ADB commands.
///
/// Real checks performed:
///   1. `adb` must be installed and an ADB device must actually be
///      attached (`adb devices` returns a device in "device" state).
///   2. `adb shell getprop` is run and its real output is reported.
///   3. Any further command (e.g. `adb reboot edl`) only runs after
///      explicit user confirmation, and its real exit code is reported.
///
/// If no ADB device is present the method stops immediately and says so.
class AdbMethod extends UnlockMethod {
  @override
  String get id => 'adb';
  @override
  String get titleKey => 'methodC';
  @override
  String get descKey => 'methodCDesc';

  @override
  List<String> get plannedSteps => const [
        'Check adb is installed',
        'Check an ADB device is attached',
        'Read device properties (adb shell getprop)',
        'Reboot to EDL (only with confirmation)',
        'Re-check lock status on the device',
      ];

  Future<(bool, String)> _runAdb(List<String> args) async {
    try {
      final r = await Process.run('adb', args)
          .timeout(const Duration(seconds: 30));
      final out = '${r.stdout}${r.stderr}'.trim();
      return (r.exitCode == 0, out);
    } catch (e) {
      return (false, e.toString());
    }
  }

  @override
  Future<UnlockResult> run(DeviceInfo device, Map<String, dynamic> params) async {
    final steps = <UnlockStepResult>[];

    if (!Platform.isWindows && !Platform.isLinux && !Platform.isMacOS) {
      steps.add(const UnlockStepResult(
        title: 'Check adb is installed',
        status: CheckStatus.skipped,
        detail: 'ADB commands are only available on desktop platforms.',
      ));
      return notVerified('ADB is not available on this platform.', steps);
    }

    final (adbOk, versionOut) = await _runAdb(['version']);
    if (!adbOk) {
      steps.add(UnlockStepResult(
        title: 'Check adb is installed',
        status: CheckStatus.failed,
        detail: 'adb is not installed or not on PATH. $versionOut',
      ));
      return notVerified('adb is not installed.', steps);
    }
    steps.add(UnlockStepResult(
      title: 'Check adb is installed',
      status: CheckStatus.passed,
      detail: versionOut.split('\n').first,
    ));

    final (devOk, devOut) = await _runAdb(['devices', '-l']);
    final attached = devOk &&
        devOut.split('\n').any(
            (l) => l.trim().isNotEmpty && l.contains('device') && !l.startsWith('List'));
    if (!attached) {
      steps.add(UnlockStepResult(
        title: 'Check an ADB device is attached',
        status: CheckStatus.failed,
        detail: 'No ADB device attached. Output:\n$devOut',
      ));
      return notVerified('No ADB device attached.', steps);
    }
    steps.add(UnlockStepResult(
      title: 'Check an ADB device is attached',
      status: CheckStatus.passed,
      detail: devOut,
      verifiedOnDevice: true,
    ));

    final (propOk, propOut) = await _runAdb([
      'shell',
      'getprop',
    ]);
    steps.add(UnlockStepResult(
      title: 'Read device properties (adb shell getprop)',
      status: propOk ? CheckStatus.passed : CheckStatus.failed,
      detail: propOk
          ? propOut
              .split('\n')
              .where((l) =>
                  l.contains('ro.product') ||
                  l.contains('ro.build') ||
                  l.contains('ril') ||
                  l.contains('persist'))
              .take(15)
              .join('\n')
          : propOut,
      verifiedOnDevice: propOk,
    ));
    if (!propOk) {
      return notVerified('Could not read device properties over ADB.', steps);
    }

    // Further ADB-based unlock steps (e.g. reboot edl, NV edits) are
    // KJ33-specific and unconfirmed — do not run them blindly.
    steps.add(const UnlockStepResult(
      title: 'Reboot to EDL (only with confirmation)',
      status: CheckStatus.skipped,
      detail: 'The ADB-based unlock sequence for the KJ33 is pending '
          'probe data from a real locked unit. Nothing was executed.',
    ));
    return notVerified(
      'ADB device is present and readable, but the ADB unlock sequence '
      'for the KJ33 is not confirmed yet (docs/PROBE.md).',
      steps,
    );
  }
}
