# TriviaQuiz

Offline-first, ad-free Turkish-language trivia game for Android (`com.gokcank.triviaquiz`) with Play Games achievements/leaderboards.

## Build & test
- JDK 17; compile/target SDK 36, minSdk 24. Pure CLI workflow: never refer to Android Studio menus.
- Debug APK: `./gradlew assembleDebug`
- Lint: `./gradlew lintDebug`
- Tests: `./gradlew test` (unit tests in `app/src/test/`)
- Release AAB / APK: `./gradlew bundleRelease` / `./gradlew assembleRelease` (R8 + resource shrinking, full native debug symbols)
- CI: `.github/workflows/android-ci.yml` runs lintDebug, test, assembleDebug on push/PR to `master`/`main`.
  Runs queue (`cancel-in-progress: false`).
- Default branch is `master`. Permanent agent push permission granted by user (2026-12-08) for verified commits.
- Without `local.properties` the build falls back to debug signing and Play Games switches itself off.

## Layout
- `app/src/main/java/com/gokcank/triviaquiz/`
  - `Navigation.kt`, `NavigationKeys.kt` — Navigation 3 host and NavKey classes.
  - `data/` — repositories (questions, daily challenge, favorites, stats, settings, XP); `data/model/`.
  - `games/PlayGamesManager.kt` — Play Games Services v2.
  - `ui/`, `theme/`, `util/` (FeedbackManager: SoundPool + haptics).
- `app/src/main/assets/trivia_tr.json` — the bundled question bank (433 questions, 13 categories).

## Project rules
- The app is 100% Turkish (UI, questions, feedback); keep the architecture ready for more languages.
- Keep `android:configChanges` on the main Activity: rotation is handled in place. Removing it brings back a
  rotation crash (the portrait lock was removed for large-screen support).
- Keep `statusBarsPadding()` on top bars (quiz X button, timer, lifelines) and `navigationBarsPadding()` on scrollable
  bottom spacing: edge-to-edge is forced on Android 15.
- Edge-to-edge uses `WindowInsetsController`; do not reintroduce manual system-bar coloring.
- R8 keep rules in `app/proguard-rules.pro` must cover every NavKey class, `@Serializable` models, and `data.**`.
  Add a keep rule for each new NavKey.
- The Play Games App ID goes through a string resource (`resValue`), never directly into manifest meta-data
  (aapt parses it as an int and the SDK crashes).
- `androidx.fragment` is pinned explicitly (1.9.0) to override an outdated transitive version.
- The Play Console "missing native debug symbols" warning is harmless (no native code of our own); not a blocker.

## Status (as of 2026-12-08)
- Project status: **active** (live on Google Play; source of truth: the brain page).
- v1.2.2 (`versionCode = 6`, 2026-12-08): Ad-free release, bilingual privacy policy, unit tests.

## Open items
- Verify Play Games Services v2 GCP project in Google Cloud Console after the 2026-12-05 billing incident.
- Shelved ideas, only on request: coin economy, more questions, English question bank.

## More context
Background, decisions and history are in the second brain: `/home/gokcank/ikinci-beyin/projects/trivia-quiz-app.md` (read on demand).
