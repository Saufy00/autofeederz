package com.vierro.app.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vierro.app.ui.mock.AssignmentSource
import com.vierro.app.ui.mock.CatProfile
import com.vierro.app.ui.mock.FeederStub
import com.vierro.app.ui.mock.LitterVisit
import com.vierro.app.ui.mock.VierroMockController
import com.vierro.app.ui.mock.VierroMockUiState
import com.vierro.app.ui.mock.formatHundredthsLbs
import com.vierro.app.ui.mock.formatWeightKg
import com.vierro.app.ui.theme.LocalVierroStatusColors
import com.vierro.app.ui.theme.tabularTextStyle

@Composable
fun DashboardScreen(
    controller: VierroMockController,
    onOpenCats: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = controller.state
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            AdeliyoPrimaryCard(
                state = state,
                onCleanClick = { controller.toggleBooleanDp(101) },
                onDeodorizeClick = { controller.toggleBooleanDp(120) },
                onSimulateVisit = { controller.simulateCatVisit(4420, 21) },
            )
        }
        item {
            RecentVisitsSection(
                visits = state.visits.take(2),
                cats = state.cats,
                onViewAll = onOpenCats,
            )
        }
        item {
            AutoFeederSlotCard(stub = state.feederStub)
        }
    }
}

@Composable
private fun AdeliyoPrimaryCard(
    state: VierroMockUiState,
    onCleanClick: () -> Unit,
    onDeodorizeClick: () -> Unit,
    onSimulateVisit: () -> Unit,
) {
    val isCleaning = state.dpBool(101)
    val isDeodorizing = state.dpBool(120)
    val isBinFull = state.dpBool(103) || state.dpBool(119)
    val faults = state.faultFlags
    val statusText =
        when {
            isCleaning -> "Cleaning in progress"
            isDeodorizing -> "Deodorizing"
            else -> "Idle · Ready"
        }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Adeliyo Litter Box",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val statusLabel =
                    when {
                        isBinFull -> "Bin Full"
                        faults.isHealthy -> "Healthy"
                        else -> "Fault"
                    }
                HealthStatusChip(
                    isHealthy = faults.isHealthy && !isBinFull,
                    label = statusLabel,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            TelemetryMetricRow(state = state)
            Spacer(modifier = Modifier.height(16.dp))
            ActionButtonRow(
                isCleaning = isCleaning,
                isDeodorizing = isDeodorizing,
                onCleanClick = onCleanClick,
                onDeodorizeClick = onDeodorizeClick,
            )
            Spacer(modifier = Modifier.height(10.dp))
            SimulateVisitButton(onClick = onSimulateVisit)
        }
    }
}

@Composable
private fun SimulateVisitButton(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Icon(
            imageVector = Icons.Outlined.Refresh,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text("Simulate Cat Visit (4.42 kg)")
    }
}

@Composable
private fun HealthStatusChip(
    isHealthy: Boolean,
    label: String,
) {
    val statusColors = LocalVierroStatusColors.current
    val bg =
        if (isHealthy) statusColors.localBadge else MaterialTheme.colorScheme.errorContainer
    val fg =
        if (isHealthy) statusColors.onLocalBadge else MaterialTheme.colorScheme.onErrorContainer
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = if (isHealthy) Icons.Outlined.CheckCircle else Icons.Outlined.Warning,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
            )
        }
    }
}

@Composable
private fun TelemetryMetricRow(state: VierroMockUiState) {
    val weightKg = formatWeightKg(state.dpInt(6))
    val weightLb = formatHundredthsLbs(state.dpInt(129))
    val visitsToday = state.dpInt(7)
    val lastDuration = state.dpInt(8)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        MetricCell(
            label = "Last Weight",
            value = "$weightKg kg",
            subValue = "$weightLb lb",
        )
        MetricCell(
            label = "Visits Today",
            value = "$visitsToday",
            subValue = "DP 7",
        )
        MetricCell(
            label = "Duration",
            value = "${lastDuration}s",
            subValue = "DP 8",
        )
    }
}

@Composable
private fun MetricCell(
    label: String,
    value: String,
    subValue: String,
) {
    Column {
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
            text = subValue,
            style = tabularTextStyle(MaterialTheme.typography.labelMedium),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ActionButtonRow(
    isCleaning: Boolean,
    isDeodorizing: Boolean,
    onCleanClick: () -> Unit,
    onDeodorizeClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Button(
            onClick = onCleanClick,
            modifier = Modifier.weight(1f),
        ) {
            Icon(
                imageVector = Icons.Outlined.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isCleaning) "Finish Clean" else "Clean Now")
        }
        FilledTonalButton(
            onClick = onDeodorizeClick,
            modifier = Modifier.weight(1f),
        ) {
            Text(if (isDeodorizing) "Stop Deodorize" else "Deodorize")
        }
    }
}

@Composable
private fun RecentVisitsSection(
    visits: List<LitterVisit>,
    cats: List<CatProfile>,
    onViewAll: () -> Unit,
) {
    val catNames = cats.associate { it.id to it.name }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Recent Visits",
                    style = MaterialTheme.typography.titleMedium,
                )
                OutlinedButton(onClick = onViewAll) {
                    Text("All Visits")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            visits.forEachIndexed { index, visit ->
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
                val catLabel = visit.catId?.let { catNames[it] } ?: "Unassigned (Ambiguous)"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(
                            text = catLabel,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            text = "${visit.timestampLabel} · ${visit.sourceLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${formatWeightKg(visit.weightGrams)} kg",
                            style = tabularTextStyle(MaterialTheme.typography.bodyMedium),
                        )
                        val tagColor =
                            if (visit.assignmentSource == AssignmentSource.AMBIGUOUS) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        Text(
                            text = visit.assignmentSource.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = tagColor,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AutoFeederSlotCard(stub: FeederStub) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stub.name,
                    style = MaterialTheme.typography.titleMedium,
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface,
                ) {
                    Text(
                        text = stub.statusLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stub.summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
