import 'package:flutter/material.dart';

import '../app_state.dart';
import '../l10n/l10n.dart';
import '../services/device_detector.dart';

class ConnectScreen extends StatefulWidget {
  final AppState state;
  const ConnectScreen({super.key, required this.state});

  @override
  State<ConnectScreen> createState() => _ConnectScreenState();
}

class _ConnectScreenState extends State<ConnectScreen> {
  final DeviceDetector _detector = DeviceDetector();

  Future<void> _detect() async {
    widget.state.busy.value = true;
    try {
      final info = await _detector.detect();
      widget.state.device.value = info;
    } finally {
      widget.state.busy.value = false;
    }
  }

  @override
  Widget build(BuildContext context) {
    final l = L.of(context);
    return ValueListenableBuilder<bool>(
      valueListenable: widget.state.busy,
      builder: (context, busy, _) {
        return SingleChildScrollView(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              Text(l.t('connectPrompt')),
              const SizedBox(height: 16),
              FilledButton.icon(
                onPressed: busy ? null : _detect,
                icon: busy
                    ? const SizedBox(
                        width: 18,
                        height: 18,
                        child: CircularProgressIndicator(strokeWidth: 2))
                    : const Icon(Icons.usb),
                label: Text(busy ? l.t('detecting') : l.t('detectDevice')),
              ),
              const SizedBox(height: 16),
              ValueListenableBuilder(
                valueListenable: widget.state.device,
                builder: (context, device, _) {
                  if (device == null) return const SizedBox.shrink();
                  return Card(
                    child: Padding(
                      padding: const EdgeInsets.all(16),
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(l.t('usbDevices'),
                              style: const TextStyle(
                                  fontWeight: FontWeight.bold)),
                          const SizedBox(height: 6),
                          Text(device.usbDevices.isEmpty
                              ? l.t('notFound')
                              : device.usbDevices.join('\n')),
                          const SizedBox(height: 12),
                          Text(l.t('adbDevices'),
                              style: const TextStyle(
                                  fontWeight: FontWeight.bold)),
                          const SizedBox(height: 6),
                          Text(device.adbDevices.isEmpty
                              ? l.t('notFound')
                              : device.adbDevices.join('\n')),
                          const SizedBox(height: 12),
                          Text(l.t('gatewayScan'),
                              style: const TextStyle(
                                  fontWeight: FontWeight.bold)),
                          const SizedBox(height: 6),
                          Text(device.gatewayIp ??
                              DeviceDetector.gatewayCandidates.join(', ')),
                        ],
                      ),
                    ),
                  );
                },
              ),
            ],
          ),
        );
      },
    );
  }
}
