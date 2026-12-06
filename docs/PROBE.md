# The probe step — what we need from a real locked KJ33

The KJ33 (Unisoc IVY510) carrier lock is a **firmware-level** lock: locked
units ship with a carrier firmware edition (e.g. DU, Irancell) and the
generic/unlocked behaviour comes from either a super-admin switch in the web
panel or flashing generic firmware. The exact sequence differs per firmware
revision, so **no unlock step in this app is treated as confirmed until a
real locked unit has been probed**.

## How to run the probe

1. Connect a **locked** KJ33 to the laptop (USB cable + LAN/Wi-Fi).
2. In the app: **Connect → Detect device**, then **Probe → Run probe**.
   (Or run the original `probe.py` — the app's probe is a port of it.)
3. Save the result (Logs screen → Copy logs) and send it to the developer.

The probe is **read-only**: it lists USB devices, runs `adb devices`,
GETs the web admin (`/`, `/index.html`, `/login.html`, `/api/deviceinfo`,
`/goform/getStatus`) and reports what responds. It changes nothing.

## What to record by hand (from the sticker / web admin)

- IMEI (15 digits)
- Firmware version, hardware version
- Carrier / operator edition (DU? Irancell? other?)
- What happens with a foreign SIM: "locked" message? unlock-code prompt?
  or just no internet with no message?
- Web admin login: default user/pass? Is there a super-admin login?
- USB: when connected by USB, what does Windows Device Manager show?
  (Unisoc / Spreadtrum / SPD / ADB / modem?)

## What the probe results decide

| Finding | Decides |
| --- | --- |
| Exact login endpoint + success marker | Method A can confirm logins |
| Lock-status field name (`simlock`? `lock`?) | Methods A/C can verify unlocks |
| Super-admin endpoint | Method A can attempt the switch |
| USB mode in EDL/flash (VID:PID) | Method B flash command line |
| `adb` reachable at all | Whether Method C is viable |
| Generic firmware file (`.pac`) source | Method B can actually flash |

Until those rows are filled in, the app validates everything it can
(tool present, firmware file exists, backup confirmed, device reachable)
and **refuses to run an unconfirmed command** — it reports
"needs verification on a real KJ33" instead of guessing.

## مرحله بررسی — چه اطلاعاتی از یک KJ33 قفل‌شده لازم است

قفل KJ33 در سطح فریمور است: نسخه‌های قفل‌شده با فریمور اپراتور (DU، ایرانسل و…)
عرضه می‌شوند. ترتیب دقیق آنلاک بسته به نسخه‌ی فریمور فرق می‌کند، پس تا وقتی
یک دستگاه قفل‌شده‌ی واقعی بررسی نشده، هیچ مرحله‌ای قطعی نیست.

۱. KJ33 قفل‌شده را با USB و LAN به لپ‌تاپ وصل کنید.
۲. در برنامه: «اتصال → تشخیص دستگاه»، بعد «بررسی → اجرای بررسی».
۳. نتیجه را از صفحه‌ی لاگ‌ها کپی کنید و بفرستید.

بررسی فقط اطلاعات می‌خواند و چیزی را تغییر نمی‌دهد. علاوه بر خروجی برنامه،
این موارد را دستی یادداشت کنید: IMEI، نسخه فریمور، نسخه اپراتور، رفتار دستگاه
با سیم‌کارت اپراتور دیگر، و اینکه در Device Manager ویندوز با USB چه چیزی
نشان داده می‌شود.
