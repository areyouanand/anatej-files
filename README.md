# Anatej Files

An open-source Android file manager built with Kotlin and Jetpack Compose. It brings the
six-theme Anatej design language from **Anatej Wallet** to a full file browser: tabs, dual pane,
root browsing, archives, remote storage, a recycle bin, storage analysis, app backups, built-in
viewers, checksums and password-based file encryption.

- **Package:** `com.anatej.filemanager`
- **Version:** 1.0.0
- **Platform:** Android 9+ (minSdk 28), compile/target SDK 36
- **UI:** Kotlin 2.2.0, Jetpack Compose Material 3, six themes + nine accent gradients
- **License:** GPL-3.0

> Solid File Explorer is a proprietary app. This project is an independent open-source
> implementation of the same category of features and is not affiliated with or endorsed by it.

## Features

### Browsing

- Internal storage, SD cards, USB volumes and app-private storage
- **Tabs** with add/close, per-tab history and a breadcrumb bar
- **Dual pane** with independent navigation in each pane
- List and grid modes, plus a distinct per-theme row design
- Sort by name/size/date/type, ascending or descending, folders first
- Show/hide dotfiles
- Long-press or checkbox multi-select; select all
- Favourites/bookmarks, recent locations and quick-access categories
- Search by filename, with an optional text-content pass for readable files
- Cut/copy/paste between local storage, SD/SAF folders, root paths and remote servers
- Rename, batch rename (`{name}`, `{ext}`, `{n}`), create folder/file, delete
- **Recycle bin** with 30-day retention, restore and permanent delete
- Properties (recursive size, file/folder count, permissions, modified date)
- Share, open with, copy path, install APK
- **SHA-256 checksums**
- **AES-256-GCM file encryption** with PBKDF2-HMAC-SHA256 (`.anatej` files)

### Storage families

| Family | Access |
|---|---|
| Local | Internal, SD card and USB through All files access |
| SAF | Any Android document provider — Google Drive, OneDrive, Dropbox, network apps |
| Root | `su`-backed browsing of protected paths on rooted devices |
| FTP / FTPS | Plain and explicit-TLS FTP |
| SFTP | Password authentication |
| SMB | SMB2/3 through jcifs-ng |
| WebDAV | Nextcloud, ownCloud, generic WebDAV servers |

### Archives

- ZIP (read/write), 7z (read, password support), TAR, TAR.GZ/TGZ, TAR.BZ2, TAR.XZ
- RAR (read, password support)
- Zip-slip-safe extraction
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
- Home dashboard with storage usage, categories, volumes, bookmarks and tools

### Themes

Six curated themes shared with Anatej Wallet. Each changes the palette, typeface, corner
language, border weight, ambient background and browser row layout.

| Theme | Look | Rows |
|---|---|---|
| **Obsidian Gold** | Charcoal, gold and quiet serif | Vault Cards |
| **Matrix** | Terminal green, monospace, scanlines | Terminal Log |
| **Cyberpunk** | Neon magenta/cyan, heavy display, chamfered corners | 2-col Cyber Deck |
| **Nord Aurora** | Arctic frost, light geometric sans, hairlines | Frosted Bento |
| **Sakura Drift** | Warm rose, cream and serif display | Editorial Stack |
| **Amber CRT** | Warm phosphor `#FFB000`, monospace | CRT Ledger |

**Accent gradients** are independent of the theme: Gold, Emerald, Cyan, Magenta, Violet, Sunset,
Ice, Rose and Toxic. **Background motion** can be Animated (~30 fps), Static (one frame) or Off.
The selected theme, accent and motion persist across restarts and apply to every screen,
dialog, pill, card and viewer chrome.

### Not implemented yet

The following Solid File Explorer features are deliberately listed rather than claimed:

- FTP **server** and HTTP sharing from the phone
- Chromecast/DLNA media casting
- SSH **key** authentication (password auth works) and pinned SFTP host keys
- Password-protected **ZIP** creation/extraction (7z and RAR passwords work)
- SMB share discovery (enter a share path such as `/share/folder`)
- Cloud sync accounts beyond Android's SAF providers
- Home-screen widgets

## Build

Requirements:

- JDK 17 (`JAVA_HOME`)
- Android SDK with platform 36 and build-tools 36
- Gradle wrapper included (Gradle 8.14.4, AGP 8.13.2, Kotlin 2.2.0)

```bash
./gradlew assembleDebug          # debug APK
./gradlew assembleRelease        # release APK (signed when keystore.properties exists)
./gradlew testDebugUnitTest      # JVM unit tests
./gradlew lintDebug              # Android lint
```

`local.properties` points at the SDK on this machine and is not required in a fresh checkout;
Android Studio recreates it.

Debug output (ABI splits are intentionally disabled because the remote/archive libraries are
pure Java):

```
app/build/outputs/apk/debug/app-debug.apk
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

## Project layout

```
app/src/main/java/com/anatej/filemanager/
  MainActivity.kt              app shell, permissions, drawer, properties dialog
  FileManagerViewModel.kt      navigation, panes, tabs, operations, features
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
    RootShell.kt               su-backed listing and mutations
    StorageVolumes.kt          volume discovery
    StorageAnalyzer.kt         iterative space scan
    SearchEngine.kt            filename/content search
    MediaRepository.kt         MediaStore categories and recents
    AppRepository.kt           installed apps and APK backups
    ThumbnailLoader.kt         image/video/PDF/APK thumbnails
    Prefs.kt                   settings, bookmarks, cloud folders, remote profiles
  ui/
    theme/                     six-theme catalog, accents, shapes, type, ambient motion
    Common.kt                  cards, fields, dialogs, surface, wordmark
    FileVisuals.kt             type icons, colours and thumbnails
    AppDrawer.kt               navigation drawer
    screens/                   home, browser, settings, apps, analyzer, trash,
                               search, collections, remote, viewers
```

## Security and privacy

- No account, analytics, ads or telemetry.
- `INTERNET` is used only by the remote-storage clients you configure.
- Remote passwords are stored in the app-private `SharedPreferences`. They are not uploaded,
  but they are **not encrypted at rest**. Use dedicated accounts and revoke credentials you
  stop using.
- SFTP currently accepts any host key (`PromiscuousVerifier`). This protects against passive
  sniffing but not an active man-in-the-middle. Host-key pinning is on the roadmap.
- Root mode executes commands through `su`; it is only available when the device grants root.
- File encryption is portable: the `.anatej` file contains a magic header, salt, nonce and
  iteration count, then AES-256-GCM ciphertext. A wrong password fails the authentication tag
  and the partial output is deleted.
- Deleting with the recycle bin on copies the item into app storage first, then removes the
  original. Permanently deleting and emptying the bin are irreversible.
- This app has not been independently security-audited.

## Tests

38 JVM tests cover:

- `ModelsTest` — byte/count formatting, sorting, folders-first, path/breadcrumb helpers,
  file-kind detection and location-key round trips
- `ThemeCatalogTest` — six unique themes, nine accents, fallback, corner styles, chamfered
  Cyberpunk shapes, ambient effects and row layouts
- `RootShellTest` — toybox/SELinux listing parsing, symlinks, hidden files, permission bits and
  garbage-line rejection
- `FileCryptoTest` — known SHA-256 vector, encrypt/decrypt round trip, wrong-password rejection,
  ciphertext tamper rejection and short-password refusal
- `ArchiveManagerTest` — ZIP create/list/extract, zip-slip rejection, gzip stream extraction,
  suffix stripping and format detection
- `RemoteModelsTest` — path normalisation, child/parent helpers, root naming and remote
  location-key round trips

Run with:

```bash
./gradlew testDebugUnitTest
```

## Status

**1.0.0 is build-, unit-test and initial-device verified.** The debug APK is installed on the
CPH2841 (Android 17, package `com.anatej.filemanager.debug`). Runtime checks completed:
launch, All files access, internal-storage listing, friendly volume title/breadcrumb, the
storage card actually opening the volume, and switching the whole UI to **Matrix** with its
1/0 rain and terminal chrome. A final UI pass (duplicate storage removal, collapsed root chrome,
anchored three-dot menus, dedicated About screen) is built and tested but was not re-installed
because the phone was taken. The remaining device checklist (SAF, root, remote servers,
archives, viewers, recycle bin, encryption and dual pane) still needs a pass.

## License

GPL-3.0. See [LICENSE](LICENSE).
