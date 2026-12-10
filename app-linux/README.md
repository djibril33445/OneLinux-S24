# OneOS Linux Android App (`app-linux/`)

Standalone One UI (OneUIProject SESL, Maven Central — zero private tokens required) Android controller app for **OneOS Linux** (`applicationId = "com.onelinux.s24"`). Designed to coexist cleanly beside the original OneOS Android-guest app (`com.fahadali.oneos`) with zero merge conflicts against upstream `app-android/`.

## Features (v1)

- **Device & staging inspection:** Reads active `device.env`, `distro.env`, `BUILD.stamp`, `system.raw` format (`ext4`/`erofs`) & SHA-256, and free storage via a strictly allowlisted root helper (`assets/root/oneos_linux_root.sh`).
- **Session options (`user.env`):** Controls `/mnt/oneui` access (`ro` default, `rw` behind an explicit warning dialog, or `0`), Desktop Environment (`KDE Plasma Mobile + DeX`, `KDE Plasma Desktop`, `Omarchy A`, `COSMIC`), refresh rate (`120`/`90`/`60 Hz`), GPU backend, CPU thermal cap, and Linux lockscreen.
- **Image import & remote download:**
  - Import local `.ext4` / `.erofs` / `.gz` images via Android SAF with streaming decompression and SHA-256 verification.
  - Browse GitHub Releases (`djibril33445/OneLinux-S24`) or enter a direct HTTPS URL to download and install images into `/data/local/tmp/oneos/system.raw`.
- **Logs & maintenance:** Built-in One UI log viewer (`takeover.log`, `session-inner.log`, `kwin.log`, `oneos-dex-session.log`, `gpu-choice.txt`, `system.fsck.log`) and safe persistence reset (`persist-reset.sh`).

## Build & Test

```sh
cd app-linux
./gradlew testDebugUnitTest assembleDebug
```

Output APK: `app-linux/app/build/outputs/apk/debug/app-debug.apk`.

## Design: Material 3 Expressive (sage + emerald `#2FBF66`, Google Sans Flex)

- **Themes**: light by default, dark via `values-night` and the Sun/Moon segment of the floating toolbar
  (`ui/expressive/ThemeController.kt`, persisted, applied in `OneLinuxApp`). Tokens live in `res/values/colors.xml` /
  `res/values-night/colors.xml` (`ol_*`): surface `#EFF4EA` / `#161A14`, containers `#DCE8D4`+`#E5EFE0` / `#2C3528`+`#3C4637`,
  primary `#2FBF66` with `#0A2414` on-primary, on-surface `#161A14` / `#EFF4EA`.
- **Typeface**: `res/font/google_sans_flex_vf.ttf` (variable, OFL, see `assets/licenses/`) wrapped by three families that pin the
  `wght` / `ROND` / `opsz` axes: `google_sans_flex` (UI), `google_sans_flex_title` (ROND 50, opsz 28) and
  `google_sans_flex_display` (ROND 100, opsz 48, Emphasized). Numbers use `tnum`.
- **Shapes**: 28 dp cards, 20 dp preference tiles with 4 dp gaps, pill toolbar, 6 dp inner / pill outer corners in button groups.
- **Components** (`ui/expressive/`): `WavyProgressView` (drop-in `ProgressBar`), `SpringFloat` / `Springs` (spring physics press and
  entrance), `ButtonGroups` (connected groups), floating toolbar + extended FAB in `activity_main.xml`, split button
  ("Copy | v" -> Share / Reload) in `activity_log_viewer.xml`.
