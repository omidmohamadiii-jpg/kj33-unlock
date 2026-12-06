import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import '../l10n/l10n.dart';
import '../services/log_service.dart';

class LogsScreen extends StatelessWidget {
  const LogsScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final l = L.of(context);
    final logs = LogService.instance;
    return ValueListenableBuilder(
      valueListenable: logs.entries,
      builder: (context, entries, _) {
        return Column(
          children: [
            Padding(
              padding: const EdgeInsets.all(12),
              child: Row(
                children: [
                  FilledButton.icon(
                    onPressed: entries.isEmpty
                        ? null
                        : () async {
                            await Clipboard.setData(
                                ClipboardData(text: logs.exportText()));
                            if (context.mounted) {
                              ScaffoldMessenger.of(context).showSnackBar(
                                SnackBar(content: Text(l.t('copied'))),
                              );
                            }
                          },
                    icon: const Icon(Icons.copy),
                    label: Text(l.t('copyLogs')),
                  ),
                  const SizedBox(width: 8),
                  OutlinedButton.icon(
                    onPressed: entries.isEmpty ? null : logs.clear,
                    icon: const Icon(Icons.delete),
                    label: Text(l.t('clearLogs')),
                  ),
                ],
              ),
            ),
            Expanded(
              child: entries.isEmpty
                  ? Center(child: Text(l.t('noLogs')))
                  : ListView.builder(
                      itemCount: entries.length,
                      itemBuilder: (context, i) {
                        final e = entries[i];
                        return Padding(
                          padding: const EdgeInsets.symmetric(
                              horizontal: 16, vertical: 2),
                          child: SelectableText(
                            e.toString(),
                            style: const TextStyle(
                                fontFamily: 'monospace', fontSize: 12),
                          ),
                        );
                      },
                    ),
            ),
          ],
        );
      },
    );
  }
}
