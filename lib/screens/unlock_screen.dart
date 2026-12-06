import 'package:flutter/material.dart';

import '../app_state.dart';
import '../l10n/l10n.dart';
import '../main.dart';
import '../models/models.dart';
import '../services/unlock/method_adb.dart';
import '../services/unlock/method_firmware.dart';
import '../services/unlock/method_web_admin.dart';
import '../services/unlock/unlock_method.dart';

class UnlockScreen extends StatefulWidget {
  final AppState state;
  const UnlockScreen({super.key, required this.state});

  @override
  State<UnlockScreen> createState() => _UnlockScreenState();
}

class _UnlockScreenState extends State<UnlockScreen> {
  final List<UnlockMethod> _methods = [
    WebAdminMethod(),
    FirmwareMethod(),
    AdbMethod(),
  ];
  int _selected = 0;
  bool _running = false;
  UnlockResult? _result;

  final _userCtrl = TextEditingController(text: 'admin');
  final _passCtrl = TextEditingController();
  final _fwCtrl = TextEditingController();
  final _toolCtrl = TextEditingController();
  bool _backedUp = false;

  @override
  void dispose() {
    _userCtrl.dispose();
    _passCtrl.dispose();
    _fwCtrl.dispose();
    _toolCtrl.dispose();
    super.dispose();
  }

  Future<void> _run() async {
    final device = widget.state.device.value;
    if (device == null) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(L.of(context).t('notConnected'))),
      );
      return;
    }
    final method = _methods[_selected];
    setState(() {
      _running = true;
      _result = null;
    });
    try {
      final params = <String, dynamic>{
        'username': _userCtrl.text,
        'password': _passCtrl.text,
        'firmwarePath': _fwCtrl.text,
        'toolPath': _toolCtrl.text.isEmpty ? null : _toolCtrl.text,
        'backedUp': _backedUp,
      };
      final r = await method.run(device, params);
      setState(() => _result = r);
    } finally {
      if (mounted) setState(() => _running = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final l = L.of(context);
    final method = _methods[_selected];
    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          const SafetyBanner(),
          const SizedBox(height: 16),
          Text(l.t('unlockMethod'),
              style: Theme.of(context).textTheme.titleMedium),
          const SizedBox(height: 8),
          RadioGroup<int>(
            groupValue: _selected,
            onChanged: (v) => setState(() => _selected = v!),
            child: Column(
              children: List.generate(_methods.length, (i) {
                final m = _methods[i];
                return Card(
                  color: _selected == i
                      ? Theme.of(context).colorScheme.primaryContainer
                      : null,
                  child: RadioListTile<int>(
                    value: i,
                    title: Text(l.t(m.titleKey),
                        style: const TextStyle(fontWeight: FontWeight.bold)),
                    subtitle: Text(l.t(m.descKey)),
                    secondary: const Icon(Icons.lock_open),
                  ),
                );
              }),
            ),
          ),
          const SizedBox(height: 12),
          Text('${l.t('step')}:',
              style: Theme.of(context).textTheme.titleMedium),
          ...method.plannedSteps.map((s) => ListTile(
                leading: const Icon(Icons.chevron_right),
                title: Text(s),
              )),
          const SizedBox(height: 8),
          // Method-specific inputs
          if (method is WebAdminMethod) ...[
            TextField(
              controller: _userCtrl,
              decoration: InputDecoration(
                  labelText: l.t('adminUser'),
                  border: const OutlineInputBorder()),
            ),
            const SizedBox(height: 8),
            TextField(
              controller: _passCtrl,
              obscureText: true,
              decoration: InputDecoration(
                  labelText: l.t('adminPass'),
                  border: const OutlineInputBorder()),
            ),
          ],
          if (method is FirmwareMethod) ...[
            TextField(
              controller: _fwCtrl,
              decoration: InputDecoration(
                  labelText: l.t('firmwareFile'),
                  hintText: l.t('firmwarePathHint'),
                  border: const OutlineInputBorder()),
            ),
            const SizedBox(height: 8),
            TextField(
              controller: _toolCtrl,
              decoration: InputDecoration(
                  labelText: l.t('flashTool'),
                  hintText: 'ResearchDownload.exe (optional — auto-detect)',
                  border: const OutlineInputBorder()),
            ),
            const SizedBox(height: 8),
            CheckboxListTile(
              value: _backedUp,
              onChanged: (v) => setState(() => _backedUp = v ?? false),
              title: Text(l.t('iBackedUp')),
              subtitle: Text(l.t('backupFirst')),
            ),
          ],
          const SizedBox(height: 12),
          FilledButton.icon(
            onPressed: _running ? null : _run,
            icon: _running
                ? const SizedBox(
                    width: 18,
                    height: 18,
                    child: CircularProgressIndicator(strokeWidth: 2))
                : const Icon(Icons.lock_open),
            label: Text(l.t('startUnlock')),
          ),
          const SizedBox(height: 16),
          if (_result != null) _resultCard(l, _result!),
        ],
      ),
    );
  }

  Widget _resultCard(L l, UnlockResult r) {
    final cs = Theme.of(context).colorScheme;
    return Card(
      color: r.verifiedOnDevice ? cs.primaryContainer : cs.errorContainer,
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              r.verifiedOnDevice ? l.t('unlockVerified') : l.t('unlockNotVerified'),
              style: const TextStyle(fontWeight: FontWeight.bold),
            ),
            const SizedBox(height: 8),
            Text(r.summary),
            const SizedBox(height: 12),
            ...r.steps.map((s) => ListTile(
                  leading: Icon(
                    s.status == CheckStatus.passed
                        ? Icons.check_circle
                        : s.status == CheckStatus.failed
                            ? Icons.error
                            : Icons.skip_next,
                    color: s.status == CheckStatus.passed
                        ? Colors.green
                        : s.status == CheckStatus.failed
                            ? Colors.red
                            : Colors.grey,
                  ),
                  title: Text(s.title),
                  subtitle: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(s.detail),
                      if (!s.verifiedOnDevice &&
                          s.status != CheckStatus.passed)
                        Chip(
                          label: Text(l.t('needsVerification')),
                          visualDensity: VisualDensity.compact,
                        ),
                    ],
                  ),
                )),
          ],
        ),
      ),
    );
  }
}
