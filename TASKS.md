# Task Queue — Vierro

Break work into atomic, independently testable milestones. Work on one branch per milestone (`feat/<slug>` / `chore/<slug>`).

## Milestones

- [~] **M1: Toolchain, Git Init & Android Project Scaffold** — Branch: `chore/android-scaffold`
  - Scope: Initialize Git + pre-commit hooks, scaffold Gradle Kotlin DSL project with `android-sideload` hardening (`allowBackup=false`, `usesCleartextTraffic=false`, `exported=false`), `dependencyLocking`, `ktlint`, `detekt`, and GitHub Actions CI (`android-ci.yml`, `bootstrap-locks.yml`).
  - Status: Scaffold committed on `chore/android-scaffold` (local JDK/SDK MSI blocked by org policy; building via GitHub Actions CI). Pending first CI run + `bootstrap-locks.yml` to commit `gradle.lockfile` & wrapper.

- [ ] **M2: Code-First Mock UI Prototype (Human Gate #2)** — Branch: `feat/ui-prototype`
  - Scope: Material 3 Compose screens with mock data: Dashboard (Adeliyo card + Auto Feeder "Pending REA" card), Controls & Unlocked Calibration/Sensitivity, Multi-Cat Health Trends & Visit Log, Raw DP Lab, Settings. `@Preview` across Compact/Medium/Expanded.
  - Verify: Visual inspection on device/emulator + Compose UI tests (`createComposeRule`); **Human Gate #2 sign-off**.

- [ ] **M3: Tuya v3.3 Local Protocol & Hybrid Transport (TDD)** — Branch: `feat/tuya-transport`
  - Scope: `TuyaV33FrameCodec`, `TuyaLocalClient` (TCP `6668` query/heartbeat/push/control), `TuyaCloudClient` (HMAC-SHA256 HTTPS), `HybridTuyaTransport`, `KeystoreCredentialStore`, `PetDeviceAdapter`.
  - Verify: Unit tests using real captured Tuya v3.3 packet hex fixtures + `P5Gate`.

- [ ] **M4: Multi-Cat Health Engine & Room Persistence (TDD)** — Branch: `feat/cat-health`
  - Scope: Room database (`cats`, `devices`, `litter_visits`, `dp_snapshots`, `health_alerts`, `feeding_events` stub), `CatMatcher`, `VisitDeduplicator`, `HealthAnomalyDetector`, `WorkManager` cloud backfill, CSV/JSON export.
  - Verify: Unit + Room migration/DAO tests + `P5Gate`.

- [ ] **M5: Live Wiring, Device Smoke Test & Launch Hardening** — Branch: `feat/live-wiring`
  - Scope: Wire `AdeliyoTuyaAdapter` + Room into UI, safety confirmation dialogs (`DP 102`, `DP 115`, Raw DP Lab), build signed `stagingRelease` APK (R8 enabled), test on real Android phone via `adb install` on both home Wi-Fi (`192.168.0.9:6668`) and mobile data (`openapi.tuyaus.com`).
  - Verify: `P5Gate` + Phase 5 QA + Pre-merge staging smoke test on real device.

- [ ] **M6: Auto Feeder REA & Adapter Plugin** — Branch: `feat/auto-feeder`
  - Scope: Reverse-engineer auto feeder protocol with REA, document in `PROTOCOL.md`, implement `AutoFeederAdapter : PetDeviceAdapter` and feeding telemetry UI.
  - Verify: Live hardware verification + `P5Gate` + Phase 5 QA.
