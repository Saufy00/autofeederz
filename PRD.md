# Product Requirements Document (PRD) — Vierro

## 1. Problem & Goal
- **Problem:** The stock Smart Life app hides advanced hardware controls/calibrations on the Adeliyo litter box, lacks proper multi-cat weight-based health tracking, and keeps each pet device siloed in generic vendor panels.
- **Goal:** Deliver **Vierro**, a sideloaded native Android app (Kotlin + Jetpack Compose) that controls the litter box from anywhere (fast local LAN at home, automatic Tuya Cloud fallback away), tracks multi-cat health telemetry, unlocks all 30 hardware DPs, and provides a pluggable device adapter ready for the automatic pet feeder.
- **Target Users:** Pet owner(s) in a multi-cat household running Android phones without an always-on home server/PC.

---

## 2. Core User Stories & Flows

- [ ] **US-1: Hybrid Anywhere Connectivity**
  - As a cat owner, I want the app to talk directly to my litter box on home Wi-Fi and seamlessly switch to Tuya Cloud when I am on 4G/5G, so I can monitor and control it from anywhere without a home server.
  - **Acceptance Criteria:**
    - Given the phone is on home Wi-Fi (`192.168.0.9:6668` reachable), when I open the dashboard or send a command, then it executes over Local Tuya v3.3 (`LOCAL` badge) in `< 300 ms`.
    - Given the phone is on mobile data or away from home, when local TCP `6668` fails/times out, then the app automatically routes reads and commands via Tuya Cloud (`CLOUD` badge) using credentials stored in Android Keystore.
    - Given no credentials are configured yet, when I open Settings, then I can enter and test my `localKey`, `deviceId`, `deviceIp`, and optional Tuya Cloud keys without anything hardcoded in the APK.

- [ ] **US-2: Full Control & Unlocked Hidden Features (Beyond Smart Life)**
  - As a power user, I want access to every hardware setting and hidden DP on the Adeliyo litter box, so I am not limited by Smart Life's simplified UI.
  - **Acceptance Criteria:**
    - Given the Controls screen, I can toggle **Clean** (`DP 101`), **Deodorize** (`DP 120`), **Child Lock** (`DP 114`), **Auto-Clean** (`DP 105`), **Auto-Deodorize** (`DP 126`), **Do Not Disturb** (`DP 122`), and notifications (`DP 111`, `112`, `113`).
    - I can adjust **Induction Delay** (`DP 117`) and **Induction Interval** (`DP 118`) with validated bounds.
    - I can access **Unlocked Calibration & Tuning**: **Detection Sensitivity** (`DP 127`), **Capacity Calibration** (`DP 124`), **Sand Surface Calibration** (`DP 125`), **Weight Calibration** (`DP 115`), **Unit** (`DP 116`), and **Raw Schedule Payloads** (`DP 106`, `108`, `110`).
    - Destructive/high-impact actions (**Empty All Litter** `DP 102`, **Weight Calibration** `DP 115`, and writes in **Raw DP Lab**) require an explicit confirmation dialog.
    - Fault bitmask (`DP 22`) decodes clearly into `motor_fault`, `program_fault`, and `g_sensor_fault`.

- [ ] **US-3: Multi-Cat Health Telemetry & Visit Matching**
  - As a multi-cat owner, I want every litter box visit matched to the right cat and logged over time, so I can spot weight changes or urinary/digestive pattern shifts early.
  - **Acceptance Criteria:**
    - I can create, edit, and archive multiple **Cat Profiles** (name, color tag, target weight range `minKg`–`maxKg`).
    - Each visit (`DP 104` / `DP 6` / `DP 8` / `DP 129`) is recorded once (deduplicated across local live pushes and periodic cloud log backfill) and auto-assigned to the matching cat, or marked `Unassigned / Ambiguous` for 1-tap manual reassignment when weight bands overlap.
    - Per-cat views show weight trend, daily visit count, average duration, and informational health flags (e.g., >24h without a visit, sudden frequency spike, rapid weight shift), clearly labeled as informational—not veterinary diagnosis.
    - I can export visit history as CSV or JSON.

- [ ] **US-4: Pluggable Auto-Feeder Readiness**
  - As a user planning to reverse-engineer an auto feeder next, I want the app architecture and dashboard to support multiple pet devices from Day 1, so adding the feeder later requires only a new adapter module and UI card.
  - **Acceptance Criteria:**
    - Dashboard renders registered devices via a `PetDeviceAdapter` registry, including an **Auto Feeder (Pending REA)** card.
    - Database schema includes a stubbed `feeding_events` table linked to `catId` for future correlation.

---

## 3. Non-Functional Requirements
- **Performance / Latency:** Local LAN commands `< 300 ms`; UI frame rendering smooth at 60fps; Room queries off main thread via Kotlin Coroutines/Flow.
- **Security & Privacy:** Sideloaded APK (`android:allowBackup="false"`, `android:usesCleartextTraffic="false"`, `android:exported="false"` defaults, R8/ProGuard shrinking, signed release APK). All secrets stored exclusively in hardware-backed Android Keystore / `EncryptedSharedPreferences`. Zero secrets in Git, logs, or APK resources.
- **Supported Platforms / Viewports:** Android 10+ (API 29+), Material 3 Compose responsive across **Compact** (phone portrait, `375dp`), **Medium** (foldable/small tablet, `600dp+`), and **Expanded** (tablet/landscape, `840dp+`).

---

## 4. Explicit Out of Scope (v1)
- Google Play Store publishing, Play Billing, or Play Integrity API.
- Multi-household user accounts, external backend server, or always-on PC/Raspberry Pi daemon.
- Auto-feeder control/protocol implementation (deferred to Milestone M6 after REA).
- Automated veterinary diagnosis or medical recommendations.

---

## 5. Success Criteria
- Signed `stagingRelease` APK passes `P5Gate` (lockfile check, ktlint, detekt, lint, unit tests, `gitleaks`, `osv-scanner`, `semgrep`) and installs via `adb install`.
- Verified end-to-end on the user's Android phone: Local TCP `6668` control & live visit logging on home Wi-Fi, Tuya Cloud control & log backfill on mobile data, multi-cat matching, and all unlocked DP controls.
