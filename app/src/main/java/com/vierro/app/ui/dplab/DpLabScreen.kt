package com.vierro.app.ui.dplab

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.vierro.app.ui.components.FeatureHelp
import com.vierro.app.ui.components.SectionHeaderWithInfo
import com.vierro.app.ui.mock.AdeliyoDp
import com.vierro.app.ui.mock.DpActivityEvent
import com.vierro.app.ui.mock.DpEntry
import com.vierro.app.ui.mock.DpEvidence
import com.vierro.app.ui.mock.DpType
import com.vierro.app.ui.mock.VierroMockController
import com.vierro.app.ui.mock.VierroMockUiState
import com.vierro.app.ui.mock.decodeBase64ToHex
import com.vierro.app.ui.mock.decodeFaultBitmask
import com.vierro.app.ui.theme.LocalVierroStatusColors
import com.vierro.app.ui.theme.monoTabularTextStyle
import com.vierro.app.ui.theme.tabularTextStyle

private const val MAX_VISIBLE_TRAFFIC = 5

private enum class DpFilterMode(val label: String) {
    ALL("All"),
    LIVE_LAN("Live LAN"),
    LAN_QUERY("LAN Query"),
    CLOUD("Cloud"),
    MODIFIED("Modified"),
    RAW_OEM("Raw / OEM"),
}

private val DpLabHelp =
    FeatureHelp(
        title = "DP Lab Workbench",
        whatItDoes =
            "Inspects all 35 raw Tuya v3.3 Data Points, live frame activity, Base64 hex " +
                "payloads, and DP 22 fault bitmasks.",
        howToUse =
            "Filter by evidence or Modified status, inspect live PUSH/WRITE traffic, or " +
                "tap Edit on any DP to test a typed write with confirmation.",
    )

@Composable
fun DpLabScreen(
    controller: VierroMockController,
    modifier: Modifier = Modifier,
) {
    val state = controller.state
    var query by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf(DpFilterMode.ALL) }
    var showLog by remember { mutableStateOf(true) }
    var showSnapshot by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<DpEntry?>(null) }

    val filtered =
        filterDpEntries(
            dps = state.dps,
            modifiedIds = state.modifiedDpIds,
            filterMode = filterMode,
            query = query,
        )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            WorkbenchSummaryCard(
                state = state,
                onSnapshotClick = { showSnapshot = true },
                onResetClick = controller::resetModifiedDps,
            )
        }
        item {
            ActivityLogCard(
                events = state.dpActivityLog,
                expanded = showLog,
                onToggle = { showLog = !showLog },
            )
        }
        item {
            DpLabFilterBar(
                query = query,
                onQueryChange = { query = it },
                filterMode = filterMode,
                onSelectFilter = { filterMode = it },
            )
        }
        items(filtered, key = { it.id }) { dp ->
            DpEntryRow(
                dp = dp,
                isModified = dp.id in state.modifiedDpIds,
                onEditClick = { editTarget = dp },
            )
        }
    }

    DpLabDialogs(
        controller = controller,
        editTarget = editTarget,
        showSnapshot = showSnapshot,
        onClearEdit = { editTarget = null },
        onCloseSnapshot = { showSnapshot = false },
    )
}

@Composable
private fun DpLabDialogs(
    controller: VierroMockController,
    editTarget: DpEntry?,
    showSnapshot: Boolean,
    onClearEdit: () -> Unit,
    onCloseSnapshot: () -> Unit,
) {
    editTarget?.let { target ->
        TypedDpWriteDialog(
            dp = target,
            onDismiss = onClearEdit,
            onRequestWrite = { newValue ->
                controller.requestRawDpWrite(target.id, newValue)
                onClearEdit()
            },
        )
    }
    if (showSnapshot) {
        SnapshotJsonDialog(
            json = controller.buildDpSnapshotJson(),
            onDismiss = onCloseSnapshot,
        )
    }
}

private fun filterDpEntries(
    dps: List<DpEntry>,
    modifiedIds: Set<Int>,
    filterMode: DpFilterMode,
    query: String,
): List<DpEntry> {
    val q = query.trim().lowercase()
    return dps.filter { dp ->
        val matchesMode =
            when (filterMode) {
                DpFilterMode.ALL -> true
                DpFilterMode.LIVE_LAN -> dp.evidence == DpEvidence.LIVE_VERIFIED
                DpFilterMode.LAN_QUERY -> dp.evidence == DpEvidence.OBSERVED_LAN
                DpFilterMode.CLOUD -> dp.evidence == DpEvidence.OBSERVED_CLOUD
                DpFilterMode.MODIFIED -> dp.id in modifiedIds
                DpFilterMode.RAW_OEM -> dp.type == DpType.RAW || dp.cautionOem
            }
        val matchesQuery =
            q.isEmpty() ||
                dp.id.toString().contains(q) ||
                dp.code.lowercase().contains(q) ||
                dp.notes.lowercase().contains(q)
        matchesMode && matchesQuery
    }
}

@Composable
private fun WorkbenchSummaryCard(
    state: VierroMockUiState,
    onSnapshotClick: () -> Unit,
    onResetClick: () -> Unit,
) {
    val liveCount = state.dps.count { it.evidence == DpEvidence.LIVE_VERIFIED }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            SectionHeaderWithInfo(title = "DP Lab Workbench", help = DpLabHelp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                WorkbenchStat("Total DPs", "${state.dps.size}")
                WorkbenchStat("Live LAN", "$liveCount")
                WorkbenchStat("Modified", "${state.modifiedDpIds.size}")
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(onClick = onSnapshotClick, modifier = Modifier.weight(1f)) {
                    Text("Snapshot JSON")
                }
                OutlinedButton(
                    onClick = onResetClick,
                    enabled = state.modifiedDpIds.isNotEmpty(),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Reset Modified")
                }
            }
        }
    }
}

@Composable
private fun WorkbenchStat(
    label: String,
    value: String,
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
    }
}

@Composable
private fun ActivityLogCard(
    events: List<DpActivityEvent>,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Live DP Traffic (${events.size})",
                    style = MaterialTheme.typography.titleMedium,
                )
                TextButton(onClick = onToggle) {
                    Text(if (expanded) "Hide" else "Show")
                }
            }
            if (expanded) {
                events.take(MAX_VISIBLE_TRAFFIC).forEachIndexed { idx, ev ->
                    if (idx > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                    }
                    Text(
                        text =
                            "[${ev.transport}] ${ev.direction} DP ${ev.dpId} " +
                                "(${ev.code}) = ${ev.value}",
                        style = monoTabularTextStyle(MaterialTheme.typography.labelMedium),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DpLabFilterBar(
    query: String,
    onQueryChange: (String) -> Unit,
    filterMode: DpFilterMode,
    onSelectFilter: (DpFilterMode) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            placeholder = { Text("Search 35 DPs by ID, code, or note") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            DpFilterMode.entries.forEach { mode ->
                FilterChip(
                    selected = filterMode == mode,
                    onClick = { onSelectFilter(mode) },
                    label = { Text(mode.label) },
                )
            }
        }
    }
}

@Composable
private fun DpEntryRow(
    dp: DpEntry,
    isModified: Boolean,
    onEditClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                DpBadgesRow(dp = dp, isModified = isModified)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Value: ${dp.value} (${dp.type.name}, ${dp.rangeHint})",
                    style = monoTabularTextStyle(MaterialTheme.typography.bodyMedium),
                    color = MaterialTheme.colorScheme.primary,
                )
                DpDecodedExtraLine(dp = dp)
                Text(
                    text = dp.notes,
                    style = MaterialTheme.typography.labelMedium,
                    color =
                        if (dp.cautionOem) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                )
            }
            IconButton(onClick = onEditClick) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit DP ${dp.id}",
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun DpDecodedExtraLine(dp: DpEntry) {
    if (dp.type == DpType.RAW) {
        Text(
            text = "Hex: ${decodeBase64ToHex(dp.value)}",
            style = monoTabularTextStyle(MaterialTheme.typography.labelMedium),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else if (dp.id == AdeliyoDp.FAULT) {
        val flags = decodeFaultBitmask(dp.value.toIntOrNull() ?: 0)
        val summary =
            if (flags.isHealthy) {
                "Decoded: all bits clear (healthy)"
            } else {
                "Decoded: motor=${flags.motorFault}, " +
                    "prog=${flags.programFault}, g=${flags.gSensorFault}"
            }
        Text(
            text = summary,
            style = monoTabularTextStyle(MaterialTheme.typography.labelMedium),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DpBadgesRow(
    dp: DpEntry,
    isModified: Boolean,
) {
    val statusColors = LocalVierroStatusColors.current
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = "DP ${dp.id} · ${dp.code}",
            style = monoTabularTextStyle(MaterialTheme.typography.titleMedium),
        )
        SmallPill(dp.evidence.label, statusColors.offlineBadge, statusColors.onOfflineBadge)
        if (isModified) {
            SmallPill("MODIFIED", statusColors.localBadge, statusColors.onLocalBadge)
        }
        if (dp.cautionOem) {
            SmallPill("OEM", statusColors.warningContainer, statusColors.onWarningContainer)
        }
    }
}

@Composable
private fun SmallPill(
    text: String,
    bgColor: Color,
    fgColor: Color,
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bgColor,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = fgColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

@Composable
private fun TypedDpWriteDialog(
    dp: DpEntry,
    onDismiss: () -> Unit,
    onRequestWrite: (String) -> Unit,
) {
    var draftValue by remember(dp.id) { mutableStateOf(dp.value) }
    var bitmask by remember(dp.id) { mutableIntStateOf(dp.value.toIntOrNull() ?: 0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Write DP ${dp.id} (${dp.code})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Type: ${dp.type.name} · Range: ${dp.rangeHint}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                when (dp.type) {
                    DpType.BOOLEAN -> BooleanEditor(draftValue) { draftValue = it }
                    DpType.BITMAP ->
                        BitmapEditor(bitmask) { updated ->
                            bitmask = updated
                            draftValue = updated.toString()
                        }
                    DpType.INTEGER -> IntegerEditor(draftValue) { draftValue = it }
                    DpType.RAW -> RawBase64Editor(draftValue) { draftValue = it }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onRequestWrite(draftValue) }) { Text("Review & Confirm") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}

@Composable
private fun BooleanEditor(
    value: String,
    onChange: (String) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = value == "true",
            onClick = { onChange("true") },
            label = { Text("true") },
        )
        FilterChip(
            selected = value == "false",
            onClick = { onChange("false") },
            label = { Text("false") },
        )
    }
}

@Composable
private fun IntegerEditor(
    value: String,
    onChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            label = { Text("Integer Value") },
            singleLine = true,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { onChange(((value.toIntOrNull() ?: 0) - 1).toString()) },
            ) { Text("-1") }
            OutlinedButton(
                onClick = { onChange(((value.toIntOrNull() ?: 0) + 1).toString()) },
            ) { Text("+1") }
        }
    }
}

@Composable
private fun BitmapEditor(
    bitmask: Int,
    onChange: (Int) -> Unit,
) {
    val labels = listOf("Bit 0: motor_fault", "Bit 1: program_fault", "Bit 2: g_sensor_fault")
    Column {
        labels.forEachIndexed { idx, label ->
            val bit = 1 shl idx
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = (bitmask and bit) != 0,
                    onCheckedChange = { checked ->
                        onChange(if (checked) bitmask or bit else bitmask and bit.inv())
                    },
                )
                Text(label, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Text(
            text = "Bitmask value: $bitmask",
            style = monoTabularTextStyle(MaterialTheme.typography.labelMedium),
        )
    }
}

@Composable
private fun RawBase64Editor(
    value: String,
    onChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            label = { Text("Base64 Payload") },
            singleLine = true,
        )
        Text(
            text = "Hex preview: ${decodeBase64ToHex(value)}",
            style = monoTabularTextStyle(MaterialTheme.typography.labelMedium),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SnapshotJsonDialog(
    json: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("35-DP Snapshot JSON") },
        text = {
            Text(
                text = json,
                style = monoTabularTextStyle(MaterialTheme.typography.labelMedium),
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}
