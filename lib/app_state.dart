import 'package:flutter/foundation.dart';

import 'models/models.dart';

/// Tiny app-wide state: locale, theme, last detected device.
/// No third-party state package — plain ChangeNotifier + ValueNotifier.
class AppState extends ChangeNotifier {
  final ValueNotifier<String> localeCode = ValueNotifier('fa');
  final ValueNotifier<bool> darkTheme = ValueNotifier(true);
  final ValueNotifier<DeviceInfo?> device = ValueNotifier(null);
  final ValueNotifier<bool> busy = ValueNotifier(false);

  void setLocale(String code) {
    localeCode.value = code;
    notifyListeners();
  }

  void toggleTheme() {
    darkTheme.value = !darkTheme.value;
    notifyListeners();
  }
}
