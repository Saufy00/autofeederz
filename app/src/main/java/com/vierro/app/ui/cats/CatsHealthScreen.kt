package com.vierro.app.ui.cats

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vierro.app.ui.components.FeatureHelp
import com.vierro.app.ui.components.SectionHeaderWithInfo
import com.vierro.app.ui.mock.AssignmentSource
import com.vierro.app.ui.mock.CatProfile
import com.vierro.app.ui.mock.ExportFormat
import com.vierro.app.ui.mock.HealthAlert
import com.vierro.app.ui.mock.LitterVisit
import com.vierro.app.ui.mock.VierroMockController
import com.vierro.app.ui.mock.computeCatAnalytics
import com.vierro.app.ui.mock.formatWeightKg
import com.vierro.app.ui.theme.LocalVierroStatusColors
import com.vierro.app.ui.theme.monoTabularTextStyle
import com.vierro.app.ui.theme.tabularTextStyle

private val CatProfilesHelp =
    FeatureHelp(
        title = "Cat Profiles & Weight Ranges",
        whatItDoes = "Uses each cat's typical weight range to identify who used the box.",
        howToUse =
            "Tap Add Cat to set a name and min/max weight. If two cats share a weight " +
                "range, any visit in that overlap is marked Needs check.",
    )

private val VisitHistoryHelp =
    FeatureHelp(
        title = "Visit History & Trends",
        whatItDoes =
            "Logs visit times, weights, and durations to help you spot changes in routine.",
        howToUse =
            "Tap any visit row to confirm or change which cat visited, or export your log " +
                "for vet visits.",
    )

@Composable
fun CatsHealthScreen(
    controller: VierroMockController,
    modifier: Modifier = Modifier,
) {
    val state = controller.state
    var selectedCatId by remember { mutableStateOf<String?>(null) }
    var reassignTarget by remember { mutableStateOf<LitterVisit?>(null) }
    var showAddCatDialog by remember { mutableStateOf(false) }
    var exportPreview by remember { mutableStateOf<Pair<ExportFormat, String>?>(null) }

    val filteredVisits =
        if (selectedCatId == null) {
            state.visits
        } else {
            state.visits.filter { it.catId == selectedCatId }
        }
    val catNames = state.cats.associate { it.id to it.name }
    val analytics = computeCatAnalytics(state.visits, state.cats, selectedCatId)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            CatFilterHeader(
                cats = state.cats,
                selectedCatId = selectedCatId,
                onSelectCat = { selectedCatId = it },
                onAddCatClick = { showAddCatDialog = true },
            )
        }
        item {
            CatAnalysisSection(summary = analytics)
        }
        items(state.alerts, key = { it.id }) { alert ->
            InformationalAlertBanner(alert = alert)
        }
        item {
            CatSummarySection(cats = state.cats, visits = state.visits)
        }
        item {
            SectionHeaderWithInfo(title = "Visit History", help = VisitHistoryHelp)
        }
        item {
            ExportRow(
                onCsvClick = {
                    val csv = controller.buildExportPreview(ExportFormat.CSV)
                    exportPreview = ExportFormat.CSV to csv
                },
                onJsonClick = {
                    val json = controller.buildExportPreview(ExportFormat.JSON)
                    exportPreview = ExportFormat.JSON to json
                },
            )
        }
        items(filteredVisits, key = { it.id }) { visit ->
            VisitLogRow(
                visit = visit,
                catName = visit.catId?.let { catNames[it] },
                onClick = { reassignTarget = visit },
            )
        }
    }

    CatsHealthDialogs(
        controller = controller,
        cats = state.cats,
        bundle =
            CatsDialogBundle(
                reassignTarget = reassignTarget,
                showAddCatDialog = showAddCatDialog,
                exportPreview = exportPreview,
                onClearReassign = { reassignTarget = null },
                onCloseAddCat = { showAddCatDialog = false },
                onCloseExport = { exportPreview = null },
            ),
    )
}

private data class CatsDialogBundle(
    val reassignTarget: LitterVisit?,
    val showAddCatDialog: Boolean,
    val exportPreview: Pair<ExportFormat, String>?,
    val onClearReassign: () -> Unit,
    val onCloseAddCat: () -> Unit,
    val onCloseExport: () -> Unit,
)

@Composable
private fun CatsHealthDialogs(
    controller: VierroMockController,
    cats: List<CatProfile>,
    bundle: CatsDialogBundle,
) {
    bundle.reassignTarget?.let { target ->
        ReassignVisitDialog(
            visit = target,
            cats = cats,
            onDismiss = bundle.onClearReassign,
            onAssign = { catId ->
                controller.reassignVisit(target.id, catId)
                bundle.onClearReassign()
            },
        )
    }
    if (bundle.showAddCatDialog) {
        AddCatDialog(
            onDismiss = bundle.onCloseAddCat,
            onAdd = { name, minG, maxG ->
                controller.addCat(name, minG, maxG)
                bundle.onCloseAddCat()
            },
        )
    }
    bundle.exportPreview?.let { (format, payload) ->
        ExportPreviewDialog(
            format = format,
            payload = payload,
            onDismiss = bundle.onCloseExport,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CatFilterHeader(
    cats: List<CatProfile>,
    selectedCatId: String?,
    onSelectCat: (String?) -> Unit,
    onAddCatClick: () -> Unit,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        FilterChip(
            selected = selectedCatId == null,
            onClick = { onSelectCat(null) },
            label = { Text("All Cats") },
        )
        cats.forEach { cat ->
            FilterChip(
                selected = selectedCatId == cat.id,
                onClick = { onSelectCat(cat.id) },
                label = { Text(cat.name) },
            )
        }
        OutlinedButton(onClick = onAddCatClick) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Add Cat")
        }
    }
}

@Composable
private fun InformationalAlertBanner(alert: HealthAlert) {
    val statusColors = LocalVierroStatusColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = statusColors.warningContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = statusColors.onWarningContainer,
                modifier = Modifier.size(20.dp),
            )
            Column {
                Text(
                    text = "${alert.catName}: ${alert.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = statusColors.onWarningContainer,
                )
                Text(
                    text = alert.detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = statusColors.onWarningContainer,
                )
            }
        }
    }
}

@Composable
private fun CatSummarySection(
    cats: List<CatProfile>,
    visits: List<LitterVisit>,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            SectionHeaderWithInfo(
                title = "Cat Profiles & Weight Ranges",
                help = CatProfilesHelp,
            )
            Spacer(modifier = Modifier.height(6.dp))
            cats.forEachIndexed { index, cat ->
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
                val catVisits = visits.filter { it.catId == cat.id }
                val minKg = formatWeightKg(cat.minWeightGrams)
                val maxKg = formatWeightKg(cat.maxWeightGrams)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text(cat.name, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            text = "Range $minKg-$maxKg kg",
                            style = tabularTextStyle(MaterialTheme.typography.labelMedium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = "${catVisits.size} visits",
                        style = tabularTextStyle(MaterialTheme.typography.bodyMedium),
                    )
                }
            }
        }
    }
}

@Composable
private fun ExportRow(
    onCsvClick: () -> Unit,
    onJsonClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = onCsvClick,
            modifier = Modifier.weight(1f),
        ) {
            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Export CSV")
        }
        OutlinedButton(
            onClick = onJsonClick,
            modifier = Modifier.weight(1f),
        ) {
            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Export JSON")
        }
    }
}

@Composable
private fun VisitLogRow(
    visit: LitterVisit,
    catName: String?,
    onClick: () -> Unit,
) {
    val isAmbiguous = visit.assignmentSource == AssignmentSource.AMBIGUOUS
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = catName ?: "Which cat visited? Tap to choose",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "${visit.timestampLabel} · ${visit.durationSec}s · ${visit.sourceLabel}",
                    style = tabularTextStyle(MaterialTheme.typography.labelMedium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${formatWeightKg(visit.weightGrams)} kg",
                    style = tabularTextStyle(MaterialTheme.typography.titleMedium),
                )
                Text(
                    text = visit.assignmentSource.label,
                    style = MaterialTheme.typography.labelMedium,
                    color =
                        if (isAmbiguous) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                )
            }
        }
    }
}

@Composable
private fun ReassignVisitDialog(
    visit: LitterVisit,
    cats: List<CatProfile>,
    onDismiss: () -> Unit,
    onAssign: (String) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Who visited? (${formatWeightKg(visit.weightGrams)} kg)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select which cat used the litter box at ${visit.timestampLabel}:")
                cats.forEach { cat ->
                    OutlinedButton(
                        onClick = { onAssign(cat.id) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(cat.name)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}

@Composable
private fun AddCatDialog(
    onDismiss: () -> Unit,
    onAdd: (String, Int, Int) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var minKg by remember { mutableStateOf("3.5") }
    var maxKg by remember { mutableStateOf("4.8") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Cat Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Cat Name") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = minKg,
                    onValueChange = { minKg = it },
                    label = { Text("Min Weight (kg)") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = maxKg,
                    onValueChange = { maxKg = it },
                    label = { Text("Max Weight (kg)") },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val minG = ((minKg.toDoubleOrNull() ?: 3.5) * 1000).toInt()
                    val maxG = ((maxKg.toDoubleOrNull() ?: 4.8) * 1000).toInt()
                    onAdd(name, minG, maxG)
                },
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}

@Composable
private fun ExportPreviewDialog(
    format: ExportFormat,
    payload: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${format.name} Export Preview") },
        text = {
            Text(
                text = payload,
                style = monoTabularTextStyle(MaterialTheme.typography.labelMedium),
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}
