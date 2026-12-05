package com.vierro.app.ui.controls

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vierro.app.ui.mock.VierroMockController
import com.vierro.app.ui.mock.VierroMockUiState
import com.vierro.app.ui.theme.monoTabularTextStyle
import com.vierro.app.ui.theme.tabularTextStyle
import kotlin.math.roundToInt

@Composable
fun ControlsScreen(
    controller: VierroMockController,
    modifier: Modifier = Modifier,
) {
    val state = controller.state
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            StandardControlsSection(state = state, controller = controller)
        }
        item {
            TimingSlidersSection(state = state, controller = controller)
        }
        item {
            UnlockedCalibrationSection(state = state, controller = controller)
        }
    }
}

@Composable
private fun StandardControlsSection(
    state: VierroMockUiState,
    controller: VierroMockController,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Standard Controls",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            DpSwitchRow("Clean Cycle (DP 101)", state.dpBool(101)) {
                controller.toggleBooleanDp(101)
            }
            DpSwitchRow("Deodorize (DP 120)", state.dpBool(120)) {
                controller.toggleBooleanDp(120)
            }
            DpSwitchRow("Auto-Clean (DP 105)", state.dpBool(105)) {
                controller.toggleBooleanDp(105)
            }
            DpSwitchRow("Auto-Deodorize (DP 126)", state.dpBool(126)) {
                controller.toggleBooleanDp(126)
            }
            DpSwitchRow("Child Lock (DP 114)", state.dpBool(114)) {
                controller.toggleBooleanDp(114)
            }
            DpSwitchRow("Do Not Disturb (DP 122)", state.dpBool(122)) {
                controller.toggleBooleanDp(122)
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            DpSwitchRow("Clean Notification (DP 111)", state.dpBool(111)) {
                controller.toggleBooleanDp(111)
            }
            DpSwitchRow("Toilet Notification (DP 112)", state.dpBool(112)) {
                controller.toggleBooleanDp(112)
            }
            DpSwitchRow("Network Notification (DP 113)", state.dpBool(113)) {
                controller.toggleBooleanDp(113)
            }
        }
    }
}

@Composable
private fun TimingSlidersSection(
    state: VierroMockUiState,
    controller: VierroMockController,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Auto-Clean Timing",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(10.dp))
            IntSliderRow(
                label = "Induction Delay (DP 117)",
                value = state.dpInt(117),
                unit = "min",
                range = 1f..30f,
                onChange = { controller.updateIntDp(117, it) },
            )
            Spacer(modifier = Modifier.height(8.dp))
            IntSliderRow(
                label = "Induction Interval (DP 118)",
                value = state.dpInt(118),
                unit = "min",
                range = 5f..60f,
                onChange = { controller.updateIntDp(118, it) },
            )
        }
    }
}

@Composable
private fun UnlockedCalibrationSection(
    state: VierroMockUiState,
    controller: VierroMockController,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Unlocked Calibration & Tuning",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "Hidden hardware settings exposed beyond Smart Life.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            IntSliderRow(
                label = "Detection Sensitivity (DP 127)",
                value = state.dpInt(127),
                unit = "",
                range = 100f..2000f,
                onChange = { controller.updateIntDp(127, it) },
            )
            IntSliderRow(
                label = "Capacity Calibration (DP 124)",
                value = state.dpInt(124),
                unit = "",
                range = 0f..10f,
                onChange = { controller.updateIntDp(124, it) },
            )
            IntSliderRow(
                label = "Sand Surface Calibration (DP 125)",
                value = state.dpInt(125),
                unit = "",
                range = 0f..10f,
                onChange = { controller.updateIntDp(125, it) },
            )
            DpSwitchRow(
                label = "Display Unit: kg / lb (DP 116)",
                checked = state.dpBool(116),
                onToggle = { controller.toggleBooleanDp(116) },
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            Text(
                text = "Schedule Payloads: 106=${state.dpRaw(106)} · " +
                    "108=${state.dpRaw(108)} · 110=${state.dpRaw(110)}",
                style = monoTabularTextStyle(MaterialTheme.typography.labelMedium),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            UnlockedActionButtonsRow(
                onCalibrate = { controller.toggleBooleanDp(115) },
                onEmptyLitter = { controller.toggleBooleanDp(102) },
            )
        }
    }
}

@Composable
private fun UnlockedActionButtonsRow(
    onCalibrate: () -> Unit,
    onEmptyLitter: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedButton(
            onClick = onCalibrate,
            modifier = Modifier.weight(1f),
        ) {
            Text("Calibrate Weight")
        }
        OutlinedButton(
            onClick = onEmptyLitter,
            colors =
                ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
            modifier = Modifier.weight(1f),
        ) {
            Text("Empty All Litter")
        }
    }
}

@Composable
private fun DpSwitchRow(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f).padding(end = 12.dp),
        )
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
        )
    }
}

@Composable
private fun IntSliderRow(
    label: String,
    value: Int,
    unit: String,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Int) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            val suffix = if (unit.isEmpty()) "" else " $unit"
            Text(
                text = "$value$suffix",
                style = tabularTextStyle(MaterialTheme.typography.bodyMedium),
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(
            value = value.toFloat().coerceIn(range.start, range.endInclusive),
            onValueChange = { onChange(it.roundToInt()) },
            valueRange = range,
        )
    }
}
