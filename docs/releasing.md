# Release signing

The [first public beta, v0.6-beta](https://github.com/utrost/Textr/releases/tag/v0.6-beta), was published on 6 December 2026. The [stable v0.7.0 release](https://github.com/utrost/Textr/releases/tag/v0.7.0) followed on 13 December, and [v0.8.0](https://github.com/utrost/Textr/releases/tag/v0.8.0) on 27 December, using the same production signing identity. See [v0.8.0 validation](validation-0.8.0.md). Its key remains outside Git with the owner's independently backed-up credentials. Earlier development-signed alpha drafts remain private and immutable.

Release APKs use an owner-controlled signing key. The repository and pull-request CI never contain a key or password. Debug APKs use Android's separate development key and cannot replace a release installation (or vice versa) unless signed by the same identity; uninstalling removes private settings/history.

## Private 0.1-alpha test build

On 18 November 2026 the owner requested a release APK for private testing, uploaded to the repository. This authorizes a **draft prerelease**, not public publication or production-key selection. The release variant is version `0.1-alpha` (code 1), signed with the existing local Android development identity. Its private key and temporary properties file stay outside the repository and release assets. Future production builds use a separately retained owner key; changing identities requires uninstalling this alpha, which removes private settings/history.

The draft includes the APK, SHA-256 checksum, public signing certificate fingerprint, and exact tagged GPLv3 source. Draft assets require repository write access; publishing the draft would make the testing APK public.

## Private 0.2-alpha update

The owner requested a new release on 20 November 2026. Version `0.2-alpha` (code 2) includes the roadmap implementation from PR #96 and retains the 0.1-alpha development signing identity for in-place updates. It remains a draft prerelease for private testing; production signing is deferred. See [release notes](release-notes-0.2-alpha.md) and the [private draft release](https://github.com/utrost/Textr/releases/tag/untagged-91b226e699ea4047e362).

## Private 0.3-alpha update

The reliability release requested on 20 November 2026 is version `0.3-alpha` (code 3), including merged PR #117. It reuses the previous alphas’ development signing identity and remains a draft prerelease. See [release notes](release-notes-0.3-alpha.md). Earlier tags and artifacts remain immutable.

## Prepare the signing identity

Reuse an existing Textr release key if one exists. Losing it prevents updates to installations signed with it. For a first release, the owner can create a key outside the checkout with JDK 17's `keytool`:

```sh
keytool -genkeypair -keystore /secure/path/textr-release.p12 \
  -storetype PKCS12 -alias textr -keyalg RSA -keysize 4096 -validity 10000
```

This command prompts for credentials; do not put passwords in shell arguments, logs, issues, or GitHub comments. Use restrictive filesystem permissions and retain an encrypted backup and recovery instructions under the owner's control. Keep the same key for future versions. A disposable test key must never be used for public releases.

Create a private properties file outside the checkout, readable only by the owner:

```properties
storeFile=/secure/path/textr-release.p12
storePassword=YOUR_PRIVATE_PASSWORD
keyAlias=textr
keyPassword=YOUR_PRIVATE_PASSWORD
```

This uses Java properties syntax: escape backslashes and special characters as necessary. `storeFile` should be an absolute path. Do not commit this file, even temporarily. No credentials are needed for debug builds or CI.

## Build and verify

From a clean checkout of the intended release commit, with JDK 17 and SDK 36 configured:

```sh
TEXTR_SIGNING_PROPERTIES=/secure/path/textr-signing.properties ./gradlew :app:assembleRelease
```

Without this environment variable or required fields, release builds fail with an explanation. The output is `app/build/outputs/apk/release/app-release.apk`. Check the signature with the SDK's Build Tools 36.0.0:

```sh
"$ANDROID_HOME/build-tools/36.0.0/apksigner" verify --verbose --print-certs app/build/outputs/apk/release/app-release.apk
"$ANDROID_HOME/build-tools/36.0.0/aapt" dump badging app/build/outputs/apk/release/app-release.apk
"$ANDROID_HOME/build-tools/36.0.0/aapt" dump permissions app/build/outputs/apk/release/app-release.apk
sha256sum app/build/outputs/apk/release/app-release.apk
```

Record the public certificate SHA-256 fingerprint with the release. Confirm `de.utrost.textr`, the intended version, minimum API 29, target API 36, no network/broad-storage permission, and packaged licenses. Confirm the release is not debuggable. Test clean installation and replacement of a previous version signed with this identity using `adb install -r`; settings and recent references must survive.

Version defaults are in `app/build.gradle.kts`. For a disposable upgrade rehearsal only, `-PtextrVersionCode=4 -PtextrVersionName=0.3.1-test` produces a higher-version test APK. Public upgrades must increment the committed version code and use the retained release key.

## Publish

Complete the [roadmap](roadmap.md) release gates and record emulator evidence in the validation record. Create a version tag pointing at the tested source commit, publish the signed APK with a SHA-256 checksum, certificate fingerprint, release notes, and matching GPLv3 source. GitHub's tag source archives must correspond to that exact commit. Keep private keys and properties files outside release assets. Store publication is outside v1.

## Optional Play bundle preparation

The same private signing configuration supports `:app:bundleRelease`. Output: `app/build/outputs/bundle/release/app-release.aab`; verify with JDK `jarsigner -verify -verbose -certs`. Use an owner-approved upload/signing identity only. AAB files are not directly installable APKs. See [Play preparation](store/readiness.md) for key compatibility, listing drafts and the remaining account-dependent gates. Preparation does not authorize key creation, upload or publication.

## Verified release-draft automation

Version defaults advance to **0.8.0 / code 8**, above the published 0.7.0 (code 7). `scripts/prepare-release.py` packages only an explicit clean source commit/tag with a successful Android-checks CI run for that exact SHA, including build/unit/lint and successful API 29 and API 36 jobs (skips are refused). For PR runs, the recorded CI base must already be an ancestor of the source so GitHub’s tested merge tree equals that exact head; otherwise include the base and retest or use an exact-commit push/manual run. It never selects “latest”, overwrites a local/remote release tag or release, publishes a draft, or creates a key. The owner-signed path and standard [F-Droid signing](fdroid/README.md) are separate: F-Droid uses the explicit unsigned release property and its own signing identity.

```sh
python3 scripts/prepare-release.py --ref EXACT_COMMIT --previous-version-code 7 --release-kind public-stable --dry-run
ANDROID_HOME=/path/to/sdk python3 scripts/prepare-release.py \
  --ref EXACT_COMMIT --previous-version-code 7 --ci-run SUCCESSFUL_RUN_ID \
  --release-kind public-stable --signing-properties /secure/path/textr-signing.properties \
  --expected-certificate APPROVED_SHA256 --output /private/path/Textr-0.8.0
python3 scripts/prepare-release.py --verify-dir /private/path/Textr-0.8.0 \
  --expected-certificate APPROVED_SHA256
```

Check `--help` for the complete interface. Packaging builds a temporary archive of that commit using the committed version defaults, verifies package/version/non-debuggable manifest/permissions/notices and the explicitly anchored signing certificate, then includes exact source, build metadata, public fingerprint, notes and complete SHA-256 coverage. Output must be new and outside the checkout. Signing properties must be outside the checkout; retain keys and build logs privately. No credentials enter the package.

`--release-kind public-stable` creates a normal release **draft** with stable notes and pins the published beta’s production certificate, so an accidental key change cannot break in-place updates; `public-beta` creates a prerelease draft. The default private-alpha mode remains available for earlier workflows. Add `--upload-draft` only after local verification. It creates a new draft, downloads its assets again, verifies them and compares every downloaded byte with the local package. It checks remote lightweight/annotated tags against the exact commit and, only for upload, creates a missing public source tag without force before requiring that tag for the draft. A failure leaves existing versions unchanged; a newly created source tag or draft may remain, so inspect it before retrying. This is not public publication. Version monotonicity compares against the explicit prior release code.

For `v0.6-beta`, the owner confirmed an independent secure backup of both the production keystore and its credentials before the verified draft became a public prerelease. The public download, SHA-256, signing certificate, fresh installation and same-key upgrade were verified afterward. The production key is distinct from private-alpha and future standard F-Droid identities; switching channels requires reinstalling and loses local settings/recovery. Physical providers, human TalkBack and foldable hardware remain unverified beta limitations (#56); the WebView accessibility issue remains open (#59).

[Public beta](validation-public-beta.md), [v0.7.0](validation-stable.md) and [v0.8.0](validation-0.8.0.md) validation records list their exact sources, CI evidence, asset hashes and emulator checks.


## Verified private 0.5-alpha candidate

The [private 0.5-alpha draft](https://github.com/utrost/Textr/releases/tag/untagged-403cd7772a9feb20b00d) is generated by the release tool from `bedea968d6c8f641489813ee9e64c16986b4b5f0`, [CI](https://github.com/utrost/Textr/actions/runs/44970110287) and immutable `v0.5-alpha`. Both Android matrices pass 164 cases with no failures/errors/skips. The development certificate matches earlier private alphas, downloaded assets are byte/hash/signature verified, and the exact APK passes fresh API 29 installation plus 0.4 → 0.5 upgrade preserving legacy recovery/settings/references on API 36. A copied package with altered APK bytes is refused by local verification. The unsigned tagged-source F-Droid build also passes; it uses the separately selected standard F-Droid signing channel. [Complete evidence](validation-roadmap-completion.md). No production key or external submission was created.
