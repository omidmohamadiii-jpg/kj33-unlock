# KJ33 Unlock

A complete, polished cross-platform app for unlocking the **ZLT KJ33 5G CPE modem**
(Unisoc IVY510 chipset, carrier-locked units — e.g. DU / Irancell editions).

Built from scratch in **Flutter** — one codebase for **Windows + Android**.
Persian-first UI (RTL) with an English toggle. Material 3, dark theme.

> **Honest status (please read):** the exact KJ33 unlock sequence is **pending
> probe results from a real locked unit**. The app runs real checks (USB/ADB/
> web-admin detection, real login attempts, real flash-tool lookup) and reports
> their real results. It **never fakes an unlock success** — a method only
> reports success after re-checking the lock status on the device itself.
> Steps that are not yet confirmed on real hardware are clearly marked
> *"needs verification on a real KJ33"*. See [`docs/PROBE.md`](docs/PROBE.md).

## Features

- **Home** — device status card (IMEI, firmware, lock status, USB/ADB/web-admin)
- **Connect** — detect the modem via USB (Windows PnP / Android USB host),
  ADB devices, and web-admin reachability (192.168.0.1 / 192.168.1.1)
- **Probe** — read-only diagnostics ported from the original `probe.py`
  (USB, ADB, gateway scan, web-admin endpoints). Changes nothing on the modem.
- **Unlock** — step-by-step wizard with three pluggable methods:
  - **A. Web-admin super-admin** — login to the modem panel, read lock status
  - **B. Firmware flash** — Unisoc SPD / ResearchDownload-style flash of
    generic firmware (real tool binary required; backup prompt; safety warnings)
  - **C. ADB commands** — only when an ADB device is actually attached
- **Logs** — live log view, copy / clear
- **Settings** — language (فارسی / English), theme (dark / light)

## Safety

Unlocking can **brick** the device. Only use this on a modem you own.
Back up the current firmware and settings first. The app shows a safety
warning on the Home and Unlock screens and refuses to run an unconfirmed
flash command.

## Build

Requires Flutter (stable channel, SDK ≥ 3.5).

```bash
# Windows
flutter build windows --release

# Android (debug APK)
flutter build apk --debug

# Android (release APK)
flutter build apk --release
```

Run checks:

```bash
flutter analyze
flutter test   # (no tests yet — contributions welcome)
```

## Project layout

```
lib/
  main.dart                 App shell, navigation, safety banner
  app_state.dart            Locale / theme / device state
  l10n/l10n.dart            Persian + English strings (no codegen)
  models/models.dart        DeviceInfo, ProbeResult, UnlockResult
  services/
    log_service.dart        In-memory live log
    device_detector.dart    USB (Win PnP / Android USB host), ADB, HTTP
    probe_service.dart      Read-only diagnostic probe
    unlock/
      unlock_method.dart    Base class + honesty contract
      method_web_admin.dart Method A
      method_firmware.dart  Method B
      method_adb.dart       Method C
  screens/                  Home, Connect, Probe, Unlock, Logs, Settings
android/app/src/main/kotlin/.../MainActivity.kt   USB host platform channel
docs/PROBE.md               The probe step — what to collect from a real KJ33
```

## What this is NOT

- Not a copy or decompile of any existing "device unlock tool".
- No Qualcomm firehose loaders, no cracked binaries, no credentials.
- No server-side unlock service. Everything runs locally on your machine.

## خلاصه فارسی

برنامه‌ی «KJ33 Unlock» برای آنلاک مودم ZLT KJ33 5G (چیپ Unisoc IVY510) است؛
نسخه‌های قفل‌شده‌ی اپراتوری (مثل DU و ایرانسل). با فلاتر نوشته شده و روی
ویندوز و اندروید کار می‌کند. رابط کاربری اول فارسی (راست‌به‌چپ) است و
انگلیسی هم دارد.

**وضعیت فعلی:** ترتیب دقیق آنلاک هنوز به نتایج بررسی (Probe) از یک KJ33
قفل‌شده‌ی واقعی نیاز دارد. برنامه هیچ موفقیتی را شبیه‌سازی نمی‌کند؛ هر
مرحله نتیجه‌ی واقعی خودش را گزارش می‌دهد و مرحله‌های تاییدنشده مشخص هستند.
قبل از آنلاک حتماً Probe را اجرا کنید — راهنما در `docs/PROBE.md`.

## License

MIT — see [LICENSE](LICENSE).
