# System Architecture — Vierro

## 1. Tech Stack
- **Language & UI:** Kotlin `2.1.21` (`org.jetbrains.kotlin.plugin.compose 2.1.21`) + Jetpack Compose Material 3 (`Compose BOM 2025.06.00`, `material3-window-size-class`).
- **Build & Dependency Locking:** Gradle `8.13`, Android Gradle Plugin `8.10.1`, KSP `2.1.21-2.0.1`, Room `2.8.5`, Detekt `1.23.8`, Ktlint Gradle `12.2.0` (`compileSdk = 35`, `targetSdk = 35`, `minSdk = 29`) with `dependencyLocking { lockAllConfigurations() }` and committed `app/gradle.lockfile`.
- **Build Environment:** GitHub Actions (`ubuntu-latest`, Eclipse Temurin JDK 21, Android SDK 35, Gradle `8.13`) — local MSI installs are blocked by Windows organization policy. *Rationale: AGP 8.10.1 + Kotlin 2.1.21 + Compose BOM 2025.06.00 is stable, well-tested with Detekt 1.23.8 and Ktlint Gradle 12.2.0, and produces signed APKs cleanly in CI.*
- **Local Database:** Room (`androidx.room` `2.8.5` with KSP). *Rationale: `androidx.room` 2.8.5 is mature, widely supported across Android tooling/lint/detekt, and avoids Room 3's KMP-first API churn.*
- **Networking & Crypto:**
  - Local LAN: `java.net.Socket` + `javax.crypto.Cipher` (`AES/ECB/PKCS5Padding`) + IEEE CRC32 for Tuya v3.3 TCP `6668`.
  - Cloud API: OkHttp (HTTPS-only TLS) + `kotlinx.serialization` + `javax.crypto.Mac` (`HmacSHA256`) for Tuya OpenAPI (`https://openapi.tuyaus.com`).
- **Background Sync:** `WorkManager` periodic cloud log sync (every 15–30 min) to backfill visits missed while away/sleeping.
- **Secure Credential Storage:** Android Keystore + `EncryptedSharedPreferences` (Jetpack Security Crypto / Tink) for `TUYA_LOCAL_KEY`, `TUYA_ACCESS_ID`, and `TUYA_ACCESS_SECRET`.
- **Testing & Quality:** JUnit 5 / JUnit 4, Kotlinx Coroutines Test, Compose UI Test (`createComposeRule`), `ktlint`, `detekt`, Android `lint`, `gitleaks`, `osv-scanner`, `semgrep`.

---

## 2. Folder Structure
```text
app/src/main/java/com/vierro/app/
├── core/
│   ├── adapter/          # PetDeviceAdapter, DeviceKind, TransportMode, DeviceCommand
│   ├── crypto/           # KeystoreCredentialStore, TuyaCrypto (AES-ECB, HMAC-SHA256, CRC32)
│   └── protocol/tuya/    # TuyaV33FrameCodec, TuyaLocalClient, TuyaCloudClient, HybridTuyaTransport
├── data/
│   ├── local/            # VierroDatabase, DAOs, Room entities (cats, devices, visits, snapshots, alerts)
│   └── repository/       # DeviceRepository, CatHealthRepository, WorkManager CloudBackfillWorker
├── domain/
│   └── health/           # CatMatcher (weight-band matching), HealthAnomalyDetector, VisitDeduplicator
└── ui/
    ├── theme/            # Material 3 tokens, color palette, typography
    ├── dashboard/        # Multi-device overview + Adeliyo live status + Auto Feeder stub card
    ├── controls/         # Standard + Unlocked Calibration/Sensitivity controls + confirmation dialogs
    ├── cats/             # Multi-cat profiles, weight trends, visit log, manual reassignment, CSV/JSON export
    ├── dplab/            # Raw 30-DP inspector & guarded DP writer
    └── settings/         # Credential setup, LAN/Cloud connection test, trial/permission status
```

---

## 3. Data Model / Schema (Room)
- `cats` (`id`, `name`, `colorHex`, `minWeightGrams`, `maxWeightGrams`, `archived`, `createdAt`)
- `devices` (`id`, `name`, `kind` [`LITTER_BOX` | `AUTO_FEEDER`], `protocol` [`TUYA_V33` | `PENDING`], `localIp`, `productKey`, `enabled`)
- `litter_visits` (`id`, `deviceId`, `catId` nullable, `assignmentSource` [`AUTO` | `MANUAL` | `AMBIGUOUS`], `weightGrams`, `weightIbs`, `durationSec`, `timestampMs`, `source` [`LOCAL_PUSH` | `CLOUD_LOG`], `dedupKey` UNIQUE)
  - Indexes: `(deviceId, timestampMs)`, `(catId, timestampMs)`, `UNIQUE(dedupKey)` (`deviceId + 60s_bucket + weightGrams` so local push and cloud backfill never double-count a visit).
- `dp_snapshots` (`id`, `deviceId`, `dpId`, `code`, `rawValueJson`, `transport` [`LOCAL` | `CLOUD`], `timestampMs`)
- `health_alerts` (`id`, `catId` nullable, `severity` [`INFO` | `WARN`], `kind`, `message`, `acknowledged`, `timestampMs`)
- `feeding_events` *(stub for M6)* (`id`, `deviceId`, `catId` nullable, `gramsDispensed`, `timestampMs`)

---

## 4. Module & Transport Contracts

| Interface / Component | Input | Output / Behavior | Notes |
| :--- | :--- | :--- | :--- |
| `PetDeviceAdapter` | `DeviceCommand` (typed or raw DP) | `Flow<DeviceState>`, `Result<Unit>` | Implemented by `AdeliyoTuyaAdapter` now and `AutoFeederAdapter` in M6 |
| `HybridTuyaTransport` | `deviceId`, `localIp`, `dpMap` | Tries `TuyaLocalClient` (TCP `6668`, 2s connect timeout) → falls back to `TuyaCloudClient` (HTTPS) | Emits `TransportMode` (`LOCAL`, `CLOUD`, `OFFLINE`) |
| `CatMatcher` | `weightGrams`, `List<CatProfile>` | `CatMatchResult` (`Matched(catId)`, `Ambiguous(candidates)`, `Unmatched`) | Pure deterministic domain logic, 100% unit-tested |
| `TuyaCloudClient` | Keystore credentials | `getShadowProperties()`, `getDeviceLogs()`, `sendCommand()` | Requires `Read & Write` permission in Tuya IoT for commands |

---

## 5. Security Boundaries
- **Manifest & Network Hardening:** `android:allowBackup="false"`, `android:usesCleartextTraffic="false"`, `android:exported="false"` on all non-launcher components, R8/ProGuard enabled on `stagingRelease` and `release` builds.
- **Credentials:** Zero secrets in code, `BuildConfig`, `strings.xml`, or Git. User enters `TUYA_LOCAL_KEY`, `TUYA_ACCESS_ID`, `TUYA_ACCESS_SECRET` once in Settings → stored in Android Keystore (`EncryptedSharedPreferences`).
- **Logging:** Redact all tokens, keys, and signatures from Logcat and error messages.
- **Command Validation & Safety Gates:** Validate DP types/ranges before encoding; `DP 102` (`empty`), `DP 115` (`calibration`), and Raw DP Lab writes require an explicit confirmation dialog.
- **External Dependency Risk:** Tuya IoT Core free trial expires around `2026-12-16` (requires free 6-month extension in `iot.tuya.com`, plus switching device permission from `Read` to `Read & Write` for remote cloud commands).

---

## 6. Architecture Change Log
- `2026-12-04`: Initial architecture baseline for Vierro (`android-sideload` profile).
- `2026-12-04`: Pinned JDK 21, Gradle `8.13`, AGP `8.10.1`, Kotlin `2.1.21`, Compose BOM `2025.06.00`, KSP `2.1.21-2.0.1`, Room `2.8.5`, Detekt `1.23.8`, Ktlint Gradle `12.2.0`, `compileSdk = 35`, `targetSdk = 35`, `minSdk = 29`, built via GitHub Actions CI.
