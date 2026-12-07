package com.vierro.app.ui.mock

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Base64
import java.util.Locale
import kotlin.math.roundToInt

private const val MAX_ACTIVITY_LOG = 25
private const val LBS_PER_GRAM_HUNDREDTHS = 0.22046226
private const val DEFAULT_SIM_HOUR = 18
private const val MIN_CAT_WEIGHT_G = 500
private const val MIN_BAND_SPREAD_G = 100
private const val GRAMS_PER_KG = 1000.0
private const val HUNDREDTHS_PER_LB = 100.0
private const val INITIAL_VISIT_SEQ = 200
private const val INITIAL_CAT_SEQ = 10
private const val INITIAL_EVENT_SEQ = 10

enum class TransportMode(val label: String) {
    LOCAL("Home Wi-Fi"),
    CLOUD("Remote Cloud"),
    OFFLINE("Offline"),
}

enum class DpEvidence(val label: String) {
    LIVE_VERIFIED("Live LAN"),
    OBSERVED_LAN("LAN Query"),
    OBSERVED_CLOUD("Cloud"),
}

enum class DpType {
    BOOLEAN,
    INTEGER,
    BITMAP,
    RAW,
}

data class DpEntry(
    val id: Int,
    val code: String,
    val type: DpType,
    val rangeHint: String,
    val evidence: DpEvidence,
    val value: String,
    val notes: String,
    val requiresConfirmation: Boolean = false,
    val cautionOem: Boolean = false,
)

data class DpActivityEvent(
    val id: Int,
    val direction: String,
    val dpId: Int,
    val code: String,
    val value: String,
    val transport: String,
)

data class FaultFlags(
    val motorFault: Boolean,
    val programFault: Boolean,
    val gSensorFault: Boolean,
) {
    val isHealthy: Boolean
        get() = !motorFault && !programFault && !gSensorFault
}

fun decodeFaultBitmask(mask: Int): FaultFlags =
    FaultFlags(
        motorFault = (mask and AdeliyoDp.FAULT_BIT_MOTOR) != 0,
        programFault = (mask and AdeliyoDp.FAULT_BIT_PROGRAM) != 0,
        gSensorFault = (mask and AdeliyoDp.FAULT_BIT_GSENSOR) != 0,
    )

fun decodeBase64ToHex(base64: String): String =
    runCatching {
        val bytes = Base64.getDecoder().decode(base64.trim())
        if (bytes.isEmpty()) {
            "(empty)"
        } else {
            bytes.joinToString(" ") { b -> String.format(Locale.US, "%02X", b) }
        }
    }.getOrElse { "Invalid Base64" }

data class CatProfile(
    val id: String,
    val name: String,
    val colorHex: Long,
    val minWeightGrams: Int,
    val maxWeightGrams: Int,
)

enum class AssignmentSource(val label: String) {
    AUTO("Matched"),
    MANUAL("Confirmed"),
    AMBIGUOUS("Needs check"),
}

data class LitterVisit(
    val id: String,
    val catId: String?,
    val assignmentSource: AssignmentSource,
    val weightGrams: Int,
    val durationSec: Int,
    val timestampLabel: String,
    val sourceLabel: String,
    val daysAgo: Int = 0,
    val hourOfDay: Int = 12,
)

data class HealthAlert(
    val id: String,
    val catName: String,
    val title: String,
    val detail: String,
)

data class FeederStub(
    val name: String,
    val statusLabel: String,
    val summary: String,
)

data class SettingsDraft(
    val localIp: String,
    val deviceId: String,
    val localKeyMasked: String,
    val cloudAccessIdMasked: String,
    val cloudAccessSecretMasked: String,
    val readWritePermissionGranted: Boolean,
    val trialExpiryReminder: String,
    val lastTestResult: String,
)

enum class ExportFormat {
    CSV,
    JSON,
}

sealed interface PendingConfirmation {
    data object EmptyLitter : PendingConfirmation

    data object WeightCalibration : PendingConfirmation

    data class RawDpWrite(
        val dpId: Int,
        val code: String,
        val newValue: String,
    ) : PendingConfirmation
}

data class VierroMockUiState(
    val transportMode: TransportMode,
    val dps: List<DpEntry>,
    val cats: List<CatProfile>,
    val visits: List<LitterVisit>,
    val alerts: List<HealthAlert>,
    val feederStub: FeederStub,
    val settings: SettingsDraft,
    val dpActivityLog: List<DpActivityEvent> = emptyList(),
    val modifiedDpIds: Set<Int> = emptySet(),
    val pendingConfirmation: PendingConfirmation? = null,
    val statusBanner: String? = null,
) {
    fun dp(id: Int): DpEntry = dps.first { it.id == id }

    fun dpBool(id: Int): Boolean = dp(id).value.toBooleanStrictOrNull() ?: false

    fun dpInt(id: Int): Int = dp(id).value.toIntOrNull() ?: 0

    fun dpRaw(id: Int): String = dp(id).value

    val faultFlags: FaultFlags
        get() = decodeFaultBitmask(dpInt(AdeliyoDp.FAULT))
}

private fun seedCats(): List<CatProfile> =
    listOf(
        CatProfile(
            id = "cat_mochi",
            name = "Mochi",
            colorHex = 0xFF1E6B5C,
            minWeightGrams = 3800,
            maxWeightGrams = 4500,
        ),
        CatProfile(
            id = "cat_oyen",
            name = "Oyen",
            colorHex = 0xFFB4691E,
            minWeightGrams = 4300,
            maxWeightGrams = 5200,
        ),
        CatProfile(
            id = "cat_luna",
            name = "Luna",
            colorHex = 0xFF3E5F8A,
            minWeightGrams = 5300,
            maxWeightGrams = 6200,
        ),
    )

private fun seedVisits(): List<LitterVisit> = todayVisits + pastWeekVisits

private val todayVisits: List<LitterVisit> =
    listOf(
        LitterVisit(
            id = "visit_101",
            catId = null,
            assignmentSource = AssignmentSource.AMBIGUOUS,
            weightGrams = 4420,
            durationSec = 24,
            timestampLabel = "Today, 17:42",
            sourceLabel = "Home Wi-Fi",
            daysAgo = 0,
            hourOfDay = 17,
        ),
        LitterVisit(
            id = "visit_102",
            catId = "cat_luna",
            assignmentSource = AssignmentSource.AUTO,
            weightGrams = 5482,
            durationSec = 28,
            timestampLabel = "Today, 15:18",
            sourceLabel = "Home Wi-Fi",
            daysAgo = 0,
            hourOfDay = 15,
        ),
        LitterVisit(
            id = "visit_103",
            catId = "cat_oyen",
            assignmentSource = AssignmentSource.AUTO,
            weightGrams = 4540,
            durationSec = 31,
            timestampLabel = "Today, 13:10",
            sourceLabel = "Home Wi-Fi",
            daysAgo = 0,
            hourOfDay = 13,
        ),
        LitterVisit(
            id = "visit_104",
            catId = "cat_mochi",
            assignmentSource = AssignmentSource.AUTO,
            weightGrams = 4080,
            durationSec = 19,
            timestampLabel = "Today, 12:04",
            sourceLabel = "Cloud Sync",
            daysAgo = 0,
            hourOfDay = 12,
        ),
        LitterVisit(
            id = "visit_105",
            catId = "cat_oyen",
            assignmentSource = AssignmentSource.MANUAL,
            weightGrams = 4460,
            durationSec = 29,
            timestampLabel = "Today, 08:50",
            sourceLabel = "Home Wi-Fi",
            daysAgo = 0,
            hourOfDay = 8,
        ),
        LitterVisit(
            id = "visit_106",
            catId = "cat_oyen",
            assignmentSource = AssignmentSource.AUTO,
            weightGrams = 4520,
            durationSec = 26,
            timestampLabel = "Today, 04:15",
            sourceLabel = "Home Wi-Fi",
            daysAgo = 0,
            hourOfDay = 4,
        ),
    )

private val pastWeekVisits: List<LitterVisit> =
    listOf(
        LitterVisit(
            id = "visit_107",
            catId = "cat_luna",
            assignmentSource = AssignmentSource.AUTO,
            weightGrams = 5510,
            durationSec = 22,
            timestampLabel = "1d ago, 22:15",
            sourceLabel = "Cloud Sync",
            daysAgo = 1,
            hourOfDay = 22,
        ),
        LitterVisit(
            id = "visit_108",
            catId = "cat_mochi",
            assignmentSource = AssignmentSource.AUTO,
            weightGrams = 4090,
            durationSec = 20,
            timestampLabel = "1d ago, 09:40",
            sourceLabel = "Home Wi-Fi",
            daysAgo = 1,
            hourOfDay = 9,
        ),
        LitterVisit(
            id = "visit_109",
            catId = "cat_oyen",
            assignmentSource = AssignmentSource.AUTO,
            weightGrams = 4510,
            durationSec = 25,
            timestampLabel = "2d ago, 19:05",
            sourceLabel = "Home Wi-Fi",
            daysAgo = 2,
            hourOfDay = 19,
        ),
        LitterVisit(
            id = "visit_110",
            catId = "cat_luna",
            assignmentSource = AssignmentSource.AUTO,
            weightGrams = 5495,
            durationSec = 24,
            timestampLabel = "2d ago, 07:30",
            sourceLabel = "Home Wi-Fi",
            daysAgo = 2,
            hourOfDay = 7,
        ),
        LitterVisit(
            id = "visit_111",
            catId = "cat_mochi",
            assignmentSource = AssignmentSource.AUTO,
            weightGrams = 4065,
            durationSec = 18,
            timestampLabel = "3d ago, 21:12",
            sourceLabel = "Cloud Sync",
            daysAgo = 3,
            hourOfDay = 21,
        ),
        LitterVisit(
            id = "visit_112",
            catId = "cat_oyen",
            assignmentSource = AssignmentSource.AUTO,
            weightGrams = 4490,
            durationSec = 27,
            timestampLabel = "3d ago, 14:22",
            sourceLabel = "Home Wi-Fi",
            daysAgo = 3,
            hourOfDay = 14,
        ),
        LitterVisit(
            id = "visit_113",
            catId = "cat_luna",
            assignmentSource = AssignmentSource.AUTO,
            weightGrams = 5525,
            durationSec = 21,
            timestampLabel = "4d ago, 11:18",
            sourceLabel = "Home Wi-Fi",
            daysAgo = 4,
            hourOfDay = 11,
        ),
        LitterVisit(
            id = "visit_114",
            catId = "cat_mochi",
            assignmentSource = AssignmentSource.AUTO,
            weightGrams = 4070,
            durationSec = 22,
            timestampLabel = "5d ago, 08:05",
            sourceLabel = "Home Wi-Fi",
            daysAgo = 5,
            hourOfDay = 8,
        ),
        LitterVisit(
            id = "visit_115",
            catId = "cat_oyen",
            assignmentSource = AssignmentSource.AUTO,
            weightGrams = 4475,
            durationSec = 26,
            timestampLabel = "5d ago, 20:44",
            sourceLabel = "Home Wi-Fi",
            daysAgo = 5,
            hourOfDay = 20,
        ),
        LitterVisit(
            id = "visit_116",
            catId = "cat_luna",
            assignmentSource = AssignmentSource.AUTO,
            weightGrams = 5505,
            durationSec = 23,
            timestampLabel = "6d ago, 16:30",
            sourceLabel = "Cloud Sync",
            daysAgo = 6,
            hourOfDay = 16,
        ),
    )

private fun seedAlerts(): List<HealthAlert> =
    listOf(
        HealthAlert(
            id = "alert_1",
            catName = "Oyen",
            title = "More visits than usual today",
            detail =
                "3 visits in 12h vs 1.8 daily average. Informational trend only, " +
                    "not a veterinary diagnosis.",
        ),
    )

private fun seedActivityLog(): List<DpActivityEvent> =
    listOf(
        DpActivityEvent(
            id = 1,
            direction = "PUSH",
            dpId = AdeliyoDp.CAT_WEIGHT,
            code = "cat_weight",
            value = "5482",
            transport = "LOCAL",
        ),
        DpActivityEvent(
            id = 2,
            direction = "PUSH",
            dpId = AdeliyoDp.VISIT_DURATION,
            code = "excretion_time_day",
            value = "28",
            transport = "LOCAL",
        ),
        DpActivityEvent(
            id = 3,
            direction = "QUERY",
            dpId = AdeliyoDp.FAULT,
            code = "fault",
            value = "0",
            transport = "LOCAL",
        ),
    )

fun createInitialMockUiState(): VierroMockUiState =
    VierroMockUiState(
        transportMode = TransportMode.LOCAL,
        dps = seedAdeliyoDpCatalog(),
        cats = seedCats(),
        visits = seedVisits(),
        alerts = seedAlerts(),
        feederStub =
            FeederStub(
                name = "Automatic Pet Feeder",
                statusLabel = "Coming soon",
                summary = "Schedule meals, dispense portions, and get low-food or jam alerts.",
            ),
        settings =
            SettingsDraft(
                localIp = "192.168.0.9",
                deviceId = "ebe33523aeb2fe62c4himy",
                localKeyMasked = "placeholder-local-key",
                cloudAccessIdMasked = "placeholder-access-id",
                cloudAccessSecretMasked = "placeholder-access-secret",
                readWritePermissionGranted = true,
                trialExpiryReminder = "Renew your free Tuya Cloud trial before ~2026-12-16",
                lastTestResult = "Not tested yet",
            ),
        dpActivityLog = seedActivityLog(),
    )

class VierroMockController(
    initialState: VierroMockUiState = createInitialMockUiState(),
) {
    var state by mutableStateOf(initialState)
        private set

    private val baselineValues = seedAdeliyoDpCatalog().associate { it.id to it.value }
    private var nextVisitSeq = INITIAL_VISIT_SEQ
    private var nextCatSeq = INITIAL_CAT_SEQ
    private var nextEventSeq = INITIAL_EVENT_SEQ

    fun cycleTransportMode() {
        val next =
            when (state.transportMode) {
                TransportMode.LOCAL -> TransportMode.CLOUD
                TransportMode.CLOUD -> TransportMode.OFFLINE
                TransportMode.OFFLINE -> TransportMode.LOCAL
            }
        state =
            state.copy(
                transportMode = next,
                statusBanner = "Switched to ${next.label} mode.",
            )
    }

    fun startCleanCycle() {
        updateDp(AdeliyoDp.CLEAN, "true", "WRITE")
        updateDp(AdeliyoDp.INDUCTION_CLEAN, "false", "PUSH")
        state = state.copy(statusBanner = "Cleaning started · Auto-clean paused until finished.")
    }

    fun finishCleanCycle() {
        updateDp(AdeliyoDp.CLEAN, "false", "WRITE")
        val autoDeo = state.dpBool(AdeliyoDp.AUTO_DEODORIZER)
        if (autoDeo) {
            updateDp(AdeliyoDp.ODOURLESS, "true", "PUSH")
        }
        updateDp(AdeliyoDp.INDUCTION_CLEAN, "true", "PUSH")
        val msg =
            if (autoDeo) {
                "Cleaning finished · Air freshener started."
            } else {
                "Cleaning finished · Auto-clean ready."
            }
        state = state.copy(statusBanner = msg)
    }

    fun toggleBooleanDp(dpId: Int) {
        when (dpId) {
            AdeliyoDp.CLEAN -> {
                if (state.dpBool(AdeliyoDp.CLEAN)) finishCleanCycle() else startCleanCycle()
            }
            AdeliyoDp.EMPTY -> {
                state = state.copy(pendingConfirmation = PendingConfirmation.EmptyLitter)
            }
            AdeliyoDp.CALIBRATION -> {
                state = state.copy(pendingConfirmation = PendingConfirmation.WeightCalibration)
            }
            else -> {
                val next = !state.dpBool(dpId)
                updateDp(dpId, next.toString(), "WRITE")
                state = state.copy(statusBanner = "Setting updated.")
            }
        }
    }

    fun updateIntDp(
        dpId: Int,
        value: Int,
    ) {
        val clamped =
            when (dpId) {
                AdeliyoDp.INDUCTION_DELAY ->
                    value.coerceIn(AdeliyoDp.DELAY_MIN, AdeliyoDp.DELAY_MAX)
                AdeliyoDp.INDUCTION_INTERVAL ->
                    value.coerceIn(AdeliyoDp.INTERVAL_MIN, AdeliyoDp.INTERVAL_MAX)
                AdeliyoDp.CAPACITY_CALIBRATION, AdeliyoDp.SAND_SURFACE_CALIBRATION ->
                    value.coerceIn(AdeliyoDp.CAL_MIN, AdeliyoDp.CAL_MAX)
                AdeliyoDp.DETECTION_SENSITIVITY ->
                    value.coerceIn(AdeliyoDp.SENSITIVITY_MIN, AdeliyoDp.SENSITIVITY_MAX)
                else -> value
            }
        updateDp(dpId, clamped.toString(), "WRITE")
    }

    fun requestRawDpWrite(
        dpId: Int,
        newValue: String,
    ) {
        val trimmed = newValue.trim()
        if (trimmed.isEmpty()) return
        val entry = state.dp(dpId)
        state =
            state.copy(
                pendingConfirmation =
                    PendingConfirmation.RawDpWrite(
                        dpId = dpId,
                        code = entry.code,
                        newValue = trimmed,
                    ),
            )
    }

    fun confirmPendingAction() {
        val pending = state.pendingConfirmation ?: return
        when (pending) {
            PendingConfirmation.EmptyLitter -> {
                updateDp(AdeliyoDp.EMPTY, "true", "WRITE")
                state =
                    state.copy(
                        pendingConfirmation = null,
                        statusBanner = "Emptying all litter into the waste bin.",
                    )
            }
            PendingConfirmation.WeightCalibration -> {
                updateDp(AdeliyoDp.CALIBRATION, "true", "WRITE")
                state =
                    state.copy(
                        pendingConfirmation = null,
                        statusBanner = "Weight scale zeroed.",
                    )
            }
            is PendingConfirmation.RawDpWrite -> {
                updateDp(pending.dpId, pending.newValue, "WRITE")
                state =
                    state.copy(
                        pendingConfirmation = null,
                        statusBanner =
                            "DP ${pending.dpId} (${pending.code}) " +
                                "set to ${pending.newValue}.",
                    )
            }
        }
    }

    fun dismissPendingAction() {
        state = state.copy(pendingConfirmation = null)
    }

    fun resetModifiedDps() {
        val restored = seedAdeliyoDpCatalog()
        nextEventSeq += 1
        val event =
            DpActivityEvent(
                id = nextEventSeq,
                direction = "RESET",
                dpId = 0,
                code = "all_dps",
                value = "baseline",
                transport = state.transportMode.name,
            )
        state =
            state.copy(
                dps = restored,
                modifiedDpIds = emptySet(),
                dpActivityLog = (listOf(event) + state.dpActivityLog).take(MAX_ACTIVITY_LOG),
                statusBanner = "All 35 DPs reset to baseline snapshot.",
            )
    }

    fun buildDpSnapshotJson(): String {
        val rows =
            state.dps.joinToString(",\n") { dp ->
                val escapedVal = dp.value.replace("\"", "\\\"")
                "  {\"id\":${dp.id},\"code\":\"${dp.code}\"," +
                    "\"type\":\"${dp.type.name}\",\"value\":\"$escapedVal\"}"
            }
        return "[\n$rows\n]"
    }

    fun simulateCatVisit(
        weightGrams: Int,
        durationSec: Int,
    ) {
        val lbsHundredths = (weightGrams * LBS_PER_GRAM_HUNDREDTHS).roundToInt()
        val matchingCats =
            state.cats.filter { weightGrams in it.minWeightGrams..it.maxWeightGrams }
        val (catId, source) =
            when (matchingCats.size) {
                1 -> matchingCats.first().id to AssignmentSource.AUTO
                else -> null to AssignmentSource.AMBIGUOUS
            }
        nextVisitSeq += 1
        val newVisit =
            LitterVisit(
                id = "visit_$nextVisitSeq",
                catId = catId,
                assignmentSource = source,
                weightGrams = weightGrams,
                durationSec = durationSec,
                timestampLabel = "Just now",
                sourceLabel = "Home Wi-Fi",
                daysAgo = 0,
                hourOfDay = DEFAULT_SIM_HOUR,
            )
        updateDp(AdeliyoDp.CAT_WEIGHT, weightGrams.toString(), "PUSH")
        updateDp(AdeliyoDp.WEIGHT_LBS, lbsHundredths.toString(), "PUSH")
        updateDp(AdeliyoDp.VISIT_DURATION, durationSec.toString(), "PUSH")
        updateDp(
            AdeliyoDp.VISITS_TODAY,
            (state.dpInt(AdeliyoDp.VISITS_TODAY) + 1).toString(),
            "PUSH",
        )
        updateDp(
            AdeliyoDp.USAGE_TIMES,
            (state.dpInt(AdeliyoDp.USAGE_TIMES) + 1).toString(),
            "PUSH",
        )
        val catLabel = state.cats.firstOrNull { it.id == catId }?.name ?: "Needs check"
        state =
            state.copy(
                visits = listOf(newVisit) + state.visits,
                statusBanner = "New visit logged: ${formatWeightKg(weightGrams)} kg ($catLabel).",
            )
    }

    fun reassignVisit(
        visitId: String,
        catId: String,
    ) {
        val updated =
            state.visits.map { visit ->
                if (visit.id == visitId) {
                    visit.copy(catId = catId, assignmentSource = AssignmentSource.MANUAL)
                } else {
                    visit
                }
            }
        val catName = state.cats.firstOrNull { it.id == catId }?.name ?: catId
        state =
            state.copy(
                visits = updated,
                statusBanner = "Visit confirmed for $catName.",
            )
    }

    fun addCat(
        name: String,
        minWeightGrams: Int,
        maxWeightGrams: Int,
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val low = minOf(minWeightGrams, maxWeightGrams).coerceAtLeast(MIN_CAT_WEIGHT_G)
        val high = maxOf(minWeightGrams, maxWeightGrams).coerceAtLeast(low + MIN_BAND_SPREAD_G)
        nextCatSeq += 1
        val newCat =
            CatProfile(
                id = "cat_$nextCatSeq",
                name = cleanName,
                colorHex = 0xFF4A635D,
                minWeightGrams = low,
                maxWeightGrams = high,
            )
        state =
            state.copy(
                cats = state.cats + newCat,
                statusBanner = "Added profile for $cleanName.",
            )
    }

    fun updateSettings(draft: SettingsDraft) {
        state = state.copy(settings = draft)
    }

    fun runConnectionTest() {
        val result =
            when (state.transportMode) {
                TransportMode.LOCAL ->
                    "Connected over Home Wi-Fi (${state.settings.localIp}, 42 ms)"
                TransportMode.CLOUD ->
                    "Connected via Remote Cloud (210 ms)"
                TransportMode.OFFLINE ->
                    "Offline: switch to Home Wi-Fi or Remote Cloud to test."
            }
        state =
            state.copy(
                settings = state.settings.copy(lastTestResult = result),
                statusBanner = result,
            )
    }

    fun buildExportPreview(format: ExportFormat): String {
        val catLookup = state.cats.associateBy { it.id }
        return when (format) {
            ExportFormat.CSV -> {
                val header = "id,cat,status,weight_g,duration_s,time,source"
                val rows =
                    state.visits.joinToString("\n") { v ->
                        val catName = v.catId?.let { catLookup[it]?.name } ?: "Unassigned"
                        "${v.id},$catName,${v.assignmentSource.label}," +
                            "${v.weightGrams},${v.durationSec}," +
                            "\"${v.timestampLabel}\",${v.sourceLabel}"
                    }
                "$header\n$rows"
            }
            ExportFormat.JSON -> {
                val items =
                    state.visits.joinToString(",\n") { v ->
                        val catName = v.catId?.let { catLookup[it]?.name } ?: "Unassigned"
                        "  {\"id\":\"${v.id}\",\"cat\":\"$catName\"," +
                            "\"weightGrams\":${v.weightGrams},\"durationSec\":${v.durationSec}}"
                    }
                "[\n$items\n]"
            }
        }
    }

    fun clearBanner() {
        state = state.copy(statusBanner = null)
    }

    private fun updateDp(
        dpId: Int,
        newValue: String,
        direction: String,
    ) {
        val updatedDps =
            state.dps.map { entry ->
                if (entry.id == dpId) entry.copy(value = newValue) else entry
            }
        val modified =
            updatedDps
                .filter { baselineValues[it.id] != it.value }
                .map { it.id }
                .toSet()
        val code = updatedDps.first { it.id == dpId }.code
        nextEventSeq += 1
        val event =
            DpActivityEvent(
                id = nextEventSeq,
                direction = direction,
                dpId = dpId,
                code = code,
                value = newValue,
                transport = state.transportMode.name,
            )
        state =
            state.copy(
                dps = updatedDps,
                modifiedDpIds = modified,
                dpActivityLog = (listOf(event) + state.dpActivityLog).take(MAX_ACTIVITY_LOG),
            )
    }
}

fun formatWeightKg(grams: Int): String {
    return String.format(Locale.US, "%.2f", grams / GRAMS_PER_KG)
}

fun formatHundredthsLbs(hundredths: Int): String {
    return String.format(Locale.US, "%.2f", hundredths / HUNDREDTHS_PER_LB)
}
