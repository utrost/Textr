# v0.6-beta validation

The [public prerelease](https://github.com/utrost/Textr/releases/tag/v0.6-beta) was built from merge commit `95ce91ce4b046fdcda12c0e3f5f3e891a98461c4` (version code 6). The [exact-commit CI run](https://github.com/utrost/Textr/actions/runs/47652445957) completed successfully with build/unit/lint, API 29 and API 36 jobs. The API 36 job failed in its first attempt when Android omitted two WebView text nodes, then passed unchanged on the second attempt. An earlier [branch CI run](https://github.com/utrost/Textr/actions/runs/47649926178) also passed all three jobs. A passing run does **not** establish reliable spoken accessibility; [#59](https://github.com/utrost/Textr/issues/59) retains the failure evidence and independent platform reproduction.

The release packager checked the exact CI source, non-debuggable manifest, package ID `de.utrost.textr`, version `6 / 0.6-beta`, minimum API 29, bundled license notices, and the absence of app network and broad-storage permissions. The APK has one v2 signer with certificate SHA-256 `c1d77da2ee71aa6237a2e5edbde09abf399d1613185a3e28a5c607ed531e7ce6`. The production key and credentials are outside Git; their independent secure backup was confirmed before publication.

| Asset | SHA-256 |
| --- | --- |
| `Textr-0.6-beta.apk` | `e73b02ef16e608160c163ce361f3f12a398c17f881f425e71d22ec06b2ab53a5` |
| `Textr-0.6-beta-source.tar.gz` | `06ec88d4f8a7e1ac10bc4a9884ef3b1410cf3d6c285d48d193b1cefcda24ca63` |

All draft assets were downloaded and compared byte for byte with the verified local package. A fresh `git archive` of the merge commit matched the source tarball. The anonymously downloaded public APK matched the local APK, fresh-installed and launched on a disposable API 36 emulator. A code-5 rehearsal APK signed by the same production key upgraded to the downloaded code-6 APK while preserving an app-private marker. This tests same-key updates; private development-signed alphas and future F-Droid-signed builds use different certificates and cannot update in place.

Physical document providers, spoken TalkBack behavior and foldable hardware remain unverified. Keep [#56](https://github.com/utrost/Textr/issues/56) and [#59](https://github.com/utrost/Textr/issues/59) open.
