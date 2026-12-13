# Lenovo tablet validation — 13 December 2026

This records **development debug builds** of the reader convenience follow-up (#131–#135), not a published release APK. The benchmark APK SHA-256 is `13ad5ca074a13060ec7d8a40f1845f1fdcfab138fe5dd6d7e71704e8585b17f5`; the tablet-tested timeout-recovery APK is `ca6079c6a24b0bbd3bcbc6c7288df525a973ffc7cc2f40e150633cc59a6259e3`. A later filename-suggestion edge case was verified by unit tests after the tablet run. The connected physical device is a Lenovo TB370FU tablet running Android 15 (API 35), display 1840 × 2944 at density 340, with Android System WebView `147.0.7727.137`. Only synthetic test-provider and Downloads files were used; no personal documents were opened.

After merging the source-line-number change from `main`, a full 169-case device suite was attempted with development APK SHA-256 `46f9548024302d95f2537c014328abde6a65379b4ee071d3412cabd8e4e74a75`. It was stopped after five cases started: one passed, three timed out waiting for the reader, and the fifth was still running. A separate wrap-toggle case also timed out in reader setup. During the isolated case, Android's ActivityManager logged that it could not launch Textr's WebView sandbox services because the processes were **marked bad**. This follows the earlier post-probe renderer stalls described below. The attempt does not establish a full-suite result or a feature regression; the pending full hardware beta remains open. The app's bounded render timeout presents recovery controls when this occurs.

## Reader behavior

The focused instrumentation run passed Continue reading with saved position and history removal, per-document wrap persistence without changing global defaults, and Previous/Next position travel. The collection-add case completed the save but its first run attempted to find the toolbar immediately after the dialog closed; a refreshed UI locator passed on rerun. On the final APK, three of four cases passed together; Continue reading timed out while Android still refused its WebView sandbox services, then passed as an isolated case once Android launched a new service. The failed run is retained as a device-environment finding, not relabeled a clean four-case pass. Unit tests, lint, debug APK and instrumentation APK builds pass. These checks cover app behavior on this tablet, not broad provider interoperability or human spoken accessibility.

The existing CSV source compatibility test passed through three preview/source/recreation cycles. The native selected-text search test also passed. A separate native CSV cell-navigation case initially stopped on a stale UiAutomator popup object after recreation; its control locator was refreshed, and the targeted rerun passed its four navigation cycles. The original failed run remains a test-harness finding.

## Downloads provider and large files

Textr opened a synthetic 69-byte TXT file selected from the tablet's real **Downloads** root in Android DocumentsUI. The filename, complete text and reading status rendered. After a normal background process kill, Home offered Continue reading, and the same Downloads document reopened to a ready reader with its saved grant intact.

A separate forced-stop run after the intensive standalone probe and instrumented cases stalled at “Laying out document…” after the internal page request was intercepted. Temporary callback tracing showed no later page-finished callback; Android logged that its WebView sandbox service could not launch because the process was marked bad. Clearing only test-created Textr app data did not immediately reset that Android service state. Later Android launched a different sandbox service and normal provider reopening passed. This is **not evidence that the Downloads grant was lost**. The timeout-recovery build replaced the indefinite spinner with “document view stopped working” and Retry/Open file actions after 25 seconds for the small file. The temporary tracing was removed from the final source.

The existing 5 MiB fixture benchmark passed for both plain source and Markdown source fallback. Metrics are one cold instrumented run per fixture, from `TextrBenchmark` logcat on the feature/benchmark APK; they are observations, not device-wide performance promises:

| Fixture | Open | End-marker search | App PSS after search |
| --- | ---: | ---: | ---: |
| `boundary.txt` (5 MiB plain text) | 3,463 ms | 678 ms | 320,859 KiB |
| `large-markdown.md` (5 MiB, source fallback) | 3,441 ms | 698 ms | 331,754 KiB |

## WebView accessibility issue #59

The independent [WebView bridge probe](../tools/webview-probe/README.md) ran 30 iterations, with four source/table/recreation/return observations each. **37 of 120** visible synthetic markers were absent from Android's accessibility nodes within the fixed five second lookup on WebView 147. The instrumentation case failed as designed; no assertion was waived. A local failure screenshot was inspected: `ProbeCell_0005_END` was visibly rendered while its recreated-table node was absent. The screenshot was not committed because it also captured the tablet dock. This fixture has no Textr reader code or document provider. The result extends the earlier WebView 133 emulator reproduction to newer WebView on physical hardware; it does not identify which layer is responsible or measure spoken TalkBack behavior. Keep #59 open and retain Textr's native CSV/source route.

## Open physical acceptance

Human TalkBack speech, real-provider slow/offline/revoked access, a hardware keyboard, and Magic V6 fold/unfold behavior remain unverified. TalkBack is installed but its accessibility service was not enabled during these automated checks; no device settings were changed. This tablet is not foldable. The signed v0.7.0 APK later installed on this tablet, but its lock screen prevented a reader check at release time; see [stable validation](validation-stable.md). These development checks do not retroactively validate either release binary. See the [physical beta checklist](beta-checklist.md).
