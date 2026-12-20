# Anatej Files

An open-source Android file manager built with Kotlin and Jetpack Compose. It pairs a
custom Compose interface with tabs, two swipeable windows, root
browsing, archives, a recycle bin, storage analysis, app backups, built-in viewers, checksums,
and password-based file encryption.

- **Package:** `com.anatej.filemanager`
- **Version:** 1.4.0
- **Platform:** Android 9+ (minSdk 28), compile SDK 37.1, target SDK 37
- **UI:** Kotlin 2.5.0, Jetpack Compose, Atlas interface
- **License:** GPL-3.0

> Solid File Explorer is a proprietary app. This project is an independent open-source
> implementation of the same category of features and is not affiliated with or endorsed by it.

## Install or update

Download the [universal APK](https://github.com/areyouanand/anatej-files/releases/download/v1.4.0/app-universal-release.apk)
if you are unsure which build to use. For an ARM64 device, you can use the
[ARM64 APK](https://github.com/areyouanand/anatej-files/releases/download/v1.4.0/app-arm64-v8a-release.apk).
The [v1.4.0 release](https://github.com/areyouanand/anatej-files/releases/tag/v1.4.0)
includes `SHA256SUMS.txt` for both files.

Open the signed APK and choose **Update** to keep your existing release installation
and app data. The debug build uses a separate package, `com.anatej.filemanager.debug`.

## Features

### Browsing

- Internal storage, SD cards, USB volumes and app-private storage
- **Tabs** with add/close, per-tab history and a breadcrumb bar
- **Two full-width swipeable windows** with independent navigation, per-window storage/volume selection, independent history, active-window back behavior, copy/cut/paste and move operations between windows, and remembered locations on launch
- **Drag and drop** onto folders: extended-hold accent ripple, a ghost preview that follows the finger, Move/Copy choice on drop, and a cancel FAB
- Adaptive list and grid modes with comfortable/compact row density
- Sort by name/size/date/type, ascending or descending, folders first
- Show/hide dotfiles
- Long-press or checkbox multi-select; select all
- Favourites/bookmarks, recent locations and quick-access categories
- Search by filename or text content across the current folder, internal storage, or all volumes
- Search supports glob patterns, regex, exclusions, bounded archive-text search, filters, recent searches, and grouped results
- Cut/copy/paste between local storage, SD/SAF folders, root paths and remote servers
- Explicit copy/move conflict choices: keep both, replace, skip, or merge folders
- Rename conflict protection with keep-both, replace, and skip choices
- Rename, batch rename (`{name}`, `{ext}`, `{n}`), create folder/file, delete
- **Recycle bin** with 30-day retention, restore, undo, and a per-deletion option to skip the bin permanently
- Properties (recursive size, file/folder count, permissions, modified date)
- Share, open with, copy path, install APK
- **SHA-256 checksums**
- **AES-256-GCM file encryption** with PBKDF2-HMAC-SHA256 (`.anatej` files)

### Browser shortcuts

| Gesture or control | Result |
|---|---|
| Swipe across the list | Switch between the two windows |
| Swipe right from the left edge | Preview the previous location, or the parent when there is no history |
| Double-tap unused space | Go up one folder |
| Spread or pinch two fingers | Switch to grid or list while keeping the current item in view |
| Tap a path segment or the folder title | Navigate the path or choose recent folders and storage |
| Hold a file, then drag to the inner edge between windows | Choose whether to move or copy into the other window |
| Hold Add or Paste | Open the radial menu for creation, clipboard, undo and search |
| Open an item's menu and tap the eye | Preview its contents or metadata in Quick Look |

The browser remembers layout and sort order by folder. Use **Sort files → Reset folder layout** to return to the default. **Customize folder** changes its color, symbol and searchable tag. Search includes tools, apps, tagged folders, bookmarks and recent places alongside file results.

The clipboard holds up to 12 batches during a session. Choose a batch in **Clipboard**, navigate to the destination and tap Paste. The transfer tray shows speed, pause, resume, cancel and queued work. Pausing takes effect at the next transfer progress checkpoint. A foreground service supports background transfers while the app session remains alive. Force-stopping the app or ending the session clears the queue.

**Undo history** tracks up to 60 changes per session. It supports local moves and renames without replacement or merging, plus files sent to the recycle bin. It checks the file identity, size, modification time and original path before restoring a local item. Permanent deletion cannot be undone.

### Storage families

| Family | Access |
|---|---|
| Local | Internal, SD card and USB through All files access |
| SAF | Any Android document provider — Google Drive, OneDrive, Dropbox, network apps |
| Root | `su`-backed browsing of protected paths on rooted devices |
| FTP / FTPS | Plain FTP, explicit FTPS (default port 21) and implicit FTPS on port 990 |
| SFTP | Password authentication |
| SMB | SMB2/3 through jcifs-ng |
| WebDAV | Nextcloud, ownCloud, generic WebDAV servers |

### Archives

- ZIP (read/write), 7z (read, password support), TAR, TAR.GZ/TGZ, TAR.BZ2, TAR.XZ
- RAR (read, password support)
- Zip-slip-safe extraction
- Extraction preflight with extracted-size estimate, free-space and safety-margin checks, compression-ratio warnings, and optional delete-archive-after-extraction
- Space-saving batch extraction for local unencrypted ZIPs that rewrites the archive as batches unpack, plus clearly explained fallback when space is still insufficient
- Extract into a new folder beside the archive
- Compress selected files/folders to ZIP

### Viewers and tools

- **Text/code editor** with monospace editing, save and unsaved-change guard
- **Image viewer** with pinch zoom, double-tap zoom and swipe between images
- **PDF viewer** rendered with the platform renderer
- **Video player** (VideoView) and **audio player** with seek and play/pause
- **Archive browser** with entry list and password prompt
- **Storage analyzer** by type, largest folders and largest files
- **Application manager**: launch, app info, uninstall, back up the base APK
- **About screen** with version, package, feature list, privacy notes, licence and credits
- **Operations centre** with byte-level progress, transfer speed, ETA, cancellation, failure details, and retry
- **File organizer** with dry-run preview, type/extension/date/size grouping, recursive scans, structure preservation, presets, move/copy, hidden-file and conflict controls
- **Cleanup tools** for duplicate files, empty folders, large files, and old files with recycle-bin actions
- Persistent operation history across restarts
- Home dashboard with global search, pinned places, recents, categories, and a storage hero
- Compact floating bottom navigation with an adjacent separate Add/Paste FAB, single paste action, and a More command sheet for tools and settings

### Atlas interface and motion

A compact folder toolbar keeps the file list in place when selecting files or using the clipboard. Tap the folder name to change storage. Swipe sideways to switch windows. The adaptive launcher icon includes a monochrome layer for themed launchers.

- **System / Light / Dark / Scheduled** mode with a quick toggle
- Six accent families: Lavender, Mint, Sky, Rose, Amber, Ocean
- Material You dynamic accent on Android 12+, with automatic contrast correction
- True AMOLED dark mode, high-contrast mode, and Flat/Soft/Balanced/Deep shadow depth
- Theme-aware file and category colours in both modes
- Export/import of theme settings as portable JSON
- Shared cards, buttons, chips, fields, dialogs, sheets, navigation, and progress bars
- Spring-based press and screen transitions with reduced-motion support
- Accessible contrast, 48dp touch targets, selection semantics, and large-font-safe layouts
- Settings → Layout & motion controls the glass, matte or OLED surface, motion speed and intensity, thumbnail size, type scale, row gap and navigation slots. Choose Custom under File icons to assign images by type. Android 12 and later support backdrop blur.

### Not implemented yet

The following Solid File Explorer features are deliberately listed rather than claimed:

- FTP **server** and HTTP sharing from the phone
- Chromecast/DLNA media casting
- SSH **key** authentication (password auth works; host keys are pinned on first use)
- Password-protected **ZIP** creation/extraction (7z and RAR passwords work)
- SMB share discovery (enter a share path such as `/share/folder`)
- Cloud sync accounts beyond Android's SAF providers
- Home-screen widgets

## Build

Requirements:

- JDK 17 (`JAVA_HOME`)
- Android SDK with platform 37.1
- Gradle wrapper included (Gradle 9.9.4, AGP 9.5.3, Kotlin 2.5.0)

```bash
./gradlew assembleDebug          # debug APK
./gradlew assembleRelease        # release APK (signed when keystore.properties exists)
./gradlew testDebugUnitTest      # JVM unit tests
./gradlew lintDebug lintRelease  # inspect both reports under app/build/reports/
```

`local.properties` points at the SDK on this machine and is not required in a fresh checkout;
Android Studio recreates it.

Builds produce a universal APK and an ARM64-v8a APK. For a local install use the universal debug APK.

```
app/build/outputs/apk/debug/app-universal-debug.apk
```

The debug APK is large because it carries BouncyCastle, sshj, jcifs-ng, OkHttp and the archive
readers without shrinking. Release builds run R8 and resource shrinking.

### Signing

Create `keystore.properties` in the project root:

```properties
storeFile=keystore/anatej-files.jks
storePassword=…
keyAlias=anatej-files
keyPassword=…
```

The release build type picks it up automatically. Without the file, `assembleRelease` produces an
unsigned APK. Back up the keystore: losing it prevents Android from accepting updates over an
installed release.

### GitHub workflows

- [CI](.github/workflows/ci.yml) runs JVM tests and builds the debug app on pull requests
  and pushes to `main`. It uploads the universal debug APK.
- [Release](.github/workflows/release.yml) tests and signs both release APKs and produces
  `SHA256SUMS.txt`. Run it manually on `main` to verify signing without publishing.
  Pushing a `v*` tag triggers publication to GitHub Releases.
- Workflow artifacts expire after seven days. Use the [Releases page](https://github.com/areyouanand/anatej-files/releases)
  for signed downloads. [Dependabot](.github/dependabot.yml) checks Gradle dependencies
  and GitHub Actions weekly.

See the [maintainer handoff](HANDOFF.md) for the release checklist and verification results.

## Project layout

```
app/src/main/java/com/anatej/filemanager/
  MainActivity.kt              app shell, permissions, drawer, properties dialog
  FileManagerViewModel.kt      navigation, panes, tabs, operations, features
  Workspace.kt                 folder styles and saved view preferences
  Transfers.kt                 transfer service, queue and undo records
  AnatejFilesApp.kt
  core/
    Models.kt                  locations, entries, sorting, path helpers
    FileRepository.kt          local / root / SAF / remote dispatch
    FileOps.kt                 streaming copy/move engine with progress
    TrashStore.kt              private recycle bin
    ArchiveManager.kt          ZIP/7z/TAR/gz/bz2/xz/RAR read + ZIP write
    RemoteModels.kt            remote profiles and paths
    RemoteClients.kt           FTP/FTPS, SFTP, SMB, WebDAV + connection manager
    FileCrypto.kt              AES-256-GCM + PBKDF2 + SHA-256
    FileOrganization.kt        preview-first file grouping and execution
    RootShell.kt               su-backed listing and mutations
    StorageVolumes.kt          volume discovery
    StorageAnalyzer.kt         iterative space scan
    SearchEngine.kt            filename/content search
    MediaRepository.kt         MediaStore categories and recents
    AppRepository.kt           installed apps and APK backups
    ThumbnailLoader.kt         image/video/PDF/APK thumbnails
    Prefs.kt                   settings, bookmarks, cloud folders, remote profiles
  ui/
    Atlas.kt, Glass.kt         Atlas styling and surface effects
    theme/                     palette, shapes, typography, motion, compatibility tokens
    Common.kt                  cards, fields, dialogs, surface, wordmark
    FileVisuals.kt             type icons, colours and thumbnails
    AppDrawer.kt               navigation drawer
    screens/                   home, browser, settings, apps, analyzer, trash,
                               search, collections, remote, operations, organizer, viewers
```

## Security and privacy

- No account, analytics, ads or telemetry.
- `INTERNET` is used only by the remote-storage clients you configure.
- Remote passwords are encrypted with AES-256-GCM using a non-exportable Android Keystore key
  before being written to app-private `SharedPreferences`. App backups are disabled.
- Plain FTP sends credentials and file contents without encryption. Prefer FTPS or SFTP.
  FTPS checks the hostname and certificate chain against the Android trust store.
  A server with an untrusted certificate may fail to connect.
- SFTP pins the server's host key on first use (SHA-256 fingerprint). A later connection with a
  different key is rejected; Settings → SFTP host keys resets the pins if you trust a changed key.
- WebDAV requires `https://`.
- Root mode executes commands through `su`; it is only available when the device grants root.
- File encryption is portable: the `.anatej` file contains a magic header, salt, nonce and
  iteration count, then AES-256-GCM ciphertext. A wrong password fails the authentication tag
  and the partial output is deleted.
- Deleting with the recycle bin on copies the item into app storage first, then removes the
  original. Permanently deleting and emptying the bin are irreversible.
- This app has not been independently security-audited.

## Tests

The 92 JVM tests cover the following areas.

- `ModelsTest` — byte/count formatting, sorting, folders-first, path/breadcrumb helpers,
  file-kind detection and location-key round trips
- `ClayDesignSystemTest` — cohesive clay palette and rounded shape scale
- `ThemeContrastTest` — clay text, accent, and destructive-control contrast across every surface
- `RootShellTest` — toybox/SELinux listing parsing, symlinks, hidden files, permission bits and
  garbage-line rejection
- `FileCryptoTest` — known SHA-256 vector, encrypt/decrypt round trip, wrong-password rejection,
  ciphertext tamper rejection and short-password refusal
- `ArchiveManagerTest` — ZIP create/list/extract, zip-slip rejection, gzip stream extraction,
  suffix stripping and format detection
- `ArchiveSpacePlannerTest` — extraction preflight sizing, safety margins, compression-ratio
  warning, space-saving batch selection, selective ZIP extraction and archive rewriting
- `RemoteModelsTest` — path normalisation, child/parent helpers, root naming and remote
  location-key round trips, FTPS hostname checks and rejection of untrusted certificates
- `SecurityHelpersTest` — entry-name validation (no `..`, separators or control characters) and
  stable SSH host-key fingerprints
- `SearchFiltersTest` — type/date/size constraints and filter toggling
- `SearchEngineTest` — nested filename search, content snippets, filters, and result caps
- `OperationProgressTest` — item/byte progress fractions and unknown-size handling
- `FileOpsMergeTest` — safe folder-merge naming for files, folders, and type changes
- `FileOrganizationTest` — organization strategies, recursive scans, structure preservation, presets, and plans
- `CleanupToolsTest` — duplicate hashing, empty folders, large/old files, bounds, and hidden handling
- `ClayThemeFeaturesTest` — accent contrast, schedule windows, AMOLED/high contrast, shadow depth, and backup round trips
- `OperationHistoryTest` — history persistence, interruption recovery, and corrupt data handling

Ten Android tests cover the workspace, selection and navigation layout, launcher artwork,
themed screens and FTPS trust store. Run both suites with the commands below.

```bash
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest   # requires a connected device or emulator
```

## Version 1.4.0

The Atlas interface keeps the navigation bar at a fixed height while you select files
and switch between clipboard actions. Swipe between windows, use the icon-only controls,
or choose permanent deletion in the confirmation dialog. The adaptive launcher icon
includes a monochrome layer for themed launchers.

The build replaces two permissive trust managers in Apache Commons Net with the platform
trust manager. When upgrading Commons Net, review the factory used by FTPSClient and
its runtime dependencies, then run both test suites.

## License

GPL-3.0. See [LICENSE](LICENSE).
