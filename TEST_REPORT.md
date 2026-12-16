# Test report: Phase 1

| Check | Result | Evidence |
|---|---|---|
| Source compiles | **NOT RUN** | sandbox had no Kotlin/Gradle/network; first compile happens in GitHub Actions |
| Unit tests (24 test cases in 3 classes: 12 window manager, 9 URL, 3 clock) | **NOT RUN** | written, not executed |
| Lint | **NOT RUN** | |
| Debug APK built | **NOT RUN** | no APK exists yet |
| Install/launch on Xiaomi 11T Pro | **NOT RUN** | |
| Panels on a real device (WebView under rotation, Photo Picker, gestures) | **NOT RUN** | |
| Pause/resume, permission denial | **NOT RUN** | Phase 1 requests no dangerous permissions |

What *was* done: manual review of the code against the Compose/AndroidX APIs used. Mistakes may remain.
Update this file with real results after each CI run.

## Manual device checklist (for you, after installing the APK)
1. App launches to the dark home screen with a dock (Clock, Browser, Photos).
2. Tap Clock: panel opens, seconds tick. Drag its title bar to move. Pinch/twist with two fingers on the title bar. Drag the corner handle to resize. Double-tap title bar to reset.
3. Minimize (-), tap the dock icon: panel returns. Close (x), tap dock icon: fresh panel.
4. Browser: type `kotlinlang.org`, Go. Type `hello world`: DuckDuckGo search. Type `javascript:alert(1)`: blocked message.
5. Browser: turn on airplane mode, press reload: error card with Retry.
6. Photos: Choose photos, pick 2+, use arrows. Clear all returns to empty state.
7. Rotate the phone and press Home then reopen: app should not crash.
Report anything that fails (with a screenshot) so it can be fixed in the next phase.
