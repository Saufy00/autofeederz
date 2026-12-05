# Project Agent Rules (`AGENTS.md`)

> Single source of truth for repository-level agent rules. Do not maintain a separate hand-edited repo `GEMINI.md` (or foreign AI rule files).

## Platform Profile
- **Profile:** `android-sideload`
- **UI Prototype:** Compose `@Preview` screens + Material 3 tokens, verified across Compact, Medium, and Expanded window size classes on emulator or device.
- **P5Gate:** `test -f app/gradle.lockfile && ./gradlew ktlintCheck detekt lint testDebugUnitTest && gitleaks dir . --redact && osv-scanner . && semgrep --metrics=off --config p/kotlin --config p/secrets`
- **Conditional UI E2E:** `./gradlew connectedDebugAndroidTest` (Compose UI tests on emulator/device when UI changes; skipped = passed when UI did not change).
- **Pre-Merge Staging:** Install and smoke-test `stagingRelease` (R8/ProGuard minified, signed with local release keystore) on emulator/device before merging to `main`.
- **Extra High-Risk Triggers:** `keystore, AndroidManifest, exported, proguard, network_security_config`

## 1. Commands
- **Lint & Test:** `./gradlew ktlintCheck detekt lint testDebugUnitTest`
- **Security Checks:** `gitleaks dir . --redact && osv-scanner . && semgrep --metrics=off --config p/kotlin --config p/secrets`
- **Lockfile Update:** `./gradlew dependencies --write-locks`
- **Build Staging APK:** `./gradlew assembleStagingRelease`

## 2. Engineering Guardrails
- Never develop features directly on `main`; use feature/fix branches (`feat/<slug>`, `fix/<slug>`, `chore/<slug>`) or separate git worktrees.
- Keep `ARCHITECTURE.md` and `PROTOCOL.md` updated whenever schemas, APIs, DPs, or module boundaries change.
- Follow TDD: write failing unit/regression tests before or with implementation.
- Enforce `android:allowBackup="false"`, `android:usesCleartextTraffic="false"`, `android:exported="false"` defaults, Android Keystore / `EncryptedSharedPreferences`, and `.gitignore` secret rules (`*.jks`, `*.keystore`, `keystore.properties`, `local.properties`, `.env*`).
- Never hardcode secrets or weaken security/lint/test checks to pass a build.

## 3. Definition of Done
- All local deterministic checks in `P5Gate` (including `gradle.lockfile` check, `gitleaks dir . --redact`, `osv-scanner`, and pinned `semgrep --metrics=off`) pass before requesting LLM review.
- Phase 5 adversarial review passes (max 3 rounds before escalating to human) and UI changes pass Conditional UI E2E.
- Diffs >400 lines are split into smaller PRs; human comprehension walkthrough and `stagingRelease` device smoke test complete before merging to `main`.
- Explicit file staging (`git add <files>`) and Conventional Commit message; never push implicitly.
