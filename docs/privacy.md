# Textr privacy policy

Reader recovery may temporarily retain the last ready document snapshot in memory while another file opens or fails. It is bounded by the existing reader limits, released on returning home or replaced when the next document is ready, and not written to history or a recovery file. Output operation metadata also retains a categorical failure reason, without exception messages or file contents.

Updated: 21 November 2026 (including roadmap completion changes). Applies to the Textr Android app (`de.utrost.textr`), maintained by [utrost](https://github.com/utrost) in the [Textr project](https://github.com/utrost/Textr).

Textr reads original documents without changing them and offers explicit export and editing of separate text/Markdown copies. It has no accounts, advertising, analytics, developer-operated backend, or Android network permission. Textr does not send your documents or usage information to its maintainer.

## Documents and local data

Files you choose are read and processed on your device. Original documents remain unchanged. Viewing and comparison keep contents in memory; recent files, open-document state and bookmarks do not retain those contents on disk. Creating a new file and editing a copy use the recovery storage described below.

Textr stores settings and references locally in its app-private storage: document URIs, display names, opening times, pinned status, approximate positions, display/format/encoding/CSV choices, global/per-document typography, and granted access references. Bookmark records also contain names you enter and a SHA-256 fingerprint of decoded source to detect changes. Search text is retained in memory for the current session, not saved with document history on disk. Up to 30 recent files, five open documents and 100 bookmarks are supported. Named reading collections store only names and document references: up to 20 collections, 30 references each and 200 memberships overall. Removing recent history leaves collections intact; delete collections or their members separately.

The app excludes its private data from Android cloud backup and device transfer. Its WebView disables JavaScript, DOM storage, network loading, remote images and file/content access; it does not intentionally cache documents for later reading. WebView's own app-private runtime files may be managed by Android.

## Explicit output documents

Patch export creates a new UTF-8 file from the exact comparison snapshots through the same explicit picker flow. Active display filters never remove changes from the exported patch. Save Markdown as creates a new user-selected file from the bounded HTML reading conversion; the copy editor uses the same explicit output flow for edited TXT/Markdown. The original is not edited. Pending output content stays in a retained in-memory session. Private output-operation metadata contains the destination reference/name and outcome, with no document contents, so interrupted/confirmed writes can be reported after process death. Acknowledging the outcome clears that record. The app requests no broad storage access and retains no output write grant. Failed/cancelled output cleanup is best effort; an identified partial output may need removal through your file manager. Exported documents remain with the selected provider until you remove them.

## Quality-of-life session state and save-location preference

Reading continuity retains up to 20 backward and 20 forward reading locations per document (five documents), recent-file filters and up to five explicitly closed reader entries in memory. A new jump clears forward locations. Closed URI entries contain metadata only; at most one closed shared-text snapshot is retained within the existing source limit. These states survive activity recreation and disappear on process loss. Closed entries retain no extra provider grants; clearing history clears closed history too. Draft preview renders an in-memory revision without creating additional recovery or output files.

One successful output document URI is stored separately as a system-picker location suggestion, without content, paths derived from it, or retained write grants. Failed/cancelled saves do not change it. **Reading settings → Forget last save location** removes it; history clearing does not. This preference is excluded from app backup/device transfer. The screen-awake preference uses only the foreground window flag. Native selection search passes selected text within Textr through a signature-protected Android text-processing action; it does not use the clipboard or add network access.

## Sharing, copying, providers and links

Only your explicit Share file or Open with action creates a temporary app-private copy of the original bytes for another app, with read access. At most 20 copies are retained. Copies older than 24 hours are removed on the next Textr start or share, not by a background timer; Android may clear cache earlier. Short shared text can be sent directly as text, while larger shared text is shared as a UTF-8 file. Recipients can keep their own copies under their own policies.

Copying selected text or using Copy all places text on the Android clipboard, which is managed by Android and may be accessible to other apps subject to platform restrictions. Clearing Textr history does not clear the clipboard or recipient copies.

A document provider selected in Android’s picker may use its own network access to retrieve files. Textr’s lack of network permission does not prevent that provider from using the network. Tapped web/email links, source links, privacy links and issue links open in an external app. Those apps and websites have their own privacy practices; automatic remote resources in document previews are blocked.

Textr opts out of WebView usage metrics. Android/WebView crash diagnostics remain governed by device and provider settings; see [Android’s WebView privacy documentation](https://developer.android.com/develop/ui/views/layout/webapps/webview-privacy).

## Retention and removal

Recent references remain until removed, cleared, or displaced by the history limit. Removing a recent entry allows ten seconds of Undo. Closing open documents and clearing bookmarks are separate actions. Access grants are released when no retained history, session, bookmark, collection or pending Undo entry needs them. These actions never delete the original documents.

Settings and remaining app-private data persist until you clear Textr’s storage in Android settings or uninstall it. This removes Textr’s local records and temporary share copies, but not original files, clipboard contents, or copies kept by recipients/providers. There is no server-side account to delete.

## Contact and changes

For privacy questions about Textr, contact the maintainer through the [project issue tracker](https://github.com/utrost/Textr/issues). Issues are public: describe the question without attaching private documents, personal data or credentials. See the [security reporting instructions](../SECURITY.md) for vulnerability reports.

Changes to this policy will be published here with an updated effective date. The accountable developer is **utrost**; the public Textr issue tracker above is the privacy and support contact, as confirmed by the maintainer. No Play Store release is currently available.

## Document comparison

Comparison keeps at most two bounded decoded snapshots in memory. Saved activity state contains only URI/name/encoding references, content fingerprints and navigation positions. URI sources are reread after process loss; shared text is not persisted and must be selected again. Comparison never requests source writes or adds file contents to reading history. Draft comparison captures the initial editing snapshot and the current draft in memory; these snapshots are not put in intents or activity saved state. After process loss this comparison asks you to reopen it from recovery rather than rereading the provider as an alleged original. Filter options are metadata only.

## Private edit recovery

Choosing **Edit a copy…** explains and creates one app-private recovery file containing the current text and initial original decoded text snapshot, original encoding/BOM, original reference/name, encoding/BOM/newline choices, Markdown/text classification, baseline fingerprint, revision, caret/selection and checkpoint time. Choosing **New file** uses the same single recovery slot for the new draft, which has no original document snapshot or reference. The recovery file lives in Android’s no-backup private directory and is excluded from app backup/device transfer. It is separate from metadata-only history and temporary share copies. Clearing history or losing the original provider grant does not remove recovery.

Recovery has no automatic expiry or eviction. Closing an unchanged editor keeps its checkpoint available. An unreadable checkpoint is retained until a separately confirmed discard. Resume it from the home screen; save or explicitly discard it before starting another copy. Textr deletes recovery only after an explicit discard or successful output of the matching revision. Failed, cancelled, interrupted and stale saves keep it. Atomic checkpoints preserve the previous completed copy when a write fails; very recent keystrokes may be lost on process termination. Clearing app storage or uninstalling removes recovery. A saved output file belongs to your chosen provider and is not removed by clearing Textr data. No draft contents enter activity saved state, intents, history, analytics or logs. The editor requests that the keyboard avoid personalized learning; the chosen keyboard is independently governed by Android and its own policy.

**Copy Markdown** applies the same clipboard budget and sensitive-preview handling to the completed HTML conversion. It does not replace Copy all’s original-source behavior.
