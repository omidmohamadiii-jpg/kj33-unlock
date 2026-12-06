// Simple hand-rolled localization (no codegen): Persian-first, English toggle.
import 'package:flutter/material.dart';

class L {
  final String code; // 'fa' or 'en'
  const L(this.code);

  static L of(BuildContext context) =>
      Localizations.of<L>(context, L) ?? const L('fa');

  static const Map<String, Map<String, String>> _s = {
    'fa': {
      'appTitle': 'KJ33 Unlock',
      'appSubtitle': 'آنلاک مودم ZLT KJ33 5G',
      'home': 'خانه',
      'connect': 'اتصال',
      'probe': 'بررسی',
      'unlock': 'آنلاک',
      'logs': 'لاگ‌ها',
      'settings': 'تنظیمات',
      'deviceStatus': 'وضعیت دستگاه',
      'notConnected': 'دستگاه وصل نیست',
      'connectPrompt': 'مودم را با USB یا شبکه وصل کنید و «تشخیص دستگاه» را بزنید.',
      'detectDevice': 'تشخیص دستگاه',
      'detecting': 'در حال تشخیص…',
      'imei': 'IMEI',
      'firmware': 'نسخه فریمور',
      'hardware': 'نسخه سخت‌افزار',
      'carrier': 'اپراتور / نسخه',
      'lockStatus': 'وضعیت قفل',
      'gateway': 'گیت‌وی',
      'usb': 'USB',
      'adb': 'ADB',
      'webAdmin': 'پنل وب',
      'reachable': 'در دسترس',
      'unreachable': 'در دسترس نیست',
      'notFound': 'یافت نشد',
      'found': 'یافت شد',
      'unknown': 'نامشخص',
      'locked': 'قفل‌شده',
      'unlocked': 'آنلاک‌شده',
      'runProbe': 'اجرای بررسی',
      'probeRunning': 'بررسی در حال اجراست…',
      'probeDone': 'بررسی کامل شد',
      'probeDesc':
          'بررسی فقط اطلاعات می‌خواند و هیچ تغییری روی مودم ایجاد نمی‌کند. (USB، ADB، گیت‌وی، پنل وب)',
      'unlockMethod': 'روش آنلاک',
      'methodA': 'روش A — سوپرادمین پنل وب',
      'methodB': 'روش B — فلش فریمور (Unisoc SPD)',
      'methodC': 'روش C — دستورات ADB',
      'methodADesc':
          'ورود به پنل 192.168.0.1، بررسی وضعیت قفل و فعال‌سازی امکانات سوپرادمین.',
      'methodBDesc':
          'فلش فریمور عمومی با ابزار رسمی Unisoc. نیازمند فایل فریمور و ابزار فلش است.',
      'methodCDesc':
          'بررسی و دستورات ADB وقتی دستگاه واقعاً در حالت ADB در دسترس باشد.',
      'startUnlock': 'شروع آنلاک',
      'safetyTitle': '⚠️ هشدار ایمنی',
      'safetyBody':
          'آنلاک کردن ممکن است دستگاه را خراب (Brick) کند. فقط برای دستگاهی که مال خودتان است انجام دهید. قبل از هر کاری از فریمور و تنظیمات نسخه پشتیبان بگیرید. این برنامه هرگز موفقیت آنلاک را بدون تایید واقعی روی دستگاه اعلام نمی‌کند.',
      'needsVerification': 'نیازمند تایید روی KJ33 واقعی',
      'verified': 'تاییدشده',
      'failed': 'ناموفق',
      'passed': 'موفق',
      'pending': 'در انتظار',
      'running': 'در حال اجرا',
      'step': 'مرحله',
      'result': 'نتیجه',
      'noLogs': 'هنوز لاگی ثبت نشده است.',
      'clearLogs': 'پاک کردن لاگ‌ها',
      'language': 'زبان',
      'persian': 'فارسی',
      'english': 'English',
      'theme': 'تم',
      'dark': 'تیره',
      'light': 'روشن',
      'about': 'درباره',
      'aboutBody':
          'KJ33 Unlock v0.1.0 — ابزار آنلاک مودم ZLT KJ33 5G (چیپ Unisoc IVY510). ساخته‌شده از صفر؛ بدون استفاده از هیچ ابزار کرک‌شده یا فایل آماده. ترتیب دقیق آنلاک تا زمان بررسی یک KJ33 قفل‌شده واقعی، در انتظار نتایج Probe است (docs/PROBE.md).',
      'firmwareFile': 'فایل فریمور (.pac / .zip)',
      'firmwarePathHint': 'مسیر کامل فایل فریمور را وارد کنید',
      'flashTool': 'ابزار فلش Unisoc',
      'flashToolMissing':
          'ابزار فلش Unisoc (ResearchDownload / UpgradeDownload) پیدا نشد. فلش واقعی بدون آن انجام نمی‌شود.',
      'flashToolFound': 'ابزار فلش پیدا شد',
      'backupFirst': 'قبل از فلش، از فریمور فعلی نسخه پشتیبان بگیرید.',
      'iBackedUp': 'من نسخه پشتیبان گرفتم',
      'adminUser': 'نام کاربری ادمین',
      'adminPass': 'رمز ادمین',
      'login': 'ورود',
      'checkLock': 'بررسی وضعیت قفل',
      'enableSuperAdmin': 'فعال‌سازی سوپرادمین',
      'confirm': 'تایید',
      'cancel': 'لغو',
      'close': 'بستن',
      'copyLogs': 'کپی لاگ‌ها',
      'copied': 'کپی شد',
      'usbDevices': 'دستگاه‌های USB',
      'adbDevices': 'دستگاه‌های ADB',
      'gatewayScan': 'اسکن گیت‌وی',
      'webAdminEndpoints': 'اندپوینت‌های پنل وب',
      'honestNote':
          'این برنامه موفقیت را شبیه‌سازی نمی‌کند: هر مرحله نتیجه واقعی خودش را گزارش می‌دهد و مرحله‌هایی که هنوز روی دستگاه واقعی تایید نشده‌اند، مشخص هستند.',
      'unlockNotVerified':
          'آنلاک تایید نشد — وضعیت قفل بعد از عملیات دوباره بررسی شد و تغییری دیده نشد.',
      'unlockVerified': 'آنلاک تایید شد — دستگاه دیگر قفل اپراتور را نشان نمی‌دهد.',
      'methodUnavailable': 'این روش در این سیستم/دستگاه در دسترس نیست.',
    },
    'en': {
      'appTitle': 'KJ33 Unlock',
      'appSubtitle': 'ZLT KJ33 5G Modem Unlock',
      'home': 'Home',
      'connect': 'Connect',
      'probe': 'Probe',
      'unlock': 'Unlock',
      'logs': 'Logs',
      'settings': 'Settings',
      'deviceStatus': 'Device status',
      'notConnected': 'No device connected',
      'connectPrompt':
          'Connect the modem via USB or network, then tap "Detect device".',
      'detectDevice': 'Detect device',
      'detecting': 'Detecting…',
      'imei': 'IMEI',
      'firmware': 'Firmware version',
      'hardware': 'Hardware version',
      'carrier': 'Carrier / edition',
      'lockStatus': 'Lock status',
      'gateway': 'Gateway',
      'usb': 'USB',
      'adb': 'ADB',
      'webAdmin': 'Web admin',
      'reachable': 'Reachable',
      'unreachable': 'Unreachable',
      'notFound': 'Not found',
      'found': 'Found',
      'unknown': 'Unknown',
      'locked': 'Locked',
      'unlocked': 'Unlocked',
      'runProbe': 'Run probe',
      'probeRunning': 'Probe running…',
      'probeDone': 'Probe complete',
      'probeDesc':
          'The probe only reads information and changes nothing on the modem. (USB, ADB, gateway, web admin)',
      'unlockMethod': 'Unlock method',
      'methodA': 'Method A — Web-admin super-admin',
      'methodB': 'Method B — Firmware flash (Unisoc SPD)',
      'methodC': 'Method C — ADB commands',
      'methodADesc':
          'Log in to 192.168.0.1, check the lock status and enable super-admin features.',
      'methodBDesc':
          'Flash generic firmware with the official Unisoc tool. Requires a firmware file and the flash tool.',
      'methodCDesc':
          'ADB checks and commands, only when an ADB device is actually present.',
      'startUnlock': 'Start unlock',
      'safetyTitle': '⚠️ Safety warning',
      'safetyBody':
          'Unlocking can brick the device. Only do this on a device you own. Back up the current firmware and settings first. This app never reports a successful unlock without verifying it on the device.',
      'needsVerification': 'Needs verification on a real KJ33',
      'verified': 'Verified',
      'failed': 'Failed',
      'passed': 'Passed',
      'pending': 'Pending',
      'running': 'Running',
      'step': 'Step',
      'result': 'Result',
      'noLogs': 'No logs yet.',
      'clearLogs': 'Clear logs',
      'language': 'Language',
      'persian': 'فارسی',
      'english': 'English',
      'theme': 'Theme',
      'dark': 'Dark',
      'light': 'Light',
      'about': 'About',
      'aboutBody':
          'KJ33 Unlock v0.1.0 — unlock tool for the ZLT KJ33 5G modem (Unisoc IVY510 chipset). Built from scratch; no cracked tools or ready-made files used. The exact unlock sequence is pending probe results from a real locked KJ33 (docs/PROBE.md).',
      'firmwareFile': 'Firmware file (.pac / .zip)',
      'firmwarePathHint': 'Enter the full path to the firmware file',
      'flashTool': 'Unisoc flash tool',
      'flashToolMissing':
          'Unisoc flash tool (ResearchDownload / UpgradeDownload) not found. Real flashing cannot run without it.',
      'flashToolFound': 'Flash tool found',
      'backupFirst': 'Back up the current firmware before flashing.',
      'iBackedUp': 'I have a backup',
      'adminUser': 'Admin username',
      'adminPass': 'Admin password',
      'login': 'Log in',
      'checkLock': 'Check lock status',
      'enableSuperAdmin': 'Enable super-admin',
      'confirm': 'Confirm',
      'cancel': 'Cancel',
      'close': 'Close',
      'copyLogs': 'Copy logs',
      'copied': 'Copied',
      'usbDevices': 'USB devices',
      'adbDevices': 'ADB devices',
      'gatewayScan': 'Gateway scan',
      'webAdminEndpoints': 'Web admin endpoints',
      'honestNote':
          'This app never simulates success: every step reports its real result, and steps not yet confirmed on a real device are marked as such.',
      'unlockNotVerified':
          'Unlock NOT verified — the lock status was re-checked after the operation and did not change.',
      'unlockVerified':
          'Unlock verified — the device no longer reports a carrier lock.',
      'methodUnavailable': 'This method is not available on this system/device.',
    },
  };

  String t(String key) => _s[code]?[key] ?? _s['en']![key] ?? key;
}

class AppLocalizationsDelegate extends LocalizationsDelegate<L> {
  const AppLocalizationsDelegate();

  @override
  bool isSupported(Locale locale) => ['fa', 'en'].contains(locale.languageCode);

  @override
  Future<L> load(Locale locale) async => L(locale.languageCode);

  @override
  bool shouldReload(AppLocalizationsDelegate old) => false;
}
