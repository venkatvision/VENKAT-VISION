# Feature matrix (Phase 1)

Legend: **Coded** = source written, awaiting first CI compile/test · **Planned** · **Blocked**
Nothing is marked "Verified" yet: no build has been run.

| Feature | Status | Notes |
|---|---|---|
| Gradle project, version catalog | Coded | |
| GitHub Actions: tests, lint, debug APK, logs, build info | Coded | never run yet |
| Spatial home + dock | Coded | 2D, no camera |
| Panel open / move / resize / rotate / minimize / close / re-open | Coded | pure logic has unit tests (written, not yet run) |
| Clock panel | Coded | live, 12h, date, zone, week/day |
| Browser panel | Coded | WebView; http/https only; loading + error states |
| Photos panel | Coded | Photo Picker; empty/loading/error states |
| YouTube panel | Planned (P2) | official embed only |
| Onboarding, settings, diagnostics | Planned (P2) | |
| Camera passthrough, ARCore availability/permission states | Planned (P3) | |
| Plane detection, wall placement | Planned (P3-4) | |
| Room save/restore | Planned (P4) | ARCore local anchors do not persist across sessions; limits will be documented |
| Automatic room relocalization | Blocked/not promised | needs Cloud Anchors or Geospatial (Google Cloud key); not free-tier-friendly |
| MediaPipe hand tracking + gestures | Planned (P5) | model file is Apache-2.0, bundled in assets |
| Casting / screen sharing | Planned (P6) | web prototype's "PS5 cast" is real WebRTC but needs a Mac; not an Android feature |
| Physical-device test on Xiaomi 11T Pro | NOT RUN | needs the user's phone |
