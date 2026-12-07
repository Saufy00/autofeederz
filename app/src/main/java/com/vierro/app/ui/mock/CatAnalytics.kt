package com.vierro.app.ui.mock

import kotlin.math.abs
import kotlin.math.roundToInt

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

fun computeCatAnalytics(
    visits: List<LitterVisit>,
    cats: List<CatProfile>,
    selectedCatId: String?,
): CatAnalyticsSummary {
    val scopeLabel =
        selectedCatId?.let { id -> cats.firstOrNull { it.id == id }?.name } ?: "All Cats"
    val scoped =
        if (selectedCatId == null) visits else visits.filter { it.catId == selectedCatId }
    val recent = scoped.filter { it.daysAgo in 0..6 }
    val total = recent.size
    val avgVisits = total / 7f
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
            scopeLabel = scopeLabel,
            recent = recent,
            avgVisits = avgVisits,
            weightDeltaGrams = delta,
            timeBuckets = timeBuckets,
            selectedCatId = selectedCatId,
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
    (6 downTo 0).map { offset ->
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
            "Morning" to (6..11),
            "Afternoon" to (12..17),
            "Evening" to (18..23),
            "Overnight" to (0..5),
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

private fun buildInsights(
    scopeLabel: String,
    recent: List<LitterVisit>,
    avgVisits: Float,
    weightDeltaGrams: Int?,
    timeBuckets: List<TimeBucketStat>,
    selectedCatId: String?,
): List<AnalysisInsight> {
    if (recent.isEmpty()) {
        return listOf(
            AnalysisInsight(
                title = "No visits in the last 7 days",
                detail = "New visits will appear here once $scopeLabel uses the litter box.",
                isNotice = false,
            ),
        )
    }
    val list = mutableListOf<AnalysisInsight>()
    val todayCount = recent.count { it.daysAgo == 0 }
    if (todayCount >= 3 && todayCount > (avgVisits * 1.6f).roundToInt().coerceAtLeast(1)) {
        list.add(
            AnalysisInsight(
                title = "Busier day than usual",
                detail = "$scopeLabel has $todayCount visits today vs. " +
                    "${String.format(java.util.Locale.US, "%.1f", avgVisits)} daily average.",
                isNotice = true,
            ),
        )
    }
    if (weightDeltaGrams != null) {
        val absG = abs(weightDeltaGrams)
        val sign = if (weightDeltaGrams >= 0) "+" else "-"
        val detail =
            if (absG < 100) {
                "Steady within ${absG}g over the last 7 days."
            } else {
                "Shifted $sign${formatWeightKg(absG)} kg over the last 7 days."
            }
        list.add(AnalysisInsight("Weight trend", detail, absG >= 250))
    }
    val peak = timeBuckets.maxByOrNull { it.count }
    if (peak != null && peak.count > 0) {
        list.add(
            AnalysisInsight(
                title = "Most active window",
                detail = "${peak.label} (${peak.count} of ${recent.size} visits).",
                isNotice = false,
            ),
        )
    }
    if (selectedCatId == null) {
        val needsCheck = recent.count { it.assignmentSource == AssignmentSource.AMBIGUOUS }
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
