# Textr 0.8.0 — stable release candidate

Textr 0.8.0 adds **New file** to Home and the reader menu. Choose plain text or Markdown to start a blank draft, then use **Save as…** to select a filename and destination in Android's system picker. Empty files can be saved. A new draft uses the existing single private recovery slot; an earlier unfinished draft must be resumed or discarded before another can begin. Canceling the picker keeps the draft.

The app remains an offline Android 10+ text reader with search, previews, collections, comparison and editing of separate copies. It does not modify an opened original. There are no accounts, ads, analytics or app network permission. External document providers can independently use the network.

Version code **8** uses the same production signing certificate as v0.7.0 and v0.6-beta, allowing an in-place update with local settings, recent references and private edit recovery preserved. Development-signed private alphas and standard F-Droid-signed builds use different certificates; Android will not update them with this APK. Save needed private drafts before uninstalling a differently signed installation.

The implementation passed its pull-request build, unit tests, lint and Android 10/16 emulator suites. Exact-commit release validation and APK installation checks will be recorded before publication. Human spoken TalkBack behavior, physical provider edge cases and foldable hardware remain unverified. The intermittent WebView accessibility issue remains open in [#59](https://github.com/utrost/Textr/issues/59); see [#56](https://github.com/utrost/Textr/issues/56) for device acceptance.

The signed APK, matching source, checksums and certificate record will be linked after publication. Play and F-Droid distribution are separate.
