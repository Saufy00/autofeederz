package com.vierro.app.ui.cats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.vierro.app.ui.components.FeatureHelp
import com.vierro.app.ui.components.SectionHeaderWithInfo
import com.vierro.app.ui.mock.AnalysisInsight
import com.vierro.app.ui.mock.CatAnalyticsSummary
import com.vierro.app.ui.mock.DayCountPoint
import com.vierro.app.ui.mock.TimeBucketStat
import com.vierro.app.ui.mock.WeightPoint
import com.vierro.app.ui.mock.formatWeightKg
import com.vierro.app.ui.theme.tabularTextStyle
import java.util.Locale

private const val BAR_WIDTH_RATIO = 0.52f
private const val MIN_WEIGHT_SPAN_G = 100
private const val BUCKET_LABEL_WEIGHT = 0.32f
private const val BUCKET_BAR_WEIGHT = 0.54f
private const val BUCKET_COUNT_WEIGHT = 0.14f

private val AnalysisHelp =
    FeatureHelp(
        title = "Health & Activity Analysis",
        whatItDoes =
            "Summarizes 7-day visit frequency, weight stability, average duration, and " +
                "most active hours.",
        howToUse =
            "Tap a cat chip above to view that cat's personal weight trend. Trends are " +
                "informational only, not a veterinary diagnosis.",
    )

@Composable
fun CatAnalysisSection(
    summary: CatAnalyticsSummary,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SectionHeaderWithInfo(
                title = "Health & Activity Analysis · ${summary.scopeLabel}",
                help = AnalysisHelp,
            )
            AnalysisKpiRow(summary = summary)
            DailyVisitsBarChart(points = summary.dailyCounts)
            if (summary.weightTrend.size >= 2) {
                WeightTrendChart(points = summary.weightTrend)
            }
            TimeOfDayRhythmSection(buckets = summary.timeBuckets)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            InsightsList(insights = summary.insights)
            Text(
                text = "Informational trend summary only — not a veterinary diagnosis.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AnalysisKpiRow(summary: CatAnalyticsSummary) {
    val avgWeightText =
        if (summary.avgWeightGrams > 0) "${formatWeightKg(summary.avgWeightGrams)} kg" else "--"
    val avgVisitsText = String.format(Locale.US, "%.1f", summary.avgVisitsPerDay)
    val deltaText =
        summary.weightDeltaGrams?.let { d ->
            val sign = if (d >= 0) "+" else ""
            "$sign${d}g (7d)"
        } ?: "Last: ${summary.lastVisitLabel}"

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            AnalysisStat("Avg Weight", avgWeightText, deltaText, Modifier.weight(1f))
            AnalysisStat("Visits / Day", avgVisitsText, "7-day average", Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            AnalysisStat(
                label = "Avg Duration",
                value = "${summary.avgDurationSec}s",
                sub = "per visit",
                modifier = Modifier.weight(1f),
            )
            AnalysisStat(
                label = "7-Day Total",
                value = "${summary.totalVisits7d}",
                sub = "logged visits",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun AnalysisStat(
    label: String,
    value: String,
    sub: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = tabularTextStyle(MaterialTheme.typography.titleLarge),
        )
        Text(
            text = sub,
            style = tabularTextStyle(MaterialTheme.typography.labelMedium),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DailyVisitsBarChart(points: List<DayCountPoint>) {
    val barColor = MaterialTheme.colorScheme.primary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val maxCount = (points.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Daily Visits (Last 7 Days)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Canvas(
            modifier = Modifier.fillMaxWidth().height(76.dp),
        ) {
            val count = points.size.coerceAtLeast(1)
            val slotWidth = size.width / count
            val barWidth = (slotWidth * BAR_WIDTH_RATIO).coerceAtMost(28.dp.toPx())
            val radius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            points.forEachIndexed { idx, pt ->
                val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, size.height),
                    cornerRadius = radius,
                )
                val barHeight =
                    if (pt.count == 0) 0f else (pt.count.toFloat() / maxCount) * size.height
                if (barHeight > 0f) {
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, size.height - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = radius,
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            points.forEach { pt ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${pt.count}",
                        style = tabularTextStyle(MaterialTheme.typography.labelMedium),
                    )
                    Text(
                        text = pt.dayLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun WeightTrendChart(points: List<WeightPoint>) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val minG = points.minOf { it.weightGrams }
    val maxG = points.maxOf { it.weightGrams }
    val span = (maxG - minG).coerceAtLeast(MIN_WEIGHT_SPAN_G)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Weight Trend",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "${formatWeightKg(minG)}–${formatWeightKg(maxG)} kg",
                style = tabularTextStyle(MaterialTheme.typography.labelMedium),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Canvas(modifier = Modifier.fillMaxWidth().height(72.dp)) {
            drawLine(gridColor, Offset(0f, size.height), Offset(size.width, size.height))
            val padY = 8.dp.toPx()
            val usableH = (size.height - padY * 2).coerceAtLeast(1f)
            val stepX = size.width / (points.size - 1).coerceAtLeast(1)
            val path = Path()
            val coords =
                points.mapIndexed { idx, pt ->
                    val x = idx * stepX
                    val norm = (pt.weightGrams - minG).toFloat() / span.toFloat()
                    val y = size.height - padY - norm * usableH
                    Offset(x, y)
                }
            coords.forEachIndexed { idx, offset ->
                if (idx == 0) path.moveTo(offset.x, offset.y) else path.lineTo(offset.x, offset.y)
            }
            drawPath(
                path = path,
                color = lineColor,
                style =
                    Stroke(
                        width = 2.5.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
            )
            coords.forEach { offset ->
                drawCircle(color = lineColor, radius = 4.dp.toPx(), center = offset)
            }
        }
    }
}

@Composable
private fun TimeOfDayRhythmSection(buckets: List<TimeBucketStat>) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Active Time of Day",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        buckets.forEach { bucket ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = bucket.label,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.weight(BUCKET_LABEL_WEIGHT),
                )
                LinearProgressIndicator(
                    progress = { bucket.share },
                    modifier = Modifier.weight(BUCKET_BAR_WEIGHT).height(6.dp),
                )
                Text(
                    text = "${bucket.count}",
                    style = tabularTextStyle(MaterialTheme.typography.labelMedium),
                    modifier = Modifier.weight(BUCKET_COUNT_WEIGHT),
                )
            }
        }
    }
}

@Composable
private fun InsightsList(insights: List<AnalysisInsight>) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Key Takeaways",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        insights.forEach { item ->
            val titleColor =
                if (item.isNotice) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            Column {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = titleColor,
                )
                Text(
                    text = item.detail,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
        }
    }
}
