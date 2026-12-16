# Architecture

## Design reference
Apple Vision Pro as a *concept* reference: calm dark glass, floating windows, a bottom dock, large touch targets,
depth via shadow/scale. Own colours (cyan accent `#5EE0FF`), own icons.

## Layers (single Gradle module `:app` for now; split when AR/hands land)

```
+------------------------------ ui (Compose) -----------------------------+
|  MainActivity -> SpatialHomeScreen -> Dock, PanelWindow (glass chrome)   |
+-----------------------------------+--------------------------------------+
                                    | state / events
+---------------- spatial ----------v----------+   +------- panels --------+
| SpatialViewModel                              |   | ClockPanel            |
| WindowManagerState (pure, immutable, tested)  |-->| BrowserPanel (WebView)|
| PanelType, PanelGeometry                      |   | PhotosPanel (Picker)  |
+-----------------------------------------------+   | UrlNormalizer (pure)  |
                                                    | ClockFormatter (pure) |
                                                    +-----------------------+
Planned, not yet present:
  ar/        ARCore session, plane detection, tracking state, anchors (Phase 3-4)
  hands/     MediaPipe Hand Landmarker, gesture recogniser, smoothing (Phase 5)
  persist/   room layout save/restore (Phase 4)
  cast/      screen sharing (Phase 6)
  settings/  settings + diagnostics (Phase 2)
```

## Key decisions
- **Pure logic is separate from Android.** `WindowManagerState`, `UrlNormalizer`, `ClockFormatter` have no Android imports,
  so they run as fast JVM unit tests in CI.
- **Touch is the primary, always-available input.** Hand tracking (Phase 5) will be an additional input that feeds the same
  window-manager operations, so it can fail without breaking the app.
- **One panel instance per type**, minimized panels keep their data (view model), closed panels reopen fresh.
- **Gestures in local space.** Pan inside a scaled/rotated panel is converted to screen space (`PanelGeometry`, tested).
- **Security:** Browser allows only http/https, no file/content access, no mixed content; cleartext http refused by platform default.
- **Privacy:** Photos use the system Photo Picker (no storage permission). No network except the Browser panel. No analytics.

## Version choices (Phase 1; compile-verified only after first CI run)
| Item | Version | Why |
|---|---|---|
| Android Gradle Plugin | 8.7.3 | supports compileSdk 35 |
| Gradle | 8.10.2 | AGP 8.7 needs >= 8.9 |
| Kotlin | 2.0.21 | Compose compiler plugin ships with Kotlin 2.0 |
| Compose BOM | 2024.12.01 | stable, Material3 1.3.x |
| JDK | 17 | required by AGP 8.x |
| compileSdk / targetSdk / minSdk | 35 / 34 / 26 | target device is Android 14 (API 34) |

Note: the earlier workflow used JDK 21 and SDK 36. Changed to JDK 17 / SDK 35 to match AGP 8.7. Revisit when SceneView is added (Phase 3).

## Roadmap (each phase ends in a green CI build + commit)
1. Foundation: project, window manager, dock, Clock/Browser/Photos, CI **(this phase)**
2. Polish and completeness: onboarding, settings + diagnostics, YouTube panel (official embed only), more tests
3. AR session: camera permission flow, ARCore availability, tracking states, camera passthrough, plane detection (SceneView)
4. Spatial placement: place panels on detected walls, room layout save/restore (local anchors, limits documented), re-scan/clear
5. Hand tracking: MediaPipe Hand Landmarker, pinch/drag/palm gestures, smoothing, debounce, FPS throttle, touch fallback
6. Casting: supported routes only (system Cast settings; MediaProjection-based sharing if feasible), honest limits
