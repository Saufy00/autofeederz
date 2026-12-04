# Hardware & Protocol Specification (`PROTOCOL.md`)

This document records the reverse-engineered local and cloud protocol contracts for devices managed by **Vierro**. No secrets (`TUYA_LOCAL_KEY`, `TUYA_ACCESS_SECRET`, or account credentials) are stored here.

---

## Device #1: Adeliyo Automatic Cat Litter Box

### 1. Identity & Transport
- **Product Name:** `Adeliyo Litter Box` (`smart cat litter box`)
- **Tuya `product_id` / `productKey`:** `gdwv2yydnuhhvopa`
- **Tuya Category:** `msp`
- **Protocol Version:** **Tuya v3.3**
- **LAN Discovery (UDP `6667`):**
  - Frame: `000055aa` + `seqno` (4B BE) + `cmd=19 (0x13)` (4B BE) + `payloadLen` (4B BE) + `retcode=0x00000000` (4B) + AES-128-ECB ciphertext + IEEE CRC32 (4B BE) + `0000aa55`
  - Broadcast key: `md5("yGAdlopoPVldABfn")`
  - Payload fields: `ip`, `gwId`, `active`, `ablilty`, `encrypt`, `productKey`, `version: "3.3"`
- **Local Control & Telemetry (TCP `6668`):**
  - Encryption: AES-128-ECB (PKCS#7 / PKCS#5 padding) with the device's 16-byte `localKey`.
  - Commands used:
    - `0x0a` (`DP_QUERY`): Query all current DPs.
    - `0x09` (`HEART_BEAT`): Keepalive every ~8s (empty payload).
    - `0x08` (`STATUS`): Unsolicited real-time DP push from device (may include 15-byte `"3.3"` header after 4-byte `retcode`).
    - `0x07` (`CONTROL`): Write one or more DPs (`{"devId": ..., "uid": ..., "t": ..., "dps": {...}}`, prefixed with 15-byte `"3.3\0..."` v3.3 header).
- **Cloud Fallback (HTTPS `openapi.tuyaus.com`):**
  - Auth: Tuya OpenAPI HMAC-SHA256 signing (`client_id`, `access_token`, `t`, `sign_method=HMAC-SHA256`).
  - Read endpoints: `/v1.0/devices/{id}`, `/v2.0/cloud/thing/{id}/shadow/properties`, `/v1.0/iot-03/devices/{id}/status`, device logs.
  - Write endpoint: `POST /v1.0/iot-03/devices/{id}/commands` (requires `Read & Write` device permission in Tuya IoT).

---

### 2. Complete Data Point (DP) Reference (30 DPs)

Evidence legend:
- **Live-Verified (LAN):** Observed changing or pushed over TCP `6668` during live testing.
- **Observed (LAN Query):** Returned in local `DP_QUERY` (`0x0a`) snapshot.
- **Observed (Cloud Shadow):** Present in Tuya `/v2.0/cloud/thing/{id}/shadow/properties` (not returned in local `DP_QUERY` baseline).

| DP | Code | Type | Range / Units / Format | Evidence | Behavior & Notes |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **6** | `cat_weight` | Integer | `0–10000`, `scale: 3` (`kg`) | **Live-Verified (LAN)** | Weight in grams (e.g. `5482` = `5.482 kg`). Emitted on exit. |
| **7** | `excretion_times_day` | Integer | `0–60`, `times` | **Observed (LAN Query)** | Daily visit counter. |
| **8** | `excretion_time_day` | Integer | `0–1800`, `s` | **Live-Verified (LAN)** | Visit duration in seconds (e.g. `14` = 14s). Emitted on exit. |
| **17** | `deodorization` | Boolean | `true / false` | **Observed (LAN Query)** | Standard Tuya schema flag; toggling in Smart Life changed `DP 120`, not `DP 17`. |
| **22** | `fault` | Bitmap | Bits: `0=motor_fault`, `1=program_fault`, `2=g_sensor_fault` | **Observed (LAN Query)** | `0` = healthy. Decode individual bits for fault alerts. |
| **101** | `Clean` | Boolean | `true / false` | **Live-Verified (LAN)** | Active clean cycle (`true` while running; flips `false` when complete). |
| **102** | `empty` | Boolean | `true / false` | **Observed (LAN Query)** | Empty all litter. **Must require explicit UI confirmation** before writing `true`. |
| **103** | `trash_status` | Boolean | `true / false` | **Observed (Cloud Shadow)** | Waste bin status flag. |
| **104** | `monitoring` | Boolean | `true / false` | **Live-Verified (LAN)** | Cat/weight presence inside drum (`true` on entry, `false` on exit). |
| **105** | `Induction_Clean` | Boolean | `true / false` | **Live-Verified (LAN)** | Auto-clean after cat exits. Firmware disarms (`false`) during `DP 101` clean, re-arms (`true`) on finish. |
| **106** | `clean_time` | Raw | Base64 / bytes | **Observed (Cloud Shadow)** | Scheduled clean time payload. Expose in Raw DP Lab / schedule decoder. |
| **107** | `clean_time_switch` | Boolean | `true / false` | **Observed (Cloud Shadow)** | Scheduled clean enable toggle. |
| **108** | `Clean_taste` | Raw | Base64 / bytes (e.g. `"AQ=="`) | **Observed (Cloud Shadow)** | Deodorize schedule/mode payload. |
| **109** | `Clean_tasteSwitch` | Boolean | `true / false` | **Observed (LAN Query)** | Deodorize schedule enable toggle. |
| **110** | `not_disturb` | Raw | Base64 / bytes | **Observed (Cloud Shadow)** | Do-not-disturb schedule window payload. |
| **111** | `Clean_notice` | Boolean | `true / false` | **Live-Verified (LAN)** | Clean cycle notification toggle (R/W verified). |
| **112** | `toilet_notice` | Boolean | `true / false` | **Observed (Cloud Shadow)** | Toilet visit notification toggle. |
| **113** | `Net_notice` | Boolean | `true / false` | **Observed (Cloud Shadow)** | Network notification toggle. |
| **114** | `child_lock` | Boolean | `true / false` | **Live-Verified (LAN)** | Physical button child lock (R/W verified). |
| **115** | `calibration` | Boolean | `true / false` | **Observed (Cloud Shadow)** | Weight/sensor calibration trigger/state (hidden in Smart Life). |
| **116** | `unit` | Boolean | `true / false` | **Observed (Cloud Shadow)** | Display unit toggle (`kg` vs `lb`). |
| **117** | `induction_delay` | Integer | Minutes (observed `5 → 6`) | **Live-Verified (LAN)** | Delay before auto-clean starts after cat exits (R/W verified). |
| **118** | `induction_interval` | Integer | Minutes (observed `15 → 16`) | **Live-Verified (LAN)** | Minimum cooldown interval between auto-cleans (R/W verified). |
| **119** | `store_full_notify` | Boolean | `true / false` | **Observed (LAN Query)** | Waste bin full alert flag. |
| **120** | `odourless` | Boolean | `true / false` | **Live-Verified (LAN)** | **Real manual & auto deodorizer control/state** (R/W verified). |
| **121** | `smart_clean` | Boolean | `true / false` | **Observed (LAN Query)** | Smart/scheduled clean state flag. |
| **122** | `not_disturb_Switch` | Boolean | `true / false` | **Observed (LAN Query)** | Do-not-disturb enable toggle. |
| **123** | `usage_times` | Integer | Count | **Live-Verified (LAN)** | Usage event counter pushed on visit exit. |
| **124** | `capacity_calibration` | Integer | Observed `0 → 1 → 0` | **Live-Verified (LAN)** | Bin/drum capacity calibration value (hidden in Smart Life; R/W verified). |
| **125** | `sand_surface_calibration` | Integer | Observed `2 → 3 → 2` | **Live-Verified (LAN)** | Litter level/surface calibration value (hidden in Smart Life; R/W verified). |
| **126** | `auto_deordrizer` | Boolean | `true / false` | **Observed (LAN Query)** | Auto-deodorize after clean cycle completes. |
| **127** | `detection_sensitivity` | Integer | Observed `900` | **Observed (LAN Query)** | Presence/load-cell detection threshold (hidden in Smart Life). |
| **128** | `number` | Integer | Observed `111111` | **Observed (LAN Query)** | OEM numeric config/identifier (unverified; treat as read-only unless inspected in Raw DP Lab). |
| **129** | `ibs` | Integer | `0.01 lb` (e.g. `1208` = `12.08 lbs`) | **Live-Verified (LAN)** | Weight in hundredths of a pound (`5.482 kg` = `12.08 lbs`). |
| **130** | `deport_mode` | Boolean | `true / false` | **Observed (Cloud Shadow)** | OEM mode flag (unverified; expose in Raw DP Lab with caution). |

---

### 3. Verified State Machines

#### Visit & Weight Telemetry Flow
1. Cat enters drum → `DP 104 (monitoring)` changes `false → true`.
2. Cat exits drum → firmware computes stabilized weight & duration:
   - `DP 6 (cat_weight)` updates (grams)
   - `DP 129 (ibs)` updates (`0.01 lb`)
   - `DP 8 (excretion_time_day)` updates (seconds)
   - `DP 104 (monitoring)` changes `true → false`
   - `DP 123 (usage_times)` is pushed (`cmd=8`)

#### Clean → Auto-Deodorize Sequence
1. While cleaning (`DP 101 Clean = true`), firmware disarms `DP 105 (Induction_Clean = false)`.
2. When cleaning finishes:
   - `DP 101 (Clean)` → `false`
   - If `DP 126 (auto_deordrizer) == true`, `DP 120 (odourless)` → `true` (~77 ms later)
   - `DP 105 (Induction_Clean)` → `true`

---

## Device #2: Automatic Pet Feeder (Pending REA)
- **Status:** Not yet reverse-engineered.
- **Integration Plan:** Will implement `PetDeviceAdapter` (`DeviceKind.AUTO_FEEDER`) in Milestone M6 once its LAN/cloud protocol and DPs/endpoints are captured with REA.
