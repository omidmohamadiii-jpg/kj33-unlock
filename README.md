# KJ33 Unlock (Android — Kotlin & Jetpack Compose)

A native Android diagnostics and unlock utility for the **ZLT KJ33 5G CPE modem**
(Unisoc IVY510 chipset, carrier-locked editions such as DU / Irancell).

Built natively in **Kotlin** and **Jetpack Compose (Material 3)** with a Persian-first
RTL UI (`فارسی`) and an instant English (`LTR`) toggle, dark/light theme persistence,
and adaptive phone/tablet navigation.

> **Honest status:** The exact KJ33 unlock sequence is pending probe results from
> a real locked unit. The app runs real checks (Android USB Host enumeration, active
> network gateway inspection, HTTP web-admin probing, real login attempts, and
> Storage Access Framework firmware file validation) and **never simulates an unlock
> success** — a method only reports verified success after re-checking the lock status
> on the modem itself. See [`docs/PROBE.md`](docs/PROBE.md).

## Features

- **Home** — Hero hardware status card, quick-action shortcuts, safety banner, and live device telemetry (IMEI, firmware, carrier, gateway, USB/ADB/web-admin status).
- **Connect** — Enumerates attached USB OTG devices via Android `UsbManager` (flagging likely Unisoc/Spreadtrum/ZLT/ADB interfaces), checks ADB availability, and scans the active network gateway plus `192.168.0.1` / `192.168.1.1`.
- **Probe** — Read-only diagnostic probe checking USB, ADB, gateway reachability, and web-admin endpoints (`/`, `/index.html`, `/login.html`, `/api/deviceinfo`, `/goform/getStatus`).
- **Unlock** — Step-by-step wizard supporting Method A (Web-admin super-admin), Method B (Firmware flash validation with Android file picker & backup confirmation), and Method C (ADB checks).
- **Logs** — Timestamped live monospace console with copy, share, and clear actions.
- **Settings** — Language (`فارسی` RTL / `English` LTR) and theme (`Dark` / `Light`) persisted via Jetpack DataStore.

## Build

Requires Android SDK 36, JDK 21, and Gradle 9.3.1:

```bash
gradle :app:assembleDebug
```

## License

MIT — see [LICENSE](LICENSE).
