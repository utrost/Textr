# v0.8.0 stable release validation

The [public stable release](https://github.com/utrost/Textr/releases/tag/v0.8.0) was published on 27 December 2026 from tag `v0.8.0`, pointing to merge commit `6a5297ae64216b366bc0cbcbd08eabe11fcdadcb`. It is version name `0.8.0`, code `8`, package `de.utrost.textr`, minimum API 29 and target API 36. The [exact-commit CI run](https://github.com/utrost/Textr/actions/runs/52172014732) passed build, unit tests and lint, plus 171/171 instrumentation cases on both API 29 and API 36 with no failures, errors or skips.

The release packager verified the non-debuggable manifest, the two expected signature-protected app permissions, bundled notices, matching source archive, checksums and the retained production certificate. Its uploaded draft assets were downloaded and compared byte for byte with the local package. GitHub now identifies `v0.8.0` as its latest normal release, neither draft nor prerelease.

| Asset or certificate | SHA-256 |
| --- | --- |
| [Textr-0.8.0.apk](https://github.com/utrost/Textr/releases/download/v0.8.0/Textr-0.8.0.apk) | `e3c2893ed9ba37e5b68dd75aef768a6c5a53c2e01f3f01d7002722e3066973f0` |
| [Matching source archive](https://github.com/utrost/Textr/releases/download/v0.8.0/Textr-0.8.0-source.tar.gz) | `b022a0d0fd7de3d35888c20d4945667fb002cb1e0c32d7bc9a0255da83c3c610` |
| Production signing certificate | `c1d77da2ee71aa6237a2e5edbde09abf399d1613185a3e28a5c607ed531e7ce6` |

The [published checksum file](https://github.com/utrost/Textr/releases/download/v0.8.0/SHA256SUMS) covers the other six attached assets. Separate public HTTP downloads of the APK, source archive and checksums matched the verified draft bytes. The public APK fresh-installed on an isolated API 36 emulator and opened to an empty Home with **Open file** and **New file**.

Before publication, the identical downloaded draft APK upgraded the production-signed v0.7.0 on that emulator in place. A synthetic Downloads document remained in Recents and **Continue reading**, reopened with its text intact, and the new action appeared. From the reader menu, **New file → Markdown** opened a blank draft. **Save as…** used Android's create-document picker and produced an exact UTF-8 file containing `Textr_080_Create` and `saved_from_signed_APK` on separate lines. The editor reported the saved revision and removed its recovery copy. A clean install of the draft APK also passed.

The production certificate matches v0.7.0 and v0.6-beta for in-place updates. Development-signed private alphas and future standard F-Droid-signed builds use different identities. No physical device was connected for this release. Physical provider edge cases, human spoken TalkBack and foldable transitions remain open in [#56](https://github.com/utrost/Textr/issues/56). The independently reproduced WebView accessibility omission remains open in [#59](https://github.com/utrost/Textr/issues/59); green emulator suites do not resolve it. Earlier [Lenovo tablet checks](validation-tablet.md) used development builds before New file was added.
