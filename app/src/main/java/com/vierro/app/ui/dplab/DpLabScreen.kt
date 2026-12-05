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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.vierro.app.ui.mock.DpEntry
import com.vierro.app.ui.mock.DpEvidence
import com.vierro.app.ui.mock.VierroMockController
import com.vierro.app.ui.theme.LocalVierroStatusColors
import com.vierro.app.ui.theme.monoTabularTextStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DpLabScreen(
    controller: VierroMockController,
    modifier: Modifier = Modifier,
) {
    val state = controller.state
    var query by remember { mutableStateOf("") }
    var selectedEvidence by remember { mutableStateOf<DpEvidence?>(null) }
    var editTarget by remember { mutableStateOf<DpEntry?>(null) }

    val filtered =
        state.dps.filter { dp ->
            val matchesEvidence = selectedEvidence == null || dp.evidence == selectedEvidence
            val q = query.trim().lowercase()
            val matchesQuery =
                q.isEmpty() ||
                    dp.id.toString().contains(q) ||
                    dp.code.lowercase().contains(q) ||
                    dp.notes.lowercase().contains(q)
            matchesEvidence && matchesQuery
        }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            DpLabFilterBar(
                query = query,
                onQueryChange = { query = it },
                selectedEvidence = selectedEvidence,
                onSelectEvidence = { selectedEvidence = it },
                totalCount = filtered.size,
            )
        }
        items(filtered, key = { it.id }) { dp ->
            DpEntryRow(dp = dp, onEditClick = { editTarget = dp })
        }
    }

    editTarget?.let { target ->
        EditDpDialog(
            dp = target,
            onDismiss = { editTarget = null },
            onRequestWrite = { newValue ->
                controller.requestRawDpWrite(target.id, newValue)
                editTarget = null
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DpLabFilterBar(
    query: String,
    onQueryChange: (String) -> Unit,
    selectedEvidence: DpEvidence?,
    onSelectEvidence: (DpEvidence?) -> Unit,
    totalCount: Int,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            placeholder = { Text("Search 30 DPs by ID, code, or note") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FilterChip(
                selected = selectedEvidence == null,
                onClick = { onSelectEvidence(null) },
                label = { Text("All ($totalCount)") },
            )
            DpEvidence.entries.forEach { evidence ->
                FilterChip(
                    selected = selectedEvidence == evidence,
                    onClick = { onSelectEvidence(evidence) },
                    label = { Text(evidence.label) },
                )
            }
        }
    }
}

@Composable
private fun DpEntryRow(
    dp: DpEntry,
    onEditClick: () -> Unit,
) {
    val statusColors = LocalVierroStatusColors.current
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
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "DP ${dp.id} · ${dp.code}",
                        style = monoTabularTextStyle(MaterialTheme.typography.titleMedium),
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = statusColors.offlineBadge,
                    ) {
                        Text(
                            text = dp.evidence.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = statusColors.onOfflineBadge,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Value: ${dp.value} (${dp.type.name}, ${dp.rangeHint})",
                    style = monoTabularTextStyle(MaterialTheme.typography.bodyMedium),
                    color = MaterialTheme.colorScheme.primary,
                )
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
private fun EditDpDialog(
    dp: DpEntry,
    onDismiss: () -> Unit,
    onRequestWrite: (String) -> Unit,
) {
    var draftValue by remember(dp.id) { mutableStateOf(dp.value) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Write DP ${dp.id} (${dp.code})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Type: ${dp.type.name} · Range: ${dp.rangeHint}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedTextField(
                    value = draftValue,
                    onValueChange = { draftValue = it },
                    label = { Text("New DP Value") },
                    singleLine = true,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onRequestWrite(draftValue) }) {
                Text("Review & Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
