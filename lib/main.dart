import 'package:flutter/material.dart';
import 'package:flutter_localizations/flutter_localizations.dart';

import 'app_state.dart';
import 'l10n/l10n.dart';
import 'screens/connect_screen.dart';
import 'screens/home_screen.dart';
import 'screens/logs_screen.dart';
import 'screens/probe_screen.dart';
import 'screens/settings_screen.dart';
import 'screens/unlock_screen.dart';
import 'services/log_service.dart';

void main() {
  runApp(const Kj33UnlockApp());
}

class Kj33UnlockApp extends StatefulWidget {
  const Kj33UnlockApp({super.key});

  @override
  State<Kj33UnlockApp> createState() => _Kj33UnlockAppState();
}

class _Kj33UnlockAppState extends State<Kj33UnlockApp> {
  final AppState _state = AppState();

  @override
  void dispose() {
    _state.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return ListenableBuilder(
      listenable: _state,
      builder: (context, _) {
        final locale = Locale(_state.localeCode.value);
        final dark = _state.darkTheme.value;
        return MaterialApp(
          title: 'KJ33 Unlock',
          debugShowCheckedModeBanner: false,
          locale: locale,
          supportedLocales: const [Locale('fa'), Locale('en')],
          localizationsDelegates: const [
            AppLocalizationsDelegate(),
            GlobalMaterialLocalizations.delegate,
            GlobalWidgetsLocalizations.delegate,
            GlobalCupertinoLocalizations.delegate,
          ],
          themeMode: dark ? ThemeMode.dark : ThemeMode.light,
          theme: ThemeData(
            useMaterial3: true,
            colorScheme: ColorScheme.fromSeed(
              seedColor: const Color(0xFF0E7C6B),
              brightness: Brightness.light,
            ),
          ),
          darkTheme: ThemeData(
            useMaterial3: true,
            colorScheme: ColorScheme.fromSeed(
              seedColor: const Color(0xFF0E7C6B),
              brightness: Brightness.dark,
            ),
          ),
          home: MainShell(state: _state),
        );
      },
    );
  }
}

class MainShell extends StatefulWidget {
  final AppState state;
  const MainShell({super.key, required this.state});

  @override
  State<MainShell> createState() => _MainShellState();
}

class _MainShellState extends State<MainShell> {
  int _index = 0;

  @override
  Widget build(BuildContext context) {
    final l = L.of(context);
    final pages = <Widget>[
      HomeScreen(state: widget.state),
      ConnectScreen(state: widget.state),
      ProbeScreen(state: widget.state),
      UnlockScreen(state: widget.state),
      const LogsScreen(),
    ];
    return Scaffold(
      appBar: AppBar(
        title: Row(
          children: [
            Container(
              width: 36,
              height: 36,
              decoration: BoxDecoration(
                color: Theme.of(context).colorScheme.primary,
                borderRadius: BorderRadius.circular(10),
              ),
              child: const Icon(Icons.router, color: Colors.white, size: 22),
            ),
            const SizedBox(width: 10),
            Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(l.t('appTitle'),
                    style: const TextStyle(fontWeight: FontWeight.bold)),
                Text(l.t('appSubtitle'),
                    style: Theme.of(context).textTheme.bodySmall),
              ],
            ),
          ],
        ),
        actions: [
          IconButton(
            icon: const Icon(Icons.settings),
            tooltip: l.t('settings'),
            onPressed: () => Navigator.of(context).push(
              MaterialPageRoute(
                  builder: (_) => SettingsScreen(state: widget.state)),
            ),
          ),
        ],
      ),
      body: pages[_index],
      bottomNavigationBar: NavigationBar(
        selectedIndex: _index,
        onDestinationSelected: (i) => setState(() => _index = i),
        destinations: [
          NavigationDestination(icon: const Icon(Icons.home), label: l.t('home')),
          NavigationDestination(
              icon: const Icon(Icons.usb), label: l.t('connect')),
          NavigationDestination(
              icon: const Icon(Icons.search), label: l.t('probe')),
          NavigationDestination(
              icon: const Icon(Icons.lock_open), label: l.t('unlock')),
          NavigationDestination(
              icon: const Icon(Icons.article), label: l.t('logs')),
        ],
      ),
    );
  }
}

/// Shared safety banner shown on Home and Unlock screens.
class SafetyBanner extends StatelessWidget {
  const SafetyBanner({super.key});

  @override
  Widget build(BuildContext context) {
    final l = L.of(context);
    final cs = Theme.of(context).colorScheme;
    return Card(
      color: cs.errorContainer,
      child: Padding(
        padding: const EdgeInsets.all(14),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(l.t('safetyTitle'),
                style: TextStyle(
                    fontWeight: FontWeight.bold,
                    color: cs.onErrorContainer,
                    fontSize: 15)),
            const SizedBox(height: 6),
            Text(l.t('safetyBody'),
                style: TextStyle(color: cs.onErrorContainer)),
          ],
        ),
      ),
    );
  }
}

/// Small status chip.
class StatusChip extends StatelessWidget {
  final String label;
  final bool ok;
  const StatusChip({super.key, required this.label, required this.ok});

  @override
  Widget build(BuildContext context) {
    final cs = Theme.of(context).colorScheme;
    return Chip(
      label: Text(label),
      backgroundColor: ok ? cs.primaryContainer : cs.surfaceContainerHighest,
      avatar: Icon(
        ok ? Icons.check_circle : Icons.cancel,
        size: 18,
        color: ok ? cs.primary : cs.onSurfaceVariant,
      ),
    );
  }
}

/// Log helper for screens.
void logLine(String tag, String message) =>
    LogService.instance.log(tag, message);
