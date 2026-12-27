# v0.7.0 stable release validation

The [public stable release](https://github.com/utrost/Textr/releases/tag/v0.7.0) was published on 13 December 2026 from tag `v0.7.0`, pointing to merge commit `bab2c13c4910fd648a7ab7d64fbd72a9d9109ae6`. It is version name `0.7.0`, code `7`, package `de.utrost.textr`, minimum API 29 and target API 36. The [exact-commit CI run](https://github.com/utrost/Textr/actions/runs/49149138737) passed build, unit tests and lint, plus 169/169 instrumentation cases on both API 29 and API 36 with no failures, errors or skips.

The release packager verified the non-debuggable manifest, permissions, bundled notices, matching source, checksums and signing certificate. The downloaded draft assets were compared byte for byte with the locally packaged assets. The release was published as a normal release, neither draft nor prerelease; GitHub's latest-release endpoint identified `v0.7.0` at publication.

| Asset or certificate | SHA-256 |
| --- | --- |
| [Textr-0.7.0.apk](https://github.com/utrost/Textr/releases/download/v0.7.0/Textr-0.7.0.apk) | `d69099e004690f3115278cdd23ae590fbe062401ab4b9bbe313b9c4f9adc575c` |
| [Matching source archive](https://github.com/utrost/Textr/releases/download/v0.7.0/Textr-0.7.0-source.tar.gz) | `45121e0757c5af634ada8ce5e9d83ce630592c25d21a316ac36f9e7455541f25` |
| Production signing certificate | `c1d77da2ee71aa6237a2e5edbde09abf399d1613185a3e28a5c607ed531e7ce6` |

The [published checksum file](https://github.com/utrost/Textr/releases/download/v0.7.0/SHA256SUMS) covers the other six attached assets. A separate public HTTP download of the APK and checksums matched the verified draft bytes. The downloaded public APK installed cleanly on a disposable API 36 emulator and opened to an empty Home with **Open file**. Before publication, the identical draft APK upgraded the production-signed v0.6-beta in place on that emulator. A synthetic DocumentsUI file remained in Recents, reopened correctly, and Find returned one match for its marker. A clean install of that draft APK also passed. The same signed APK installed on a connected Lenovo Android 15 tablet; the tablet was locked, so no release-binary reader check was performed there.

The production certificate matches v0.6-beta and supports in-place updates. Development-signed private alphas and future standard F-Droid-signed builds use different identities. Physical-provider edge cases, human spoken TalkBack and foldable transitions remain open in [#56](https://github.com/utrost/Textr/issues/56). The independently reproduced WebView accessibility omission remains open in [#59](https://github.com/utrost/Textr/issues/59); emulator success does not resolve it. [Tablet development-build evidence](validation-tablet.md) records focused provider and performance checks separately.
