// Data models for KJ33 Unlock.

enum LockStatus { unknown, locked, unlocked }

enum CheckStatus { pending, running, passed, failed, skipped }

class DeviceInfo {
  final String? imei;
  final String? firmwareVersion;
  final String? hardwareVersion;
  final String? carrier;
  final LockStatus lockStatus;
  final String? gatewayIp;
  final bool usbPresent;
  final bool adbPresent;
  final bool webAdminReachable;
  final List<String> usbDevices;
  final List<String> adbDevices;

  const DeviceInfo({
    this.imei,
    this.firmwareVersion,
    this.hardwareVersion,
    this.carrier,
    this.lockStatus = LockStatus.unknown,
    this.gatewayIp,
    this.usbPresent = false,
    this.adbPresent = false,
    this.webAdminReachable = false,
    this.usbDevices = const [],
    this.adbDevices = const [],
  });

  DeviceInfo copyWith({
    String? imei,
    String? firmwareVersion,
    String? hardwareVersion,
    String? carrier,
    LockStatus? lockStatus,
    String? gatewayIp,
    bool? usbPresent,
    bool? adbPresent,
    bool? webAdminReachable,
    List<String>? usbDevices,
    List<String>? adbDevices,
  }) =>
      DeviceInfo(
        imei: imei ?? this.imei,
        firmwareVersion: firmwareVersion ?? this.firmwareVersion,
        hardwareVersion: hardwareVersion ?? this.hardwareVersion,
        carrier: carrier ?? this.carrier,
        lockStatus: lockStatus ?? this.lockStatus,
        gatewayIp: gatewayIp ?? this.gatewayIp,
        usbPresent: usbPresent ?? this.usbPresent,
        adbPresent: adbPresent ?? this.adbPresent,
        webAdminReachable: webAdminReachable ?? this.webAdminReachable,
        usbDevices: usbDevices ?? this.usbDevices,
        adbDevices: adbDevices ?? this.adbDevices,
      );
}

class ProbeCheck {
  final String name;
  final CheckStatus status;
  final String detail;

  const ProbeCheck({
    required this.name,
    required this.status,
    required this.detail,
  });

  ProbeCheck copyWith({CheckStatus? status, String? detail}) => ProbeCheck(
        name: name,
        status: status ?? this.status,
        detail: detail ?? this.detail,
      );
}

class ProbeResult {
  final DateTime startedAt;
  final DateTime? finishedAt;
  final List<ProbeCheck> checks;
  final DeviceInfo device;

  const ProbeResult({
    required this.startedAt,
    this.finishedAt,
    required this.checks,
    required this.device,
  });

  int get passedCount => checks.where((c) => c.status == CheckStatus.passed).length;
  int get failedCount => checks.where((c) => c.status == CheckStatus.failed).length;
}

class UnlockStepResult {
  final String title;
  final CheckStatus status;
  final String detail;

  /// True when this step's outcome was actually verified against the device.
  /// Steps that only ran a local pre-check are not "verified" unlock steps.
  final bool verifiedOnDevice;

  const UnlockStepResult({
    required this.title,
    required this.status,
    required this.detail,
    this.verifiedOnDevice = false,
  });
}

class UnlockResult {
  final bool success;

  /// True only when the post-unlock lock check on the device proves it.
  final bool verifiedOnDevice;
  final String summary;
  final List<UnlockStepResult> steps;

  const UnlockResult({
    required this.success,
    required this.verifiedOnDevice,
    required this.summary,
    required this.steps,
  });
}
