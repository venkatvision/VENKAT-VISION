# VENKAT VISION

Native Android spatial-computing app (Kotlin + Jetpack Compose), inspired by the interaction
concepts of Apple Vision Pro (design reference only; no Apple assets or code are used).
It continues the browser prototype **SK Vision** (`index.html` / `cast.html`), which stays the
behavioural reference. **This is a new native codebase**: the original native source was not available.

**Status: Phase 1 of 6 (foundation). Not yet built or run on a device. See `docs/TEST_REPORT.md`.**

Target: Xiaomi 11T Pro, Android 14, ARM64. minSdk 26.

## What works in the code (Phase 1, unverified until the first CI build)
- Spatial home screen with dock and floating glass panels (2D, no camera yet)
- Panels: open, move, resize, rotate, minimize, close, re-open, bring-to-front (touch)
- Clock, Browser (WebView, http/https only), Photos (system Photo Picker)

Not yet: camera passthrough, ARCore, room tracking, hand tracking, casting, YouTube, settings.
Full list: `docs/FEATURES.md`.

## Free-only policy
Everything is free and open source (Kotlin, AndroidX, Compose: Apache-2.0). No paid APIs, no API keys,
no accounts inside the app. Browser search uses a plain DuckDuckGo URL (no API). Planned: ARCore (free),
SceneView (Apache-2.0), MediaPipe (Apache-2.0). Cloud Anchors/Geospatial are NOT planned (need a Google Cloud key).
GitHub Actions is free for public repositories; private repositories on the Free plan have a monthly minutes allowance.

## Get the APK (no computer setup needed)
1. Create a GitHub repository and push this project (see below).
2. Open the repo, then **Actions**, then **Build VENKAT VISION debug APK**, then **Run workflow**.
3. When it finishes, open the run and download the artifact **venkat-vision-debug-apk** (a ZIP containing `app-debug.apk`).
   Download **venkat-vision-build-reports** too: it has the build log and test results.
4. Unzip on your phone, tap `app-debug.apk`, allow "install unknown apps" for your file manager/browser.
   The debug app installs as `com.venkatvision.debug`.

If the build fails, download `venkat-vision-build-reports`, and give the `build.log` text to Claude to fix.

## Push to GitHub
```bash
cd venkat-vision
git remote add origin https://github.com/<YOUR-USER>/<YOUR-REPO>.git
git push -u origin main
```
(Recommended: a separate repo or a branch such as `android-native`, so the web prototype's `index.html` is untouched.)

## Build locally (optional)
Needs JDK 17 and Android Studio (or Android SDK with platform 35 and build-tools 34.0.0).
Open the folder in Android Studio and press Run, or: `gradle wrapper --gradle-version 8.10.2 && ./gradlew assembleDebug`.
The Actions run also uploads generated wrapper files (`gradle-wrapper-files`); commit them to the repo once.

## Docs
`docs/ARCHITECTURE.md` architecture and module map · `docs/FEATURES.md` implemented vs pending ·
`docs/TEST_REPORT.md` what was and was not tested · `docs/PROGRESS.md` resume notes ·
`docs/PRIVACY.md` permissions and privacy
