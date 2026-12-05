# Task Queue — Vierro

Break work into atomic, independently testable milestones. Work on one branch per milestone (`feat/<slug>` / `chore/<slug>`).

## Milestones

- [x] **M1: Toolchain, Git Init & Android Project Scaffold** — Branch: `chore/android-scaffold`
  - Scope: Initialize Git + pre-commit hooks, scaffold Gradle Kotlin DSL project with `android-sideload` hardening (`allowBackup=false`, `usesCleartextTraffic=false`, `exported=false`), `dependencyLocking`, `ktlint`, `detekt`, and GitHub Actions CI (`android-ci.yml`, `bootstrap-locks.yml`).
  - Status: `android-ci #6` green with Gradle 8.13 wrapper & `app/gradle.lockfile` (Logback `1.5.38`) committed; pre-merge review hardening applied (explicit `stagingRelease` signing fallback flag, `app/gradle.lockfile` PR gate, `./gradlew` wrapper usage, pinned `semgrep==1.188.0`). Pending final CI check & PR merge to `main`.

- [ ] **M2: Code-First Mock UI Prototype (Human Gate #2)** — Branch: `feat/ui-prototype`
  - Scope: Material 3 Compose screens with mock data: Dashboard (Adeliyo card + Auto Feeder "Pending REA" card), Controls & Unlocked Calibration/Sensitivity, Multi-Cat Health Trends & Visit Log, Raw DP Lab, Settings. `@Preview` across Compact/Medium/Expanded.
  - Verify: Visual inspection on device/emulator + Compose UI tests (`createComposeRule`); **Human Gate #2 sign-off**.

- [ ] **M3: Tuya v3.3 Local Protocol & Hybrid Transport (TDD)** — Branch: `feat/tuya-transport`
  - Scope: `TuyaV33FrameCodec`, `TuyaLocalClient` (TCP `6668` query/heartbeat/push/control), `TuyaCloudClient` (HMAC-SHA256 HTTPS), `HybridTuyaTransport`, `KeystoreCredentialStore`, `PetDeviceAdapter`, and `android:dataExtractionRules` for Android 12+ D2D transfer hardening.
  - Verify: Unit tests using real captured Tuya v3.3 packet hex fixtures + `P5Gate` (refresh `app/gradle.lockfile` including `release*` configurations on next dependency change).

- [ ] **M4: Multi-Cat Health Engine & Room Persistence (TDD)** — Branch: `feat/cat-health`
  - Scope: Room database (`cats`, `devices`, `litter_visits`, `dp_snapshots`, `health_alerts`, `feeding_events` stub), `CatMatcher`, `VisitDeduplicator`, `HealthAnomalyDetector`, `WorkManager` cloud backfill, CSV/JSON export.
  - Verify: Unit + Room migration/DAO tests + `P5Gate`.

- [ ] **M5: Live Wiring, Device Smoke Test & Launch Hardening** — Branch: `feat/live-wiring`
  - Scope: Wire `AdeliyoTuyaAdapter` + Room into UI, safety confirmation dialogs (`DP 102`, `DP 115`, Raw DP Lab), build signed `stagingRelease` APK (R8 enabled), test on real Android phone via `adb install` on both home Wi-Fi (`192.168.0.9:6668`) and mobile data (`openapi.tuyaus.com`).
  - Verify: `P5Gate` + Phase 5 QA + Pre-merge staging smoke test on real device.

- [ ] **M6: Auto Feeder REA & Adapter Plugin** — Branch: `feat/auto-feeder`
  - Scope: Reverse-engineer auto feeder protocol with REA, document in `PROTOCOL.md`, implement `AutoFeederAdapter : PetDeviceAdapter` and feeding telemetry UI.
  - Verify: Live hardware verification + `P5Gate` + Phase 5 QA.
