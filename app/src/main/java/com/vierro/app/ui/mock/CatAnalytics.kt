package com.vierro.app.ui.mock

import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private const val DAYS_IN_WEEK = 7
private const val MAX_DAY_OFFSET = 6
private const val OVERNIGHT_END = 5
private const val MORNING_START = 6
private const val MORNING_END = 11
private const val AFTERNOON_START = 12
private const val AFTERNOON_END = 17
private const val EVENING_START = 18
private const val EVENING_END = 23
private const val BUSY_DAY_MIN_VISITS = 3
private const val BUSY_DAY_MULTIPLIER = 1.6f
private const val STEADY_WEIGHT_G = 100
private const val NOTICE_WEIGHT_G = 250

data class DayCountPoint(
    val dayLabel: String,
    val count: Int,
)

data class WeightPoint(
    val dayLabel: String,
    val weightGrams: Int,
)

data class TimeBucketStat(
    val label: String,
    val count: Int,
    val share: Float,
)

data class AnalysisInsight(
    val title: String,
    val detail: String,
    val isNotice: Boolean,
)

data class CatAnalyticsSummary(
    val scopeLabel: String,
    val totalVisits7d: Int,
    val avgVisitsPerDay: Float,
    val avgWeightGrams: Int,
    val weightDeltaGrams: Int?,
    val avgDurationSec: Int,
    val lastVisitLabel: String,
    val dailyCounts: List<DayCountPoint>,
    val weightTrend: List<WeightPoint>,
    val timeBuckets: List<TimeBucketStat>,
    val insights: List<AnalysisInsight>,
)

private data class InsightInput(
    val scopeLabel: String,
    val recent: List<LitterVisit>,
    val avgVisits: Float,
    val weightDeltaGrams: Int?,
    val timeBuckets: List<TimeBucketStat>,
    val selectedCatId: String?,
)

fun computeCatAnalytics(
    visits: List<LitterVisit>,
    cats: List<CatProfile>,
    selectedCatId: String?,
): CatAnalyticsSummary {
    val scopeLabel =
        selectedCatId?.let { id -> cats.firstOrNull { it.id == id }?.name } ?: "All Cats"
    val scoped =
        if (selectedCatId == null) visits else visits.filter { it.catId == selectedCatId }
    val recent = scoped.filter { it.daysAgo in 0..MAX_DAY_OFFSET }
    val total = recent.size
    val avgVisits = total.toFloat() / DAYS_IN_WEEK
    val avgWeight = if (recent.isEmpty()) 0 else recent.sumOf { it.weightGrams } / total
    val avgDuration = if (recent.isEmpty()) 0 else recent.sumOf { it.durationSec } / total
    val lastLabel = recent.firstOrNull()?.timestampLabel ?: "No visits yet"
    val dailyCounts = buildDailyCounts(recent)
    val weightTrend =
        if (selectedCatId != null) buildWeightTrend(recent) else emptyList()
    val delta =
        if (weightTrend.size >= 2) {
            weightTrend.last().weightGrams - weightTrend.first().weightGrams
        } else {
            null
        }
    val timeBuckets = buildTimeBuckets(recent)
    val insights =
        buildInsights(
            InsightInput(
                scopeLabel = scopeLabel,
                recent = recent,
                avgVisits = avgVisits,
                weightDeltaGrams = delta,
                timeBuckets = timeBuckets,
                selectedCatId = selectedCatId,
            ),
        )
    return CatAnalyticsSummary(
        scopeLabel = scopeLabel,
        totalVisits7d = total,
        avgVisitsPerDay = avgVisits,
        avgWeightGrams = avgWeight,
        weightDeltaGrams = delta,
        avgDurationSec = avgDuration,
        lastVisitLabel = lastLabel,
        dailyCounts = dailyCounts,
        weightTrend = weightTrend,
        timeBuckets = timeBuckets,
        insights = insights,
    )
}

private fun buildDailyCounts(recent: List<LitterVisit>): List<DayCountPoint> =
    (MAX_DAY_OFFSET downTo 0).map { offset ->
        val label = if (offset == 0) "Today" else "${offset}d"
        DayCountPoint(
            dayLabel = label,
            count = recent.count { it.daysAgo == offset },
        )
    }

private fun buildWeightTrend(recent: List<LitterVisit>): List<WeightPoint> =
    recent
        .sortedWith(compareByDescending<LitterVisit> { it.daysAgo }.thenBy { it.hourOfDay })
        .map { visit ->
            val label = if (visit.daysAgo == 0) "Today" else "${visit.daysAgo}d"
            WeightPoint(dayLabel = label, weightGrams = visit.weightGrams)
        }

private fun buildTimeBuckets(recent: List<LitterVisit>): List<TimeBucketStat> {
    val total = recent.size.coerceAtLeast(1)
    val ranges =
        listOf(
            "Morning" to (MORNING_START..MORNING_END),
            "Afternoon" to (AFTERNOON_START..AFTERNOON_END),
            "Evening" to (EVENING_START..EVENING_END),
            "Overnight" to (0..OVERNIGHT_END),
        )
    return ranges.map { (label, hours) ->
        val count = recent.count { it.hourOfDay in hours }
        TimeBucketStat(
            label = label,
            count = count,
            share = if (recent.isEmpty()) 0f else count.toFloat() / total.toFloat(),
        )
    }
}

private fun buildInsights(input: InsightInput): List<AnalysisInsight> {
    if (input.recent.isEmpty()) {
        return listOf(
            AnalysisInsight(
                title = "No visits in the last 7 days",
                detail = "New visits will appear here once ${input.scopeLabel} uses the box.",
                isNotice = false,
            ),
        )
    }
    val list = mutableListOf<AnalysisInsight>()
    val todayCount = input.recent.count { it.daysAgo == 0 }
    val busyThreshold = (input.avgVisits * BUSY_DAY_MULTIPLIER).roundToInt().coerceAtLeast(1)
    if (todayCount >= BUSY_DAY_MIN_VISITS && todayCount > busyThreshold) {
        val avgText = String.format(Locale.US, "%.1f", input.avgVisits)
        list.add(
            AnalysisInsight(
                title = "Busier day than usual",
                detail =
                    "${input.scopeLabel} has $todayCount visits today vs. " +
                        "$avgText daily average.",
                isNotice = true,
            ),
        )
    }
    input.weightDeltaGrams?.let { delta ->
        val absG = abs(delta)
        val sign = if (delta >= 0) "+" else "-"
        val detail =
            if (absG < STEADY_WEIGHT_G) {
                "Steady within ${absG}g over the last 7 days."
            } else {
                "Shifted $sign${formatWeightKg(absG)} kg over the last 7 days."
            }
        list.add(AnalysisInsight("Weight trend", detail, absG >= NOTICE_WEIGHT_G))
    }
    val peak = input.timeBuckets.maxByOrNull { it.count }
    if (peak != null && peak.count > 0) {
        list.add(
            AnalysisInsight(
                title = "Most active window",
                detail = "${peak.label} (${peak.count} of ${input.recent.size} visits).",
                isNotice = false,
            ),
        )
    }
    if (input.selectedCatId == null) {
        val needsCheck = input.recent.count { it.assignmentSource == AssignmentSource.AMBIGUOUS }
        if (needsCheck > 0) {
            list.add(
                AnalysisInsight(
                    title = "$needsCheck visit needs confirmation",
                    detail = "Tap any Needs check row below to assign it to the right cat.",
                    isNotice = true,
                ),
            )
        }
    }
    return list
}
