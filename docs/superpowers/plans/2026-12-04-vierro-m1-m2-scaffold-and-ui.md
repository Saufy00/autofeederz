# Vierro M1 & M2 (Android Scaffold + Mock UI Prototype) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use `subagent-driven-development` (recommended) or `executing-plans` to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Scaffold the hardened sideloaded Android project (M1) and build the clickable Material 3 Compose Mock UI Prototype (M2 — Phase 3, Human Approval Gate #2) for **Vierro**.

**Architecture:** Single-module Android Kotlin + Jetpack Compose app (`com.vierro.app`) structured into clean boundaries (`core/adapter`, `core/crypto`, `core/protocol/tuya`, `data/*`, `domain/health`, `ui/*`). M1 locks Gradle dependencies (`gradle.lockfile`) and enforces `android-sideload` security gates (`ktlint`, `detekt`, `lint`, `gitleaks`, R8); M2 builds all 5 clickable screens with realistic mock data before any network or Room implementation is wired.

**Tech Stack:** Eclipse Temurin JDK 21, Gradle `8.13`, AGP `8.13.0`, Kotlin `2.1.21`, KSP `2.1.21-2.0.1`, Jetpack Compose BOM `2026.11.01` (Material 3 + `material3-window-size-class`), Detekt `1.23.8`, Ktlint Gradle `12.2.0`, `compileSdk = 35`, `targetSdk = 35`, `minSdk = 29`.

**Spec:** [PRD.md](../../../PRD.md), [ARCHITECTURE.md](../../../ARCHITECTURE.md), [PROTOCOL.md](../../../PROTOCOL.md)

## Global Constraints
- `minSdk = 29`, `compileSdk = 35`, `targetSdk = 35`.
- `android:allowBackup="false"`, `android:usesCleartextTraffic="false"`, `android:exported="false"` on all non-launcher components.
- `dependencyLocking { lockAllConfigurations() }` enabled and `gradle.lockfile` committed.
- Zero hardcoded secrets (`TUYA_LOCAL_KEY`, `TUYA_ACCESS_ID`, `TUYA_ACCESS_SECRET`) in code, resources, or `BuildConfig`.
- `P5Gate` must pass: `test -f gradle.lockfile && ./gradlew ktlintCheck detekt lint testDebugUnitTest && gitleaks dir . --redact && osv-scanner . && semgrep --metrics=off --config p/kotlin --config p/secrets`.
- Never commit directly to `main`; M1 runs on `chore/android-scaffold`, M2 runs on `feat/ui-prototype`.

---

## File Structure Map

### M1 (`chore/android-scaffold`)
- `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`
- `gradle/libs.versions.toml`
- `gradle/wrapper/gradle-wrapper.properties`, `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`
- `config/detekt/detekt.yml`
- `app/build.gradle.kts`, `app/proguard-rules.pro`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/vierro/app/MainActivity.kt`
- `app/src/test/java/com/vierro/app/VierroSmokeTest.kt`
- `gradle.lockfile` (and `app/gradle.lockfile` if generated per-project)

### M2 (`feat/ui-prototype`)
- `app/src/main/java/com/vierro/app/ui/theme/Theme.kt`
- `app/src/main/java/com/vierro/app/ui/mock/MockVierroData.kt`
- `app/src/main/java/com/vierro/app/ui/navigation/VierroNavShell.kt`
- `app/src/main/java/com/vierro/app/ui/dashboard/DashboardScreen.kt`
- `app/src/main/java/com/vierro/app/ui/controls/ControlsScreen.kt`
- `app/src/main/java/com/vierro/app/ui/cats/CatsHealthScreen.kt`
- `app/src/main/java/com/vierro/app/ui/dplab/DpLabScreen.kt`
- `app/src/main/java/com/vierro/app/ui/settings/SettingsScreen.kt`
- `app/src/androidTest/java/com/vierro/app/VierroUiPrototypeTest.kt`

---

## Milestone M1 Tasks (`chore/android-scaffold`)

### Task 1: Gradle Wrapper, Version Catalog, and Root Build Configuration
**Files:**
- Create: `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `config/detekt/detekt.yml`, Gradle wrapper (`8.13`).

- [ ] **Step 1:** Bootstrap Gradle 8.13 wrapper (download or invoke `gradle wrapper --gradle-version 8.13 --distribution-type bin` so `gradlew`, `gradlew.bat`, and `gradle/wrapper/*` exist).
- [ ] **Step 2:** Create `gradle.properties`:
  ```properties
  org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
  android.useAndroidX=true
  kotlin.code.style=official
  android.nonTransitiveRClass=true
  ```
- [ ] **Step 3:** Create `gradle/libs.versions.toml` with pinned versions (`agp = "8.13.0"`, `kotlin = "2.1.21"`, `ksp = "2.1.21-2.0.1"`, `composeBom = "2026.11.01"`, `activityCompose = "1.10.1"`, `lifecycle = "2.8.7"`, `room = "2.8.5"`, `work = "2.10.0"`, `okhttp = "4.12.0"`, `serialization = "1.8.0"`, `securityCrypto = "1.1.0-alpha06"`, `detekt = "1.23.8"`, `ktlint = "12.2.0"`, `junit4 = "4.13.2"`, `androidxJunit = "1.2.1"`, `espresso = "3.6.1"`).
- [ ] **Step 4:** Create `settings.gradle.kts` (`pluginManagement`, `dependencyResolutionManagement` with `google()` and `mavenCentral()`, `rootProject.name = "Vierro"`, `include(":app")`) and root `build.gradle.kts` (`plugins { ... apply false }` + `dependencyLocking { lockAllConfigurations() }` across `allprojects`).
- [ ] **Step 5:** Create `config/detekt/detekt.yml` with Compose-friendly naming rules (`FunctionNaming` ignoring `@Composable` functions).

### Task 2: App Module, Hardened Manifest, R8 Rules, Smoke Test, and Lockfile
**Files:**
- Create: `app/build.gradle.kts`, `app/proguard-rules.pro`, `app/src/main/AndroidManifest.xml`, `app/src/main/java/com/vierro/app/MainActivity.kt`, `app/src/test/java/com/vierro/app/VierroSmokeTest.kt`.

- [ ] **Step 1: Write failing smoke test first (`VierroSmokeTest.kt`)**
  ```kotlin
  package com.vierro.app

  import org.junit.Assert.assertEquals
  import org.junit.Test

  class VierroSmokeTest {
      @Test
      fun appPackageMatchesContract() {
          assertEquals("com.vierro.app", BuildConfig.APPLICATION_ID)
      }
  }
  ```
- [ ] **Step 2:** Create `app/build.gradle.kts`:
  - `applicationId = "com.vierro.app"`, `minSdk = 29`, `compileSdk = 35`, `targetSdk = 35`, `buildFeatures { compose = true; buildConfig = true }`.
  - Build types: `debug`, `stagingRelease` (`initWith(getByName("release"))`, `isMinifyEnabled = true`, `isShrinkResources = true`, signed with debug/local staging keystore for local device smoke tests), `release` (`isMinifyEnabled = true`, `isShrinkResources = true`).
  - Configure `ktlint` and `detekt` plugins + `dependencyLocking { lockAllConfigurations() }`.
- [ ] **Step 3:** Create `app/src/main/AndroidManifest.xml` with `android:allowBackup="false"`, `android:usesCleartextTraffic="false"`, `INTERNET` & `ACCESS_NETWORK_STATE` permissions, and `MainActivity` (`android:exported="true"`).
- [ ] **Step 4:** Create minimal `MainActivity.kt` (`setContent { MaterialTheme { Text("Vierro") } }`) and `app/proguard-rules.pro`.
- [ ] **Step 5:** Generate lockfile & run M1 gate:
  `./gradlew dependencies --write-locks`
  `./gradlew ktlintCheck detekt lint testDebugUnitTest`
  `gitleaks dir . --redact`
- [ ] **Step 6:** Commit M1 on `chore/android-scaffold`:
  `git add <explicit M1 files> && git commit -m "chore: scaffold hardened Vierro Android project"`

---

## Milestone M2 Tasks (`feat/ui-prototype` — Phase 3, Human Gate #2)

### Task 3: Material 3 Theme & Realistic Mock State (`MockVierroData.kt`)
**Files:**
- Create: `app/src/main/java/com/vierro/app/ui/theme/Theme.kt`, `app/src/main/java/com/vierro/app/ui/mock/MockVierroData.kt`.

- [ ] **Step 1:** Implement `VierroTheme` (Material 3 light/dark color schemes + typography).
- [ ] **Step 2:** Implement `MockVierroData.kt` with realistic domain models (`TransportMode.LOCAL / CLOUD / OFFLINE`, `CatProfile` list for 3 cats including overlapping weights, `LitterVisit` history, all 30 `DpEntry` definitions from `PROTOCOL.md`, `FaultFlags` for `DP 22`, and `AutoFeederStub` `"Pending REA"`).

### Task 4: Responsive Navigation Shell & 5 Clickable Prototype Screens
**Files:**
- Create: `VierroNavShell.kt`, `DashboardScreen.kt`, `ControlsScreen.kt`, `CatsHealthScreen.kt`, `DpLabScreen.kt`, `SettingsScreen.kt`; Modify: `MainActivity.kt`.

- [ ] **Step 1:** Build `VierroNavShell.kt` using `calculateWindowSizeClass` — `NavigationBar` on `Compact`, `NavigationRail` on `Medium`/`Expanded`, plus persistent top `LOCAL` / `CLOUD` transport pill.
- [ ] **Step 2:** Build `DashboardScreen.kt` (Adeliyo Litter Box live card: current weight, daily visits, bin/fault status, quick Clean & Deodorize buttons; plus "Auto Feeder — Pending REA" card).
- [ ] **Step 3:** Build `ControlsScreen.kt` (Standard controls `101`, `120`, `114`, `105`, `126`, `122`, `117`, `118`, `111`–`113`; **Unlocked Calibration & Tuning** section `127`, `124`, `125`, `115`, `116`, `106`/`108`/`110`; confirmation `AlertDialog` guarding **Empty All Litter** `DP 102` and **Calibration** `DP 115`).
- [ ] **Step 4:** Build `CatsHealthScreen.kt` (cat profile chips, per-cat weight & visit count summary cards, visit log with `AMBIGUOUS` reassignment dialog, informational anomaly banner, mock CSV/JSON export button).
- [ ] **Step 5:** Build `DpLabScreen.kt` (searchable table of all 30 DPs with evidence badge and confirmation-gated write editor) and `SettingsScreen.kt` (local IP / `localKey` / Tuya Cloud credential inputs, test-connection button, trial expiry reminder).
- [ ] **Step 6:** Add `@Preview` functions for Compact (`360x800`), Medium (`700x900`), and Expanded (`1280x800`).

### Task 5: Compose UI Prototype Tests & Verification (Human Gate #2)
**Files:**
- Create: `app/src/androidTest/java/com/vierro/app/VierroUiPrototypeTest.kt` (plus unit tests for `MockVierroData` / confirmation state logic).

- [ ] **Step 1:** Write Compose UI tests verifying all 5 tabs navigate cleanly, `DP 102` Empty shows confirmation dialog before mutating mock state, and ambiguous visits can be reassigned to a cat.
- [ ] **Step 2:** Run `./gradlew ktlintCheck detekt lint testDebugUnitTest` (and `connectedDebugAndroidTest` if phone/emulator is attached).
- [ ] **Step 3:** Commit M2 on `feat/ui-prototype` and **stop at Human Approval Gate #2** for user review of the mock UI before wiring backend/protocol code in M3.
