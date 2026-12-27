# Textr

Textr is an offline text reader for Android 10 and newer. Open a file from the system picker or another app, read it as plain text or a supported preview, and return to it later. Textr can also compare files and edit a **separate copy** of a TXT or Markdown document; it never edits the original. The current source adds creation of new TXT and Markdown files.

**Download v0.7.0:** [APK](https://github.com/utrost/Textr/releases/download/v0.7.0/Textr-0.7.0.apk) · [SHA-256 checksums](https://github.com/utrost/Textr/releases/download/v0.7.0/SHA256SUMS) · [Release notes and source](https://github.com/utrost/Textr/releases/tag/v0.7.0). The earlier beta remains available in [past releases](https://github.com/utrost/Textr/releases).

**New file** is in the current source and planned for the next signed APK. The v0.7.0 download above does not include it yet.

| Markdown preview | JSON structure | Edit a copy |
| --- | --- | --- |
| ![Markdown preview](docs/images/reading-markdown.png) | ![JSON structure navigation](docs/images/reading-structure.png) | ![Copy editor](docs/images/reading-editor.png) |

## What you can do

- Read everyday text, logs, configuration files, Markdown, JSON/JSONL, CSV, calendars and source code up to **5 MiB**. [Supported formats and limits](docs/formats.md)
- Search and copy text; switch between plain text, highlighting and available previews. Adjust fonts, wrapping and light/dark appearance. Source line numbers are on by default and can be turned off in **Reading settings**.
- Continue from a saved position, save bookmarks and organize file references in collections. An optional sidebar uses wide tablet or foldable screens.
- Compare two sources, export an exact patch, or edit and save a separate TXT/Markdown copy. The current source also creates blank TXT and Markdown files. [Editing and recovery](docs/editing-copies.md)
- Use English or German controls and offline help. No account, ads, analytics or app network permission.

## Install and open a file

Download the APK and `SHA256SUMS` above. Check the APK checksum, install it on Android, then tap **Open file** or choose Textr from another app's **Open with** menu. Android offers **Always** only for some sending apps and reported file types; Textr cannot claim every extension as a default. [Installation guide](docs/installing.md)

The public APK uses the same production signing key as v0.6-beta, so it can update that beta in place. It cannot update the development-signed private alphas or a future F-Droid-signed build in place. Save any needed edited drafts before uninstalling a differently signed installation; uninstalling removes Textr's local settings, references and recovery. Original files stay with their document provider.

## Privacy and current limits

Textr processes documents on your device. It keeps recent-file references and reading settings locally; the editor keeps one private recovery draft until you save or discard it. External document providers can independently use the network, and tapped links open in another app. [Privacy policy](docs/privacy.md)

The stable APK passed 169-case emulator suites on Android 10 and 16, plus fresh-install and beta-upgrade checks. [Release validation](docs/validation-stable.md) records the exact source and public APK. Focused [Lenovo tablet checks](docs/validation-tablet.md) used development builds; physical-provider edge cases, spoken TalkBack behavior and foldable hardware still need acceptance. WebView 147 on that tablet intermittently omitted text or CSV cells from Android's accessibility tree; Textr offers a native source/table compatibility route. [Known issue](https://github.com/utrost/Textr/issues/59)

## Build and contribute

Install JDK 17, Android SDK Platform 36 and Build Tools 36.0.0, then set `ANDROID_HOME` and run:

```sh
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

The development APK is `app/build/outputs/apk/debug/app-debug.apk`. [Development guide](docs/development.md) · [Report an issue](https://github.com/utrost/Textr/issues) · [Contributing](CONTRIBUTING.md) · [Security reports](SECURITY.md)

Textr is licensed under **GPL-3.0-only**. See [LICENSE](LICENSE) and [dependency notices](app/src/main/assets/licenses/Attributions.txt).
