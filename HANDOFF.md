# Handoff — Anatej Files 1.0.0

**Date:** 2026-11-05
**Workspace:** `F:\AI stuff\Anatej File Manager`
**Package:** `com.anatej.filemanager` (debug variant `com.anatej.filemanager.debug`)
**Status:** debug build green, 38 JVM tests green, installed and launched on the CPH2841
(Android 17). Verified at runtime: All files access grant, internal-storage browsing, volume
title/breadcrumb, storage-card navigation, and the Matrix theme (rain, terminal chrome). The
rest of the device checklist below is still pending.

---

## 1. What was built

An Android 9+ (minSdk 28, target/compile 36) Kotlin + Jetpack Compose file manager with the six
Anatej Wallet themes and nine accent gradients. Key pieces:

| Area | Files |
|---|---|
| App shell, permissions, drawer, properties | `MainActivity.kt` |
| Navigation, tabs, panes, operations, features | `FileManagerViewModel.kt` |
| Location/entry model, sorting, paths | `core/Models.kt` |
| Local/root/SAF/remote dispatch | `core/FileRepository.kt` |
| Streaming copy/move | `core/FileOps.kt` |
| Recycle bin | `core/TrashStore.kt` |
| ZIP/7z/TAR/gz/bz2/xz/RAR | `core/ArchiveManager.kt` |
| FTP/FTPS, SFTP, SMB, WebDAV | `core/RemoteClients.kt` |
| AES-256-GCM encryption, SHA-256 | `core/FileCrypto.kt` |
| Root shell and listing parser | `core/RootShell.kt` |
| Analyzer, search, media, apps | `core/StorageAnalyzer.kt`, `SearchEngine.kt`, `MediaRepository.kt`, `AppRepository.kt` |
| Six themes, accents, shapes, type, motion | `ui/theme/*` |
| Compose design system | `ui/Common.kt`, `FileVisuals.kt`, `AppDrawer.kt` |
| Screens | `ui/screens/*` |

## 2. Verification performed

```bash
./gradlew :app:testDebugUnitTest   # 38 tests, 0 failures
./gradlew :app:assembleDebug       # BUILD SUCCESSFUL
```

- Unit tests: `ModelsTest`, `ThemeCatalogTest`, `RootShellTest`, `FileCryptoTest`,
  `ArchiveManagerTest`.
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk` (ABI splits disabled; the remote and
  archive libraries are pure Java, so a universal APK is intended).
- Release build: R8 + resource shrinking enabled; see `README.md` for signing. An unsigned
  `assembleRelease` has not been run in this session.

## 3. Device pass still required

The debug APK is installed on the CPH2841. Verified so far:

- Launch and cold start
- **All files access** grant through the system settings screen
- Internal-storage listing at `/storage/emulated/0`
- Volume-aware title, tab label and breadcrumb (`Internal storage`, not `0`)
- Home storage card opens the volume browser
- Matrix theme switch (rain, terminal typography and chrome)

Still to verify:

1. **SD card** listing and writes; USB volume if available.
2. **SAF**: open a Google Drive/OneDrive tree, browse, copy a local file in, copy a cloud file
   out, rename and delete.
3. **Root**: on a rooted device, grant `su`, list `/data`, open a text file, save it, delete.
4. **Remote**: one FTP, one SFTP, one SMB share and one WebDAV server. Verify list, download,
   upload, mkdir, rename and delete; check connection reuse and failure messages.
5. **Archives**: ZIP create/extract, TAR.GZ, 7z, password RAR; zip-slip safety is unit-tested.
6. **Viewers**: image pinch/double-tap zoom and paging, PDF multi-page rendering, video/audio
   playback, text editor save (local, SAF, root, remote).
7. **Recycle bin**: delete local and remote items, restore to the original folder, empty bin.
8. **Encryption**: encrypt/decrypt a large file, wrong password, then delete both copies.
9. **Theme pass**: switch all six themes and every accent; confirm the per-theme row layouts,
   ambient motion (Animated/Static/Off), dialogs and settings pickers.
10. **Dual pane** in portrait and landscape; tab close/add; back stack.

## 4. Known limitations / deliberate trade-offs

- Remote passwords are stored in app-private `SharedPreferences` **unencrypted**. Documented in
  the README. A Keystore-wrapped credential store is the next security task.
- SFTP uses `PromiscuousVerifier` (accepts any host key). Host-key pinning is not implemented.
- ZIP passwords are not supported (7z and RAR are).
- FTP server, casting, SMB share discovery, SSH keys and widgets are not implemented; listed in
  the README rather than silently missing.
- Remote thumbnails are skipped for performance; full image viewing downloads on demand.
- The test suite is JVM-only. Compose UI, SAF, root, remote clients and MkDocs need a device or
  emulator.
- The debug APK is large (~72 MB) because no shrinking runs on debug and BouncyCastle/sshj/
  jcifs-ng/OkHttp are bundled. Release R8 should reduce it substantially.

## 5. Suggested next steps

1. Device pass over the list in §3; fix any layout/insets issues found.
2. Keystore-backed encryption for remote passwords and SFTP known-host pinning.
3. FTP server and a share-sheet "Send to Anatej" target.
4. Unit tests for `RemoteModels` path helpers and `FileOps` unique-name logic (Android-free).
5. Instrumented Compose tests for the browser selection bar and theme picker.
6. Optional: media casting via Media3/Cast, and home-screen widgets for bookmarks/recents.
