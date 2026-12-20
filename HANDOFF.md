# Anatej Files maintainer handoff

Updated 20 December 2026 · [README](README.md) · [Earlier device and design notes](https://github.com/areyouanand/anatej-files/blob/v1.4.0/HANDOFF.md)

## Release status

[Anatej Files v1.4.0](https://github.com/areyouanand/anatej-files/releases/tag/v1.4.0)
is the published Android release. The release tag points to `9672d2a`, version code 6.
The [changes through a511559](https://github.com/areyouanand/anatej-files/compare/v1.4.0...a511559)
only updated the two GitHub workflows. No app rebuild is needed for those workflow changes.

| Verification | Result |
|---|---|
| Local debug and optimized release | Both built successfully. Both Android lint reports had zero errors and zero warnings. |
| JVM tests | 92 passed, none skipped. |
| Android emulator | 10 tests passed, including selection and clipboard layout, folder preferences, undo, deletion, adaptive icons and FTPS initialization. |
| Local FTP server | Login, logout and disconnect passed for plain FTP, explicit FTPS and implicit FTPS. |
| Published APKs | Both matched the published SHA-256 checksums and the v1.3.1 signing certificate. |
| OnePlus Pad OPD2203 | Signed ARM64 update installed over v1.3.1. Android reported `com.anatej.filemanager` v1.4.0, build 6. The full hardware checklist remains open. |

## Build and verify

Use JDK 17, Android SDK platform 37.1 and the checked-in Gradle wrapper. The app targets
API 37 and supports API 28 and later. See [build and signing instructions](README.md#build).
On Windows use `.\gradlew.bat` in place of `./gradlew`.

```sh
./gradlew :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease
./gradlew :app:lintDebug :app:lintRelease
./gradlew :app:connectedDebugAndroidTest
```

The last command requires a device or emulator. Review both `lint-results-debug.xml`
and `lint-results-release.xml` under `app/build/reports/`. The current build allows lint
findings without failing the Gradle task. If a cached build reports missing launcher
resources, rerun the affected tasks after `:app:clean` with `--no-build-cache`.

## GitHub Actions and signing

The workflows use `actions/checkout@v7`, `actions/setup-java@v6` and
`actions/upload-artifact@v7`. Publishing uses `softprops/action-gh-release@v3`.
These actions use Node 24. The Android build still runs on Temurin 17.

- [CI verification](https://github.com/areyouanand/anatej-files/actions/runs/50653543546)
  passed with zero annotations. Pull requests read the Gradle cache without writing to it.
- [Release verification on main](https://github.com/areyouanand/anatej-files/actions/runs/50654426617)
  passed with zero annotations. Signing, checksums and artifact upload ran. Publication
  was skipped because the run used a branch. The upgraded publishing action will first
  execute on the next release tag.
- [Original v1.4.0 publication](https://github.com/areyouanand/anatej-files/actions/runs/50653378799)
  predates these upgrades. Its historical deprecation annotations remain in that run.

### Next release

1. Increment both `versionCode` and `versionName` in [app/build.gradle.kts](app/build.gradle.kts).
   Update the README download links and release notes. Run the build and verification steps above.
2. Check that the [CI workflow](.github/workflows/ci.yml) passed on the intended commit.
   To rehearse signing, run `gh workflow run release.yml --ref main` from a trusted checkout.
3. The [release workflow](.github/workflows/release.yml) reads `KEYSTORE_BASE64`,
   `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD` from GitHub secrets.
   Keep signing files and credentials out of version control.
4. Push a new version tag matching `v*` when ready to publish. Confirm that the release contains
   `app-universal-release.apk`, `app-arm64-v8a-release.apk` and `SHA256SUMS.txt`.
   GitHub Actions artifacts expire after seven days. Release assets are separate.
5. Download the assets, run `sha256sum -c SHA256SUMS.txt` in their directory and use
   `apksigner verify --print-certs` on each APK. Compare the signer with the previous release.
   Check the selected device with `adb devices -l` before an in-place update using
   `adb -s SERIAL install -r app-universal-release.apk`.

## Implementation notes

The Atlas interface uses a fixed-height icon dock for navigation and selection actions.
Keep screen-reader descriptions when changing icons. The two file windows share the
same layout and retain separate locations. Permanent deletion applies to the current
confirmation only when the recycle bin is enabled.

The `platformCommonsNet` build task removes the bundled permissive trust managers.
The [platform adapter](app/src/main/java/org/apache/commons/net/util/TrustManagerUtils.kt)
supplies the factory called by `FTPSClient`. The app also enables hostname checks.
When upgrading Commons Net, check the factory signature, excluded class names and
runtime dependencies. Commons IO is explicitly required for disconnect. Rerun
`RemoteModelsTest`, `FtpsClientTest` and the local connection checks.

## Feature map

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
| Atlas, motion, shared components | `ui/Atlas.kt`, `ui/Glass.kt`, `ui/theme/*`, `ui/ClayComponents.kt`, `ui/ClayNavigation.kt` |
| Home, settings, about, remote, trash, apps, analyzer, search | `ui/screens/*` |

## Hardware regression checklist

Use disposable files and test accounts. Record the device, Android version and app build
for each pass. Earlier device runs are linked at the top of this document.

- Verify stable row and dock bounds through long press, copy, paste, cancellation and window changes. Check large fonts, reduced motion, themed icons and third-party launcher masks.
- Check tab and window restoration, folder layout persistence, drag and drop, transfer cancellation and undo. Confirm that skipping the recycle bin resets on the next deletion.
- Test SD and USB writes, SAF provider access, partial photo selection and root operations on appropriate devices.
- Exercise listing, transfer, rename, deletion and reconnect on real remote servers. Include a trusted FTPS server and a certificate mismatch.
- Check archive preflight, extraction, media playback, editor saves, encrypted file round trips and cleanup after failure.

See [feature limitations](README.md#not-implemented-yet) and [security and privacy](README.md#security-and-privacy).
