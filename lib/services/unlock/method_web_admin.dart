import '../../models/models.dart';
import 'unlock_method.dart';

/// Method A — Web-admin super-admin.
///
/// Real checks performed:
///   1. The modem web admin must be reachable (gateway from detection).
///   2. Login is attempted with the credentials the user enters
///      (POST to the login endpoint; success = HTTP 200 + a session
///      indicator — the exact success marker is KJ33-firmware specific).
///   3. Lock status is read from /api/deviceinfo or /goform/getStatus.
///   4. Enabling super-admin is attempted only through the admin UI
///      endpoints that the probe actually observed.
///
/// Status: the exact login endpoint + super-admin switch for the KJ33
/// firmware revisions in the field is PENDING probe data from a real
/// locked unit. Until then every step is reported honestly and the
/// method never claims success without a post-run lock re-check.
class WebAdminMethod extends UnlockMethod {
  @override
  String get id => 'web_admin';
  @override
  String get titleKey => 'methodA';
  @override
  String get descKey => 'methodADesc';

  @override
  List<String> get plannedSteps => const [
        'Reach web admin (192.168.0.1 / 192.168.1.1)',
        'Log in with admin credentials',
        'Read SIM-lock status',
        'Enable super-admin features',
        'Re-check lock status on the device',
      ];

  @override
  Future<UnlockResult> run(DeviceInfo device, Map<String, dynamic> params) async {
    final steps = <UnlockStepResult>[];
    final gateway = device.gatewayIp;
    final user = (params['username'] as String?)?.trim() ?? '';
    final pass = (params['password'] as String?)?.trim() ?? '';

    if (gateway == null) {
      log.log('UNLOCK-A', 'No gateway reachable — cannot start');
      steps.add(const UnlockStepResult(
        title: 'Reach web admin',
        status: CheckStatus.failed,
        detail: 'No modem gateway reachable (192.168.0.1 / 192.168.1.1).',
      ));
      return notVerified('Web admin is not reachable.', steps);
    }
    steps.add(UnlockStepResult(
      title: 'Reach web admin',
      status: CheckStatus.passed,
      detail: 'Gateway $gateway is reachable.',
      verifiedOnDevice: true,
    ));

    if (user.isEmpty || pass.isEmpty) {
      steps.add(const UnlockStepResult(
        title: 'Log in with admin credentials',
        status: CheckStatus.failed,
        detail: 'Admin username/password are required.',
      ));
      return notVerified('Admin credentials are required.', steps);
    }

    // Try the common ZLT login endpoints. Success detection is strict:
    // we need a session cookie or a 200 with a "success" marker.
    // The exact endpoint varies by firmware — this is one of the items
    // pending confirmation from a real locked KJ33 (see docs/PROBE.md).
    var loggedIn = false;
    String loginDetail = '';
    for (final path in ['/goform/login', '/login', '/api/login']) {
      final (status, body) = await detector.httpPostForm(
        'http://$gateway$path',
        {'username': user, 'password': pass, 'user': user, 'pwd': pass},
      );
      loginDetail = '$path -> HTTP ${status ?? 'error'}';
      log.log('UNLOCK-A', loginDetail);
      if (status == 200 &&
          (body.toLowerCase().contains('success') ||
              body.toLowerCase().contains('ok') ||
              body.toLowerCase().contains('session'))) {
        loggedIn = true;
        break;
      }
      if (status == 200 && !body.toLowerCase().contains('fail') &&
          !body.toLowerCase().contains('error')) {
        // Ambiguous 200: do NOT treat as success.
        loginDetail += ' (ambiguous response — not counted as login)';
      }
    }
    steps.add(UnlockStepResult(
      title: 'Log in with admin credentials',
      status: loggedIn ? CheckStatus.passed : CheckStatus.failed,
      detail: loggedIn
          ? 'Logged in to the web admin.'
          : '$loginDetail — login could not be confirmed. '
              'The exact login endpoint for this firmware revision is '
              'still pending probe data (docs/PROBE.md).',
    ));
    if (!loggedIn) {
      return notVerified('Login to the web admin could not be confirmed.', steps);
    }

    // Read lock status.
    var lockRead = false;
    var locked = true;
    for (final path in ['/api/deviceinfo', '/goform/getStatus']) {
      final (status, body) = await detector.httpGet('http://$gateway$path');
      if (status == 200) {
        final m = RegExp(r'"?(simlock|locked|lock)"?\s*[:=]\s*"?([01]|true|false)',
                caseSensitive: false)
            .firstMatch(body);
        if (m != null) {
          lockRead = true;
          final v = m.group(2)!.toLowerCase();
          locked = v == '1' || v == 'true';
          break;
        }
      }
    }
    steps.add(UnlockStepResult(
      title: 'Read SIM-lock status',
      status: lockRead ? CheckStatus.passed : CheckStatus.failed,
      detail: lockRead
          ? (locked ? 'Device reports SIM-locked.' : 'Device reports unlocked.')
          : 'No lock-status field could be read from the web admin. '
              'Needs verification on a real KJ33.',
      verifiedOnDevice: lockRead,
    ));
    if (!lockRead) {
      return notVerified('Lock status could not be read.', steps);
    }
    if (!locked) {
      return UnlockResult(
        success: true,
        verifiedOnDevice: true,
        summary: 'Device already reports unlocked.',
        steps: steps,
      );
    }

    // Super-admin enable: not attempted blindly. The exact endpoint is
    // firmware-specific and unconfirmed — report honestly.
    steps.add(const UnlockStepResult(
      title: 'Enable super-admin features',
      status: CheckStatus.skipped,
      detail: 'The super-admin endpoint for this firmware revision is not '
          'confirmed yet (pending probe data). Nothing was changed on the device.',
    ));
    return notVerified(
      'Super-admin enable is not confirmed for this firmware revision yet. '
      'Run the Probe first and see docs/PROBE.md.',
      steps,
    );
  }
}
