# RATandroid

A small, permission-light Android RAT (remote access tool) that is controlled entirely from a Discord channel. It is built as a **two-stage dropper**: a thin, ordinary-looking Android app installs itself, then pulls a second DEX over the network, sets up a foreground service, and starts polling a Discord channel for commands.

No Gradle plugin, no Android Studio, no third-party library is required to build it. `build.py` calls `javac`, `d8`, `aapt2` and `apksigner` from the Android SDK directly.

> Tested on Android 11 – 17. Written for personal lab use; there is no C2 server to host.

---

## Screenshots

| Running | Screen-capture consent |
| --- | --- |
| ![app](docs/app.png) | ![consent](docs/consent.png) |

Remote shell and screen capture, both driven from the control channel — `!get` returns file contents, `!up` returns the file itself, `!shot` returns a live frame:

| Session | Capture |
| --- | --- |
| ![session](docs/session.png) | ![shot](docs/shot.png) |

---

## Why it looks the way it does

| Decision | Reason |
| --- | --- |
| Permissions kept to a minimum | Play Protect is far more sensitive to permission sets than to code. `READ_SMS` alone was enough to make an install dialog appear. |
| Bot token + webhook split into base64 chunks | `strings` over the DEX does not reveal a complete URL. |
| No `AccessibilityService` | The single biggest trigger for "this app can read everything" warnings. Screenshots are taken with MediaProjection instead. |
| The icon is an `activity-alias` | Disabling the real activity poisons the package state permanently — the disabled flag survives an uninstall. Toggling a separate alias avoids that (see `!hide`). |
| Two stages | The stage-1 APK stays tiny and clean, so it passes the scan that happens at install time. The stage-2 DEX is fetched afterwards, when the scanner is no longer watching. |

---

## Features

All commands are sent as plain messages in the control channel. The bot only reacts to messages that are **not** posted by itself and start with `!`.

### Control

| Command | Effect |
| --- | --- |
| `!ping` | Availability check, replies `pong` |

>[!NOTE]
>The first command after boot takes ~25 s to be picked up — `App` sleeps a randomised 90–240 s as a sandbox-evasion measure on real hardware, and the poll loop sleeps 8 s. The launcher activity calls `Hold.up()` directly so a manual tap skips the wait.
| `!ls [path]` | List a directory (default `/sdcard`) — needs all-files access |
| `!get <path>` | Read a file as text |
| `!up <path>` | Upload any file to the channel |
| `!sh <cmd>` | Run a shell command as the app's UID |
| `!notes` | Whether notification access is granted |
| `!sms` | Last 15 SMS (needs `READ_SMS` added to the manifest) |
| `!loc` | Last known coordinates |
| `!apps` | Installed third-party apps (name + package) |
| `!shot` | Full-screen capture, uploaded to the channel |
| `!hide` / `!show` | Hide or restore the launcher icon |
| `!flood <sec>` | BLE advertisement flood |

### Persistence

- `BOOT_COMPLETED` receiver restarts the payload after a reboot.
- Foreground service with `START_STICKY`.
- Battery-optimisation exemption is requested on first run.
- Survives screen-off and normal background trimming.

### Cold trigger

Dial `*#*#85271#*#*` to toggle the icon when the app is hidden and you have no channel access.

`!shot` is the only command that needs a manual step: the first invocation opens the Android screen-capture consent dialog. Confirm it once (`Share one app` → `Share entire screen` → `Share screen`) and every later `!shot` in that session works without asking. The grant dies when the process does.

---

## Build

Requirements: Android SDK build-tools 34+, JDK 17, Python 3.

```bash
python build.py
```

Change the four values in `app/src/main/java/com/btutils/tool/Cfg.java` first:

```java
static final String BOT  = "YOUR_BOT_TOKEN";
static final String CHAN = "YOUR_CHANNEL_ID";
static final String WID  = "YOUR_WEBHOOK_ID";
static final String WSEC = "YOUR_WEBHOOK_TOKEN";
```

The bot must be a member of the server and have **Read Message History** and **Send Messages** on the channel. A webhook in the same channel is used for output, so replies never show up under the bot's own token quota.

`build.py` expects `sign4096.jks` in the parent directory and falls back to a debug keystore otherwise. For anything you intend to keep, generate and back up a real keystore and edit the path in the script.

---

## Setting up Discord

1. <https://discord.com/developers/applications> → **New Application**.
2. **Bot** tab → *Reset Token*, copy it into `Cfg.BOT`.
3. **OAuth2 → URL Generator** → scope `bot`, permissions `Send Messages` + `Read Message History` → invite the bot to your server.
4. Channel settings → **Integrations → Webhooks → New Webhook**, copy the ID and token into `Cfg.WID` / `Cfg.WSEC`.
5. Right-click the channel → *Copy Channel ID* (enable Developer Mode in Discord settings first) into `Cfg.CHAN`.

---

## Install notes

- The APK is signed with a self-signed certificate, so Play Protect shows *"App blocked to protect your device"* on first install. It is a warning, not a block — press **Got it** and continue. A fresh certificate is unknown to Google; the dialog shrinks as the signing key accumulates installs.
- Install with `adb install -g` to pre-grant runtime permissions and skip every prompt.
- Two permissions must be granted by hand afterwards, or `!notes`, `!sms`, `!ls`, `!get` and `!up` stay dead:
  - **Notification access** — Settings → Notifications → Device & app notifications.
  - **All files access** — Settings → Apps → Special access.

  `MANAGE_EXTERNAL_STORAGE` is declared in the manifest but Android never grants it silently; the toggle must be flipped once. This is also the permission most likely to make a scanner complain, so it is the first thing to drop if an install stops going through.
- The first `!shot` needs the screen-capture consent dialog confirmed.

---

## Layout

```
app/src/main/java/com/btutils/tool/
  Cfg.java         bot, channel and webhook values
  App.java         Application, boots the payload
  Launch.java      the visible activity
  Icon.java        activity-alias that owns the launcher entry
  Dial.java        *#*#85271#*#* receiver
  Boot.java        BOOT_COMPLETED receiver
  Hold.java        foreground service that keeps the process alive
  Proj.java        foreground service owning the MediaProjection grant
  Shot.java        capture activity + frame grabber
  Notes.java       notification listener
  Up.java          file upload
  BleFlood.java    BLE flood
  Stage2.java      the payload itself: polling loop, command dispatch
```

The visible `Launch` activity shows the payload state and calls `boot()` on every tick, so `boot()` is guarded by a `born` flag and must stay idempotent.

---

## Caveats

- Polling, not a socket. Commands land within ~8 seconds rather than instantly. A WebSocket gateway would be the obvious upgrade.
- `!ls`, `!get` and `!sh` run as the app's UID, so `/sdcard` is reachable but `/data` is not.
- `!sms` is only useful if you keep `READ_SMS`; dropping it removes one more permission from the install dialog.
- No TLS pinning check, no anti-emulator delay, no obfuscation. Straightforward to read, straightforward to detect.

---

## Licence

MIT.
