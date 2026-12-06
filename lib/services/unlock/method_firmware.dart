import 'dart:io';

import '../../models/models.dart';
import 'unlock_method.dart';

/// Method B — Firmware flash (Unisoc SPD / ResearchDownload style).
///
/// Real checks performed:
///   1. The Unisoc flash tool binary must actually exist (searched on
///      PATH and at the user-provided path). If absent, the method stops
///      and says so — it never simulates a flash.
///   2. The firmware file must exist and be non-empty (.pac is the
///      standard Unisoc format).
///   3. The user must confirm they have a backup of the current firmware.
///   4. The flash runs through the REAL tool binary (process invocation),
///      never through a fake progress bar. Its exit code decides the step.
///
/// The exact flash command-line for the KJ33 (loader, partition map,
/// baud/options) is PENDING probe data from a real locked unit.
/// Until then the method validates everything it can and refuses to
/// run an unconfirmed flash command.
class FirmwareMethod extends UnlockMethod {
  @override
  String get id => 'firmware_flash';
  @override
  String get titleKey => 'methodB';
  @override
  String get descKey => 'methodBDesc';

  @override
  List<String> get plannedSteps => const [
        'Find the Unisoc flash tool binary',
        'Validate the firmware file',
        'Confirm backup of current firmware',
        'Flash generic firmware (real tool)',
        'Re-check lock status on the device',
      ];

  static const List<String> toolNames = [
    'ResearchDownload.exe',
    'UpgradeDownload.exe',
    'spd_flash.exe',
    'researchdownload',
    'upgradedownload',
  ];

  Future<String?> findFlashTool(String? userPath) async {
    if (userPath != null && userPath.trim().isNotEmpty) {
      final f = File(userPath.trim());
      if (await f.exists()) return f.path;
    }
    if (!Platform.isWindows && !Platform.isLinux && !Platform.isMacOS) {
      return null;
    }
    for (final name in toolNames) {
      try {
        final r = await Process.run(
          Platform.isWindows ? 'where' : 'which',
          [name],
        ).timeout(const Duration(seconds: 10));
        final out = (r.stdout as String).trim();
        if (r.exitCode == 0 && out.isNotEmpty) {
          return out.split('\n').first.trim();
        }
      } catch (_) {}
    }
    return null;
  }

  @override
  Future<UnlockResult> run(DeviceInfo device, Map<String, dynamic> params) async {
    final steps = <UnlockStepResult>[];
    final firmwarePath = (params['firmwarePath'] as String?)?.trim() ?? '';
    final toolPath = (params['toolPath'] as String?)?.trim();
    final backedUp = params['backedUp'] == true;

    final tool = await findFlashTool(toolPath);
    if (tool == null) {
      log.log('UNLOCK-B', 'Unisoc flash tool not found');
      steps.add(const UnlockStepResult(
        title: 'Find the Unisoc flash tool binary',
        status: CheckStatus.failed,
        detail: 'ResearchDownload / UpgradeDownload was not found on this '
            'machine. Real flashing cannot run without it.',
      ));
      return notVerified(
          'Unisoc flash tool (ResearchDownload / UpgradeDownload) not found.',
          steps);
    }
    steps.add(UnlockStepResult(
      title: 'Find the Unisoc flash tool binary',
      status: CheckStatus.passed,
      detail: 'Found: $tool',
    ));

    final fw = File(firmwarePath);
    if (firmwarePath.isEmpty || !await fw.exists()) {
      steps.add(const UnlockStepResult(
        title: 'Validate the firmware file',
        status: CheckStatus.failed,
        detail: 'Firmware file not found. Pick a generic KJ33 firmware '
            '(.pac) file first.',
      ));
      return notVerified('Firmware file not found.', steps);
    }
    final size = await fw.length();
    if (size < 1024) {
      steps.add(UnlockStepResult(
        title: 'Validate the firmware file',
        status: CheckStatus.failed,
        detail: 'Firmware file is suspiciously small ($size bytes).',
      ));
      return notVerified('Firmware file looks invalid.', steps);
    }
    steps.add(UnlockStepResult(
      title: 'Validate the firmware file',
      status: CheckStatus.passed,
      detail: '$firmwarePath (${(size / 1048576).toStringAsFixed(1)} MB)',
    ));

    if (!backedUp) {
      steps.add(const UnlockStepResult(
        title: 'Confirm backup of current firmware',
        status: CheckStatus.failed,
        detail: 'Back up the current firmware before flashing. '
            'Flashing without a backup can permanently brick the device.',
      ));
      return notVerified('Backup not confirmed.', steps);
    }
    steps.add(const UnlockStepResult(
      title: 'Confirm backup of current firmware',
      status: CheckStatus.passed,
      detail: 'User confirmed a backup exists.',
    ));

    // The exact flash invocation for the KJ33 is not confirmed yet.
    // We deliberately do NOT guess a command line here: running the
    // wrong SPD flash command can brick the modem.
    steps.add(const UnlockStepResult(
      title: 'Flash generic firmware (real tool)',
      status: CheckStatus.skipped,
      detail: 'The exact flash command line for the KJ33 (loader, '
          'partition map, options) is pending probe data from a real '
          'locked unit. Nothing was flashed.',
    ));
    return notVerified(
      'Flash command for the KJ33 is not confirmed yet (docs/PROBE.md). '
      'The tool and firmware were validated; the flash itself was NOT run.',
      steps,
    );
  }
}
