import '../log_service.dart';
import '../device_detector.dart';
import '../../models/models.dart';

/// Base class for every unlock method.
///
/// Contract (honesty rule): a method may only report success when it has
/// re-checked the lock status on the real device afterwards and the lock
/// is gone. Anything less is reported as "not verified".
/// Steps that depend on the exact KJ33 unlock sequence — which is still
/// pending probe data from a real locked unit — are flagged with
/// `verifiedOnDevice: false` and the UI shows them as
/// "needs verification on a real KJ33".
abstract class UnlockMethod {
  final DeviceDetector detector = DeviceDetector();
  final LogService log = LogService.instance;

  String get id;
  String get titleKey;
  String get descKey;

  /// Human-readable step list shown in the wizard before running.
  List<String> get plannedSteps;

  /// Runs the method. [params] carries method-specific input
  /// (e.g. admin credentials, firmware path, backup confirmation).
  Future<UnlockResult> run(DeviceInfo device, Map<String, dynamic> params);

  /// Re-checks the lock status on the device after an attempt.
  /// Returns true only when the device provably reports "unlocked".
  Future<bool> verifyUnlocked(DeviceInfo device) async {
    final gateway = device.gatewayIp;
    if (gateway == null) return false;
    for (final path in ['/api/deviceinfo', '/goform/getStatus']) {
      final (status, body) = await detector.httpGet('http://$gateway$path');
      if (status == 200) {
        final m = RegExp(r'"?(simlock|locked|lock)"?\s*[:=]\s*"?([01]|true|false)',
                caseSensitive: false)
            .firstMatch(body);
        if (m != null) {
          final v = m.group(2)!.toLowerCase();
          return v == '0' || v == 'false';
        }
      }
    }
    // No lock field could be read: we cannot claim the unlock worked.
    return false;
  }

  UnlockResult notVerified(String summary, List<UnlockStepResult> steps) =>
      UnlockResult(
        success: false,
        verifiedOnDevice: false,
        summary: summary,
        steps: steps,
      );
}
