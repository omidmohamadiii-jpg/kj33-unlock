import 'package:flutter/material.dart';

import '../app_state.dart';
import '../l10n/l10n.dart';

class SettingsScreen extends StatelessWidget {
  final AppState state;
  const SettingsScreen({super.key, required this.state});

  @override
  Widget build(BuildContext context) {
    final l = L.of(context);
    return Scaffold(
      appBar: AppBar(title: Text(l.t('settings'))),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          Text(l.t('language'),
              style: Theme.of(context).textTheme.titleMedium),
          ValueListenableBuilder<String>(
            valueListenable: state.localeCode,
            builder: (context, code, _) => RadioGroup<String>(
              groupValue: code,
              onChanged: (v) => state.setLocale(v!),
              child: Column(
                children: [
                  RadioListTile<String>(
                    value: 'fa',
                    title: Text(l.t('persian')),
                  ),
                  RadioListTile<String>(
                    value: 'en',
                    title: Text(l.t('english')),
                  ),
                ],
              ),
            ),
          ),
          const Divider(),
          Text(l.t('theme'), style: Theme.of(context).textTheme.titleMedium),
          ValueListenableBuilder<bool>(
            valueListenable: state.darkTheme,
            builder: (context, dark, _) => SwitchListTile(
              value: dark,
              onChanged: (_) => state.toggleTheme(),
              title: Text(dark ? l.t('dark') : l.t('light')),
              secondary: Icon(dark ? Icons.dark_mode : Icons.light_mode),
            ),
          ),
          const Divider(),
          Text(l.t('about'), style: Theme.of(context).textTheme.titleMedium),
          const SizedBox(height: 8),
          Text(l.t('aboutBody')),
        ],
      ),
    );
  }
}
