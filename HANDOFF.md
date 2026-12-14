# Handoff — Anatej Files 1.4.0

**Date:** 2026-12-15
**Workspace:** `/mnt/NewVolume/AI stuff/Anatej File Manager`
**Package:** `com.anatej.filemanager` (debug: `com.anatej.filemanager.debug`)
**License:** GPL-3.0
**Status:** v1.4.0 release source. Debug/release builds and lint green, 90 JVM tests green.
Signed release verified on the OnePlus Pad OPD2203 (Android 15), including no-shift measurements
(all items and bars 0 px delta) and the update-flow code path (install itself still to be verified
on device).

---

## 1.4.0 changes

- UI redesign on clay: single-home actions, More sheet, grouped Settings, and Home rearrangement (storage hero, recent files, categories, Home tools row).
- Unslop pass across the UI.
- Vector launcher icon: lavender adaptive foreground/background with the monochrome layer kept for themed icons.
- In-app update check from GitHub releases in About (release builds only): downloads `app-universal-release.apk`, verifies SHA-256 against `SHA256SUMS.txt`, and installs over the existing app.
- No-shift layout: reserved selection bar, fixed FAB slot, and stable tabs/refresh/copy/paste; all items and bars measured at 0 px delta.
- Animations: sliding bottom-bar selection pill, FAB fade/scale, staggered Home appearance, and reduced-motion fallbacks.
- Known limitations: Cleanup **Change source** opens the Files screen until a cleanup folder picker exists; the Home bottom gap is reserved for the FAB slot; SFTP key authentication is not implemented (password auth only; see §6 for the rest).

---

## 0. UI/UX overhaul — 2026-12-10

The working tree now includes a broad usability pass:

- Redesigned Home with global search, continue browsing, pinned places, recents, compact categories, and tools.
- Browser type filters, visible sort/view controls, contextual Paste FAB, file-action bottom sheets, and copy-conflict choices.
- Search across folders/internal/all volumes with type/date/size filters, recent searches, grouped results, and content snippets.
- Operations centre with determinate transfer progress, cancellation, failure details, and retry; delete undo.
- Searchable settings, editable remote connections with retry/error states, responsive dual-pane split, row density, larger touch targets, and reduced-motion support.
- New `SearchFiltersTest` and `SearchEngineTest` suites. `testDebugUnitTest`, `assembleDebug`, and `lintDebug` pass.

The overhaul has been exercised on the OnePlus Pad OPD2203 (Android 15) and is shipping in v1.3.0.

### Claymorphism redesign

- Removed the six legacy themes, accent picker, theme-specific row layouts, and animated ambient canvases.
- Added the clay palette, typography, shapes, motion tokens, shared clay components, and a custom floating bottom bar.
- Reworked Home, Browser, Search, Settings, Operations, Library, Analyzer, Trash, Apps, About, drawer, and viewers around the shared clay system.
- Added a non-blocking task tray with detailed byte progress, speed, ETA, cancellation, and history.
- Added reduced-motion-aware transitions/list entrances, contrast tests, and large-font/touch-target improvements.
- Added a persistent System / Light / Dark / Scheduled theme setting with a matching dark clay palette, dynamic system bars, and a dark launch theme.
- Added six clay accent palettes, Material You dynamic accents on Android 12+, AMOLED dark, high contrast, shadow-depth controls, live theme preview, quick theme toggle, theme-aware file colors, and theme settings export/import.
- Added persistent operation history across restarts.
- Added advanced search: glob patterns, regex, exclusions, and bounded archive-text search.
- Added recursive organization with folder-structure preservation and built-in presets.
- Added Cleanup tools for duplicates, empty folders, large files, and old files.
- Dual-pane improvements: right-pane folder navigation no longer redirects to the left pane, per-pane storage/volume picker, per-pane add/paste controls, active-pane back history, responsive per-pane grid columns, clearer divider, and pane-aware create/bookmark/analyze actions.
- Added extended-hold drag and drop onto folders with a gold item ripple, a ghost preview following the finger, Move/Copy choice on drop, a cancel FAB, and transfer progress.
- Improved multi-select drag across items with path sampling, removed the layout-shifting drag hint row in favor of toasts and overlays, and moved Filter/Sort/Grid controls into the three-dot menu.
- Added a preview-first file organizer with type, extension, date, and size strategies; move/copy; hidden-file and conflict controls; source-folder picker; browser overflow entry; and progress/history integration.
- Tablet audit on OPD2203 fixed dark sheet scrims, duplicate selection bars, selection-mode FAB overlap, palette-aware dark shadows and glyph borders, responsive tablet grid columns, drawer navigation inset, and sheet expansion.
- Added archive extraction preflight: extracted-size estimate, free-space and safety-margin checks, high-compression warning, optional delete-after-extract, and guarded space-saving batch extraction for local ZIPs (extract batch, rewrite remaining archive with atomic replace).
- Compacted the floating bottom bar and separated the Add/Paste FAB beside it as a matching clay surface; removed duplicate paste buttons and removed the duplicate top-bar back arrow and window-header add button, and enlarged the clipboard clear button.
- Browser now uses two full-width swipeable windows instead of side-by-side dual pane; edge-swipe drawer is disabled in Files, both window paths and the active window are restored on launch, and copy/cut/paste works between windows.
- Added `ArchiveSpacePlannerTest`; unit suite is now 90 tests.
- Replaced the launcher icon with a gold/blue overlapping-window icon (Chroma1-HD Q8 via ComfyUI, seed 51), packaged as adaptive icon foreground PNGs across densities plus a vector background. The monochrome layer was omitted so launchers keep the color artwork when themed icons are enabled.

### Post-release safety and navigation pass

- Copy/move conflicts now support Keep both, Replace, Skip, and Merge folders. Merge reuses directories and keeps conflicting files as separate copies.
- Rename checks for existing names and offers Keep both, Replace, or Skip. Batch rename generates collision-safe names.
- Copy/move progress now includes current-file bytes, overall bytes when known, transfer speed, ETA, and item count. Operations history records transferred byte totals.
- Back navigation now returns to the previous screen instead of always jumping to the browser/app folder.
- Remote storage was removed from the Home tools and navigation drawer.

## 1. What this is

A Kotlin + Jetpack Compose file manager (minSdk 28, compile/target 36) with a unified light
claymorphism design system. It covers local storage, SAF cloud folders, root browsing, archives,
a recycle bin, storage analysis, app backups, viewers, checksums, and password-based file encryption.

## 2. Device pass already completed (CPH2841, Android 17)

Installed with:

```bash
adb install -r -g app/build/outputs/apk/debug/app-debug.apk
```

Confirmed by hand / screenshots / logcat:

- Cold launch succeeds; process stays alive; no `FATAL EXCEPTION`.
- **All files access** granted through the ColorOS settings UI (shell `appops` is blocked on this
  device). After the grant, the home banner disappeared.
- Internal storage browses at `/storage/emulated/0`; folders (Android, ColorOS, DCIM, Documents,
  Download, Movies, Music, My Music, Pictures) render with names, dates and folder glyphs.
- Home storage card opens the volume browser (it previously opened Settings).
- Volume-aware title/tab/breadcrumb: “Internal storage”, not “0” / `storage/emulated/0`.
- Theme engine switched live to **Matrix** (1/0 rain, terminal monospace and chrome) and back.
- No crash in `adb logcat` during browse/theme changes.

### Final UI pass built but NOT installed

The phone was taken before these could be re-installed and visually checked:

1. **Home duplicate removed** — the large storage card plus the “STORAGE → Internal storage” row
   were both showing the same volume. The list now appears only as “Other storage” for extra
   volumes (SD/USB); a single-volume phone shows only the card.
2. **Browser chrome collapsed at a volume root** — previously three “Internal storage” labels
   (title, tab, breadcrumb). The single-tab strip is hidden when there is only one tab, and the
   breadcrumb is hidden at the root. New tab / Refresh move to the overflow menu.
3. **Overflow menu anchoring** — the three-dot menu and sort menu now render inside a `Box` that
   also contains the three-dot button, so the dropdown opens next to the button instead of far
   away. The selection-mode three-dot menu is anchored the same way.
4. **About screen** — Settings → About now opens a dedicated screen with app/version/package,
   feature list, privacy notes, GPL-3.0 licence summary and build credits.

To install the latest build:

```bash
adb install -r -g "app/build/outputs/apk/debug/app-debug.apk"
```

## 3. Build and test status

```bash
./gradlew testDebugUnitTest        # 90 tests, 0 failures
./gradlew assembleDebug            # BUILD SUCCESSFUL
./gradlew assembleRelease          # BUILD SUCCESSFUL, R8 + resource shrinking
./gradlew lintDebug                # BUILD SUCCESSFUL (warnings only)
```

Artifacts:

```
app/build/outputs/apk/debug/app-universal-debug.apk
app/build/outputs/apk/release/app-universal-release.apk
app/build/outputs/apk/release/app-arm64-v8a-release.apk
app/build/outputs/apk/release/app-armeabi-v7a-release.apk
app/build/outputs/apk/release/app-x86_64-release.apk
```

The debug APK is large because debug does not shrink and bundles BouncyCastle, sshj, jcifs-ng,
OkHttp, Commons Compress and junrar. Release builds use R8 and resource shrinking; ABI splits
plus a universal APK are produced. Release signing uses the production Anatej key through
`keystore.properties` (never commit the keystore or passwords).

## 4. Feature map

| Area | Implementation |
|---|---|
| Local/SD/USB browsing | `core/FileRepository.kt`, `StorageVolumes.kt` |
| Tabs, swipe windows, selection, operations | `FileManagerViewModel.kt`, `ui/screens/BrowserScreen.kt` |
| Root browsing | `core/RootShell.kt` (`su` + toybox listing parser) |
| SAF cloud folders | `DocumentFile` branch in `FileRepository.kt` |
| FTP/FTPS, SFTP, SMB, WebDAV | `core/RemoteClients.kt` |
| Copy/move between all backends | `core/FileOps.kt` |
| Recycle bin (30 days) | `core/TrashStore.kt` |
| Archives | `core/ArchiveManager.kt` |
| Checksums + encryption | `core/FileCrypto.kt` |
| Search / analyzer / media / apps | `SearchEngine.kt`, `StorageAnalyzer.kt`, `MediaRepository.kt`, `AppRepository.kt` |
| Viewers | `ui/screens/ViewerScreens.kt` |
| Claymorphism, motion, shared components | `ui/theme/*`, `ui/ClayComponents.kt`, `ui/ClayNavigation.kt` |
| Home, settings, about, remote, trash, apps, analyzer, search | `ui/screens/*` |

## 5. Remaining device checklist

1. Latest UI pass: duplicate storage, root chrome, anchored three-dot menus, About screen.
2. SD card and USB volume listing/writes.
3. SAF: Drive/OneDrive tree, copy in/out, rename, delete.
4. Root: grant `su`, list `/data`, edit/save a text file, delete.
5. Remote: one server of each type; list, download, upload, mkdir, rename, delete; failure/
   reconnect behaviour.
6. Archives: ZIP create/extract, TAR.GZ, 7z, password RAR, zip-slip safety.
7. Viewers: image zoom/paging, PDF multi-page, video/audio, text editor save on local/SAF/root/
   remote.
8. Recycle bin: local + remote delete, restore, empty.
9. Encryption: large file round trip, wrong password, cleanup.
10. Clay screens, bottom navigation, More sheet, task tray, large font, and reduced motion on hardware.
11. Two swipeable windows, window path restore on launch, tab add/close, back stack.

## 6. Known limitations / security notes

- Remote passwords are encrypted with a non-exportable Android Keystore key before being stored.
- SFTP pins host keys on first use and rejects changed keys until the pins are reset.
- SSH key authentication is not implemented (password only).
- ZIP passwords are not supported (7z and RAR passwords are).
- SMB share discovery is not implemented; enter a share path.
- FTP server mode, casting, widgets and cloud sync accounts are not implemented.
- Remote thumbnails are skipped; full images download on demand.
- Cleanup **Change source** opens the Files screen until a dedicated cleanup folder picker exists.
- The Home bottom gap is reserved for the floating FAB slot.
- Test suite is JVM-only. Compose UI, SAF, root, remote clients and media need a device/emulator.
- No professional security audit.

## 7. Git state

```
e9aa49a Device pass fixes: storage card navigation, volume labels and browser top bar
64adf07 Anatej Files 1.0.0: open-source Compose file manager with Anatej themes
```

The final UI pass (duplicate storage removal, root chrome collapse, anchored menus, About screen)
is in the working tree as the next commit.

## 8. Suggested next steps

1. Reinstall the latest debug APK and visually check the four final UI changes (§2).
2. Finish the device checklist in §5.
3. Validate the new UI/UX flows on hardware, including remote retry/edit and operations cancellation.
4. Add tests for `FileOps.uniqueName`, remote path helpers and `FileCrypto` streaming edge cases.
5. Optional: FTP server, casting, widgets, SMB discovery and ZIP password support.
