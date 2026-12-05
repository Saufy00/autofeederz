package com.vierro.app.ui.mock

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale
import kotlin.math.roundToInt

enum class TransportMode(val label: String) {
    LOCAL("LOCAL"),
    CLOUD("CLOUD"),
    OFFLINE("OFFLINE"),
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
        motorFault = (mask and 1) != 0,
        programFault = (mask and 2) != 0,
        gSensorFault = (mask and 4) != 0,
    )

data class CatProfile(
    val id: String,
    val name: String,
    val colorHex: Long,
    val minWeightGrams: Int,
    val maxWeightGrams: Int,
)

enum class AssignmentSource(val label: String) {
    AUTO("AUTO"),
    MANUAL("MANUAL"),
    AMBIGUOUS("AMBIGUOUS"),
}

data class LitterVisit(
    val id: String,
    val catId: String?,
    val assignmentSource: AssignmentSource,
    val weightGrams: Int,
    val durationSec: Int,
    val timestampLabel: String,
    val sourceLabel: String,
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
    val pendingConfirmation: PendingConfirmation? = null,
    val statusBanner: String? = null,
) {
    fun dp(id: Int): DpEntry = dps.first { it.id == id }

    fun dpBool(id: Int): Boolean = dp(id).value.toBooleanStrictOrNull() ?: false

    fun dpInt(id: Int): Int = dp(id).value.toIntOrNull() ?: 0

    fun dpRaw(id: Int): String = dp(id).value

    val faultFlags: FaultFlags
        get() = decodeFaultBitmask(dpInt(22))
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

private fun seedVisits(): List<LitterVisit> =
    listOf(
        LitterVisit(
            id = "visit_101",
            catId = null,
            assignmentSource = AssignmentSource.AMBIGUOUS,
            weightGrams = 4420,
            durationSec = 24,
            timestampLabel = "Today, 17:42",
            sourceLabel = "LOCAL_PUSH",
        ),
        LitterVisit(
            id = "visit_102",
            catId = "cat_luna",
            assignmentSource = AssignmentSource.AUTO,
            weightGrams = 5482,
            durationSec = 28,
            timestampLabel = "Today, 15:18",
            sourceLabel = "LOCAL_PUSH",
        ),
        LitterVisit(
            id = "visit_103",
            catId = "cat_mochi",
            assignmentSource = AssignmentSource.AUTO,
            weightGrams = 4080,
            durationSec = 19,
            timestampLabel = "Today, 12:04",
            sourceLabel = "CLOUD_LOG",
        ),
        LitterVisit(
            id = "visit_104",
            catId = "cat_oyen",
            assignmentSource = AssignmentSource.MANUAL,
            weightGrams = 4460,
            durationSec = 31,
            timestampLabel = "Today, 08:50",
            sourceLabel = "LOCAL_PUSH",
        ),
        LitterVisit(
            id = "visit_105",
            catId = "cat_luna",
            assignmentSource = AssignmentSource.AUTO,
            weightGrams = 5510,
            durationSec = 22,
            timestampLabel = "Yesterday, 22:15",
            sourceLabel = "CLOUD_LOG",
        ),
    )

private fun seedAlerts(): List<HealthAlert> =
    listOf(
        HealthAlert(
            id = "alert_1",
            catName = "Oyen",
            title = "Higher visit frequency today",
            detail = "3 visits in 12h vs 1.8 daily baseline. Informational trend only, " +
                "not a veterinary diagnosis.",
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
                name = "AJCloud Automatic Pet Feeder",
                statusLabel = "Protocol mapped · Adapter in M6",
                summary = "Cloud dispense, schedules, and jam/low-food logs planned for M6.",
            ),
        settings =
            SettingsDraft(
                localIp = "192.168.0.9",
                deviceId = "ebe33523aeb2fe62c4himy",
                localKeyMasked = "placeholder-local-key",
                cloudAccessIdMasked = "placeholder-access-id",
                cloudAccessSecretMasked = "placeholder-access-secret",
                readWritePermissionGranted = true,
                trialExpiryReminder = "Extend Tuya IoT Core trial before ~2026-12-16",
                lastTestResult = "Not tested yet (mock prototype)",
            ),
    )

class VierroMockController(
    initialState: VierroMockUiState = createInitialMockUiState(),
) {
    var state by mutableStateOf(initialState)
        private set

    private var nextVisitSeq = 200
    private var nextCatSeq = 10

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
                statusBanner = "Transport switched to ${next.label} (mock).",
            )
    }

    fun startCleanCycle() {
        updateDp(101, "true")
        updateDp(105, "false")
        state = state.copy(statusBanner = "Clean cycle started (DP 101=true, DP 105 disarmed).")
    }

    fun finishCleanCycle() {
        updateDp(101, "false")
        val autoDeo = state.dpBool(126)
        if (autoDeo) {
            updateDp(120, "true")
        }
        updateDp(105, "true")
        val msg =
            if (autoDeo) {
                "Clean finished: auto-deodorize triggered (DP 120=true) and DP 105 re-armed."
            } else {
                "Clean finished and DP 105 re-armed."
            }
        state = state.copy(statusBanner = msg)
    }

    fun toggleBooleanDp(dpId: Int) {
        when (dpId) {
            101 -> {
                if (state.dpBool(101)) finishCleanCycle() else startCleanCycle()
            }
            102 -> {
                state = state.copy(pendingConfirmation = PendingConfirmation.EmptyLitter)
            }
            115 -> {
                state = state.copy(pendingConfirmation = PendingConfirmation.WeightCalibration)
            }
            else -> {
                val next = !state.dpBool(dpId)
                updateDp(dpId, next.toString())
                state = state.copy(statusBanner = "DP $dpId (${state.dp(dpId).code}) -> $next")
            }
        }
    }

    fun updateIntDp(
        dpId: Int,
        value: Int,
    ) {
        val clamped =
            when (dpId) {
                117 -> value.coerceIn(1, 30)
                118 -> value.coerceIn(5, 60)
                124, 125 -> value.coerceIn(0, 10)
                127 -> value.coerceIn(100, 2000)
                else -> value
            }
        updateDp(dpId, clamped.toString())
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
                updateDp(102, "true")
                state =
                    state.copy(
                        pendingConfirmation = null,
                        statusBanner = "Confirmed: Empty All Litter triggered (DP 102=true).",
                    )
            }
            PendingConfirmation.WeightCalibration -> {
                updateDp(115, "true")
                state =
                    state.copy(
                        pendingConfirmation = null,
                        statusBanner = "Confirmed: Weight calibration started (DP 115=true).",
                    )
            }
            is PendingConfirmation.RawDpWrite -> {
                updateDp(pending.dpId, pending.newValue)
                state =
                    state.copy(
                        pendingConfirmation = null,
                        statusBanner = "Confirmed: DP ${pending.dpId} (${pending.code}) " +
                            "set to ${pending.newValue}.",
                    )
            }
        }
    }

    fun dismissPendingAction() {
        state = state.copy(pendingConfirmation = null)
    }

    fun simulateCatVisit(
        weightGrams: Int,
        durationSec: Int,
    ) {
        val lbsHundredths = (weightGrams * 0.22046226).roundToInt()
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
                sourceLabel = "LOCAL_PUSH",
            )
        updateDp(6, weightGrams.toString())
        updateDp(129, lbsHundredths.toString())
        updateDp(8, durationSec.toString())
        updateDp(7, (state.dpInt(7) + 1).toString())
        updateDp(123, (state.dpInt(123) + 1).toString())
        state =
            state.copy(
                visits = listOf(newVisit) + state.visits,
                statusBanner = "Simulated exit: ${formatWeightKg(weightGrams)} kg " +
                    "(${source.label}).",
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
                statusBanner = "Visit reassigned to $catName.",
            )
    }

    fun addCat(
        name: String,
        minWeightGrams: Int,
        maxWeightGrams: Int,
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        val low = minOf(minWeightGrams, maxWeightGrams).coerceAtLeast(500)
        val high = maxOf(minWeightGrams, maxWeightGrams).coerceAtLeast(low + 100)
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
                    "LAN OK: ${state.settings.localIp}:6668 responded in 42 ms (mock)"
                TransportMode.CLOUD ->
                    "Cloud OK: openapi.tuyaus.com shadow read in 210 ms (mock)"
                TransportMode.OFFLINE ->
                    "Offline: switch to LOCAL or CLOUD to test connectivity."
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
                val header = "id,cat,assignment,weight_g,duration_s,time,source"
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
    ) {
        state =
            state.copy(
                dps =
                    state.dps.map { entry ->
                        if (entry.id == dpId) entry.copy(value = newValue) else entry
                    },
            )
    }
}

fun formatWeightKg(grams: Int): String =
    String.format(Locale.US, "%.2f", grams / 1000.0)

fun formatHundredthsLbs(hundredths: Int): String =
    String.format(Locale.US, "%.2f", hundredths / 100.0)
