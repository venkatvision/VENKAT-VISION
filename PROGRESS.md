# Progress and resume notes (read this first in a new chat)

## Project
VENKAT VISION: new native Kotlin/Compose app continuing the SK Vision web prototype. Target Xiaomi 11T Pro, Android 14, ARM64.
Constraints: free tools only, no paid APIs, small phases, everything committed to git, APK via GitHub Actions.
The original native source ZIP does not exist; this codebase is the replacement the user approved.

## Done
- Phase 1 code written and committed (see `git log`). Never compiled or run. Check `docs/TEST_REPORT.md`.

## Next
1. Run the Actions workflow, download `venkat-vision-build-reports`, fix compile/test errors (expect some).
2. Commit generated Gradle wrapper files.
3. Phase 2 (see ARCHITECTURE.md roadmap).

## Resume prompt (paste into a new chat with the repo ZIP or link)
"Continue VENKAT VISION from docs/PROGRESS.md. Latest CI build log is attached. Fix any build errors first, then continue with the next phase. Free tools only. Do not claim anything works without evidence."
