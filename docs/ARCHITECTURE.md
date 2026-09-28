# Architecture and investigation

Everything here was verified on the device (serial `E6PJT8JJZ9DELRAQ`) on 2026-09-22
and 2026-09-23, from logs and from decompiled system code (jadx 1.5.1 on
`TclSystemUI.apk` and `services.jar`). The decompiled sources lived in a session
scratchpad and are gone; re-pull and decompile them if you need to re-check a detail.

## The fault

The slider key is a mechanical switch read by the kernel driver `tswt`
(`/dev/input/event5`). Its contact bounces badly: one or two physical moves produced
92 GPIO interrupt edges (counter 137 -> 229). At rest in the OFF position it
occasionally opens by itself and the driver emits a false ON. Captured on 2026-09-22
at 10:31:05: one interrupt, code 592 (ON), nobody touched the key. No app or service
writes the paper-mode settings on its own; only key events do.

## Normal key chain

1. Driver `tswt` emits key code 592 (ON) or 593 (OFF).
2. Android maps them to `KEYCODE_TSWT_ON` / `KEYCODE_TSWT_OFF` (keycodes 343 / 344).
3. `PhoneWindowManager.interceptKeyBeforeQueueing` writes secure setting `TSWT_state`
   (343 -> 1, 344 -> 0). Its only gates are `isMiniTest` (factory mode) and
   `isUserAMonkey`. No setting can stop the write.
4. SystemUI `com.tcl.nxtpaper.NxtpaperComponent` observes `TSWT_state` with a
   `ContentObserver` (ignores `-1`), stores `keyState`, and applies the key preset
   `tct_nxtpaper_mode_select`.
5. The preset becomes the ink style `nxtpaper_ink_style_state` and the display color
   filter.

## Settings involved (`settings ... secure`)

| Setting | Meaning | Value we keep |
|---|---|---|
| `TSWT_state` | Key state as the system believes it. 1 = ON, 0 = OFF. | `0` |
| `tct_nxtpaper_mode_select` | Key preset. UI offers 0 = Color Paper, 1 = Ink Paper, 3 = Max Ink. | `2` |
| `tct_nxtpaper_switch_imm` | "Enter immediately": apply the preset with no confirmation dialog. | `1` |
| `nxtpaper_ink_style_state` | Current ink style. 0 = normal theme. | `0` |
| `nxtpaper_anim_prestage` | Internal animation flag. | `0` (cleared by the system) |

## Layer 1: the settings trick (scripts)

SystemUI also accepts preset `2`, which is not in the UI. It maps to style 0, the
normal theme. With that preset every key event ends in `applyTheme(style 0)`. The
current style is already 0, so the function returns and does nothing: no dialog, no
screen change, no animation. `tct_nxtpaper_switch_imm=1` skips the confirmation
dialog. Confirmed with SystemUI logs and with the real key:

    onKeyStateChange: keyState=true
    applyTheme: executeTheme = 0, selectedMode = 0

Harmless side effects: each key event sets `nxtpaper_anim_prestage=1` (cleared on the
next real animation) and calls `PowerManager.userActivity`, which resets the screen-off
timer if the screen is on. The Settings page "NXTPAPER zone" shows no mode selected.

## The hole: the dialog after a phone call

SystemUI registers a phone-state callback (`mKeyguardCallback`, a
`KeyguardUpdateMonitorCallback`, method `t1(int phoneState)`). The feature gate
`Y.N0()` returns a hard-coded `true`, so the callback is always registered.

1. A false ON arrives. PhoneWindowManager writes `TSWT_state=1`. With preset 2
   SystemUI shows nothing, but stores `keyState=true`.
2. A call rings or goes off-hook. SystemUI dismisses the key dialog if it is open.
3. The call ends (IDLE). SystemUI checks
   `keyState == true && current style (Cm.K.f(), = nxtpaper_ink_style_state) == 0 && dialog not showing`
   and calls `show()` directly. It ignores `tct_nxtpaper_mode_select` and
   `tct_nxtpaper_switch_imm`. The code exists to reopen a dialog that a call
   interrupted, but with preset 2 the condition holds whenever the key glitched to ON
   before the call.
4. The dialog (class `ss.L`) fills the screen and swallows the back key
   (`onKeyUp` with keycode 4 returns `true`). Its three options write
   `tct_nxtpaper_mode_select` = 0, 1 or 3, which gives the key its effect back.

Observed on 2026-09-22 at 19:27 (outgoing call, 51 s): the user had to pick
Color Paper, and `dumpsys settings` showed `tct_nxtpaper_mode_select=0` written by
`com.android.systemui`.

The dialog closes without a choice when `TSWT_state` becomes `0` (a real OFF event,
keycode 344, or `adb shell settings put secure TSWT_state 0`).

## Layer 2: the app

The app closes the hole by never letting `TSWT_state` stay at 1.

- `WRITE_SECURE_SETTINGS` is granted once with `pm grant`. It survives reboots and
  updates.
- `GuardService` is a foreground service (type `specialUse`) with one
  `ContentObserver` on `TSWT_state`, `tct_nxtpaper_mode_select` and
  `tct_nxtpaper_switch_imm`. Every change calls `Policy.enforce`.
- `Policy.enforce` writes `TSWT_state` 1 -> 0, and forces the preset to 2 and
  `switch_imm` to 1. It returns what it changed and logs it to a 40-line ring in
  `SharedPreferences`, shown in the app.
- `BootReceiver` starts the service on `BOOT_COMPLETED` and `MY_PACKAGE_REPLACED`.
  `onStartCommand` returns `START_STICKY`.
- `MainActivity` shows status and current values (refreshed every 2 s), the
  enable switch, a **Fix now** button (`Policy.enforce` by hand), the battery
  exemption request and the grant command.

SystemUI sees ON then OFF within milliseconds. With preset 2 and `switch_imm=1`, the
ON path is the no-op `applyTheme(0)` and the OFF path clears `keyState`, so after a
call the dialog condition is false.

Measured on the device: a simulated false ON was reverted in 12 ms. A simulated
Color Paper choice was reverted in under a second. A killed process came back. An
app update restarted the service and kept the grant.

## Rejected approaches (do not retry)

| Idea | Why it fails |
|---|---|
| `tct_nxtpaper_switch_imm=0` (confirm dialog on every ON) | Works, but the user found the recurring dialog unacceptable. |
| `grabkey` (`EVIOCGRAB` on `tswt`) as the main fix | Works while alive, but runs in adbd's cgroup (`/sys/fs/cgroup/system/uid_0/pid_<adbd>`, `system:system` 775). A `shell` process cannot move out. init kills the cgroup when adbd restarts on any USB state change. Wireless debugging prevents that restart but turns off on Wi-Fi change and reboot. |
| Remap key codes in the kernel (`setkeycode`) | The `tswt` driver does not support it. |
| `persist.*` property that makes SystemUI ignore the key | `shell` cannot write `persist.*` properties. |
| `nxtpaper_is_applying_theme=1` to make SystemUI ignore the key | Investigated; superseded by preset 2. |
| Bogus `nxtpaper_ink_style_state` so the post-call check fails | The first ON re-applies theme 0 and resets it. |
| Disable the phone-state callback | `Y.N0()` is hard-coded `true`. |
| Stop PhoneWindowManager writing `TSWT_state` | No gate except factory mode and monkey. |
| Delete `TSWT_state` or write `-1` | SystemUI ignores `-1`; the next glitch writes 1 again. |
| Root | Needs bootloader unlock, wipes the phone, affects warranty and banking apps. |

## grabkey (optional tool)

`tools/grabkey/grabkey.c` opens the input device named `tswt`, takes it with
`EVIOCGRAB`, and logs every swallowed key event. Android sees nothing while it runs.
Use it for tests or to collect evidence for a repair shop. It dies on reboot and on
adbd restart.

    aarch64-linux-android30-clang -O2 -o tools/grabkey/grabkey tools/grabkey/grabkey.c
    adb push tools/grabkey/grabkey /data/local/tmp/
    adb shell "chmod 755 /data/local/tmp/grabkey; (setsid /data/local/tmp/grabkey </dev/null >/data/local/tmp/grabkey.log 2>&1 &)"

## Debugging on the device

    adb logcat -d | grep NxtpaperComponent      # main buffer lasts a few hours
    adb shell dumpsys settings | grep -i nxtpaper   # shows which package wrote each value
    adb logcat -d -s DisableNxtpaperKey              # the app's own log tag
