import 'package:flutter/material.dart';

import '../app_state.dart';
import '../l10n/l10n.dart';
import '../main.dart';
import '../models/models.dart';

class HomeScreen extends StatelessWidget {
  final AppState state;
  const HomeScreen({super.key, required this.state});

  @override
  Widget build(BuildContext context) {
    final l = L.of(context);
    return ValueListenableBuilder<DeviceInfo?>(
      valueListenable: state.device,
      builder: (context, device, _) {
        return SingleChildScrollView(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              const SafetyBanner(),
              const SizedBox(height: 16),
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Row(
                        children: [
                          const Icon(Icons.router, size: 40),
                          const SizedBox(width: 12),
                          Expanded(
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text(l.t('deviceStatus'),
                                    style: Theme.of(context)
                                        .textTheme
                                        .titleLarge
                                        ?.copyWith(fontWeight: FontWeight.bold)),
                                Text(device == null
                                    ? l.t('notConnected')
                                    : 'ZLT KJ33 5G CPE'),
                              ],
                            ),
                          ),
                          if (device != null)
                            StatusChip(
                              label: device.lockStatus == LockStatus.locked
                                  ? l.t('locked')
                                  : device.lockStatus == LockStatus.unlocked
                                      ? l.t('unlocked')
                                      : l.t('unknown'),
                              ok: device.lockStatus == LockStatus.unlocked,
                            ),
                        ],
                      ),
                      const SizedBox(height: 14),
                      if (device == null)
                        Text(l.t('connectPrompt'))
                      else ...[
                        _row(l.t('imei'), device.imei ?? '—'),
                        _row(l.t('firmware'),
                            device.firmwareVersion ?? l.t('unknown')),
                        _row(l.t('carrier'), device.carrier ?? '—'),
                        _row(l.t('gateway'), device.gatewayIp ?? '—'),
                        const SizedBox(height: 10),
                        Wrap(
                          spacing: 8,
                          children: [
                            StatusChip(
                                label: '${l.t('usb')}: '
                                    '${device.usbPresent ? l.t('found') : l.t('notFound')}',
                                ok: device.usbPresent),
                            StatusChip(
                                label: '${l.t('adb')}: '
                                    '${device.adbPresent ? l.t('found') : l.t('notFound')}',
                                ok: device.adbPresent),
                            StatusChip(
                                label: '${l.t('webAdmin')}: '
                                    '${device.webAdminReachable ? l.t('reachable') : l.t('unreachable')}',
                                ok: device.webAdminReachable),
                          ],
                        ),
                      ],
                    ],
                  ),
                ),
              ),
              const SizedBox(height: 16),
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(l.t('honestNote'),
                          style: Theme.of(context).textTheme.bodyMedium),
                      const SizedBox(height: 8),
                      Text(
                        'ZLT KJ33 • Unisoc IVY510 • 5G SA/NSA • 4G LTE',
                        style: Theme.of(context).textTheme.bodySmall,
                      ),
                    ],
                  ),
                ),
              ),
            ],
          ),
        );
      },
    );
  }

  Widget _row(String label, String value) => Padding(
        padding: const EdgeInsets.symmetric(vertical: 3),
        child: Row(
          children: [
            SizedBox(width: 130, child: Text(label)),
            Expanded(
              child: Text(value,
                  style: const TextStyle(fontWeight: FontWeight.bold)),
            ),
          ],
        ),
      );
}
