import 'package:flutter/material.dart';

import '../app_state.dart';
import '../l10n/l10n.dart';
import '../models/models.dart';
import '../services/probe_service.dart';

class ProbeScreen extends StatefulWidget {
  final AppState state;
  const ProbeScreen({super.key, required this.state});

  @override
  State<ProbeScreen> createState() => _ProbeScreenState();
}

class _ProbeScreenState extends State<ProbeScreen> {
  final ProbeService _probe = ProbeService();
  ProbeResult? _result;
  bool _running = false;

  Future<void> _run() async {
    setState(() => _running = true);
    try {
      final r = await _probe.run();
      widget.state.device.value = r.device;
      setState(() => _result = r);
    } finally {
      if (mounted) setState(() => _running = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final l = L.of(context);
    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Text(l.t('probeDesc')),
          const SizedBox(height: 16),
          FilledButton.icon(
            onPressed: _running ? null : _run,
            icon: _running
                ? const SizedBox(
                    width: 18,
                    height: 18,
                    child: CircularProgressIndicator(strokeWidth: 2))
                : const Icon(Icons.search),
            label: Text(_running ? l.t('probeRunning') : l.t('runProbe')),
          ),
          const SizedBox(height: 16),
          if (_result != null) ...[
            Card(
              child: Padding(
                padding: const EdgeInsets.all(16),
                child: Text(
                  '${l.t('probeDone')} — ${_result!.passedCount}/${_result!.checks.length} ✓',
                  style: const TextStyle(fontWeight: FontWeight.bold),
                ),
              ),
            ),
            const SizedBox(height: 12),
            ..._result!.checks.map((c) => Card(
                  child: ListTile(
                    leading: Icon(
                      c.status == CheckStatus.passed
                          ? Icons.check_circle
                          : c.status == CheckStatus.failed
                              ? Icons.error
                              : c.status == CheckStatus.skipped
                                  ? Icons.skip_next
                                  : Icons.hourglass_empty,
                      color: c.status == CheckStatus.passed
                          ? Colors.green
                          : c.status == CheckStatus.failed
                              ? Colors.red
                              : Colors.grey,
                    ),
                    title: Text(_checkTitle(l, c.name)),
                    subtitle: SelectableText(c.detail),
                  ),
                )),
          ],
        ],
      ),
    );
  }

  String _checkTitle(L l, String name) {
    switch (name) {
      case 'usb':
        return l.t('usbDevices');
      case 'adb':
        return l.t('adbDevices');
      case 'gateway':
        return l.t('gatewayScan');
      case 'webAdmin':
        return l.t('webAdminEndpoints');
      default:
        return name;
    }
  }
}
