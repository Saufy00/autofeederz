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
import com.vierro.app.ui.components.FeatureHelp
import com.vierro.app.ui.components.FeatureInfoButton
import com.vierro.app.ui.components.SectionHeaderWithInfo
import com.vierro.app.ui.mock.AdeliyoDp
import com.vierro.app.ui.mock.VierroMockController
import com.vierro.app.ui.mock.VierroMockUiState
import com.vierro.app.ui.theme.tabularTextStyle
import kotlin.math.roundToInt

private val DailyControlsHelp =
    FeatureHelp(
        title = "Daily Controls",
        whatItDoes =
            "Controls everyday cleaning, air freshening, safety locks, and phone alerts.",
        howToUse =
            "Toggle any switch to update the litter box immediately. Turn on Auto-Clean " +
                "After Visit so it scoops automatically after each cat leaves.",
    )

private val ChildLockHelp =
    FeatureHelp(
        title = "Child Lock",
        whatItDoes = "Disables the physical buttons on the litter box.",
        howToUse =
            "Turn this on if curious paws or kids accidentally press buttons on the unit. " +
                "You can still control everything from Vierro.",
    )

private val QuietHoursHelp =
    FeatureHelp(
        title = "Quiet Hours (Do Not Disturb)",
        whatItDoes = "Pauses automatic cleaning and indicator chimes during your quiet window.",
        howToUse = "Turn on to keep bedrooms quiet overnight; cleaning resumes afterward.",
    )

private val TimingHelp =
    FeatureHelp(
        title = "Auto-Clean Timing",
        whatItDoes = "Controls how long the litter box waits after a visit before cleaning.",
        howToUse =
            "Give clumping litter 5-8 minutes to set before scooping, and set a cooldown " +
                "so back-to-back visits don't trigger repeated cycles.",
    )

private val FineTuningHelp =
    FeatureHelp(
        title = "Fine-Tuning & Calibration",
        whatItDoes =
            "Adjusts weight sensor sensitivity, bin/litter levels, and scale calibration.",
        howToUse =
            "Only change these after switching litter brands or moving the box. Zero " +
                "Weight Scale and Empty All Litter ask you to confirm before running.",
    )

private val ZeroScaleHelp =
    FeatureHelp(
        title = "Zero Weight Scale",
        whatItDoes = "Resets the built-in scale to zero so cat weights stay accurate.",
        howToUse =
            "Make sure no cat is inside and litter is topped up to the fill line, then " +
                "tap Zero Weight Scale and confirm.",
    )

private val EmptyLitterHelp =
    FeatureHelp(
        title = "Empty All Litter",
        whatItDoes = "Rotates the drum to dump all remaining litter into the waste drawer.",
        howToUse =
            "Place a fresh waste bag in the drawer first, tap Empty All Litter, and " +
                "confirm when ready for a full litter change.",
    )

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
            SectionHeaderWithInfo(title = "Daily Controls", help = DailyControlsHelp)
            Spacer(modifier = Modifier.height(6.dp))
            ControlSwitchRow("Clean Cycle", state.dpBool(AdeliyoDp.CLEAN)) {
                controller.toggleBooleanDp(AdeliyoDp.CLEAN)
            }
            ControlSwitchRow("Air Freshener", state.dpBool(AdeliyoDp.ODOURLESS)) {
                controller.toggleBooleanDp(AdeliyoDp.ODOURLESS)
            }
            ControlSwitchRow("Auto-Clean After Visit", state.dpBool(AdeliyoDp.INDUCTION_CLEAN)) {
                controller.toggleBooleanDp(AdeliyoDp.INDUCTION_CLEAN)
            }
            ControlSwitchRow("Auto-Freshen After Clean", state.dpBool(AdeliyoDp.AUTO_DEODORIZER)) {
                controller.toggleBooleanDp(AdeliyoDp.AUTO_DEODORIZER)
            }
            ControlSwitchRow("Child Lock", state.dpBool(AdeliyoDp.CHILD_LOCK), ChildLockHelp) {
                controller.toggleBooleanDp(AdeliyoDp.CHILD_LOCK)
            }
            ControlSwitchRow(
                "Quiet Hours (Do Not Disturb)",
                state.dpBool(AdeliyoDp.NOT_DISTURB_SWITCH),
                QuietHoursHelp,
            ) {
                controller.toggleBooleanDp(AdeliyoDp.NOT_DISTURB_SWITCH)
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            ControlSwitchRow("Cleaning Alerts", state.dpBool(AdeliyoDp.CLEAN_NOTICE)) {
                controller.toggleBooleanDp(AdeliyoDp.CLEAN_NOTICE)
            }
            ControlSwitchRow("Visit Alerts", state.dpBool(AdeliyoDp.TOILET_NOTICE)) {
                controller.toggleBooleanDp(AdeliyoDp.TOILET_NOTICE)
            }
            ControlSwitchRow("Connection Alerts", state.dpBool(AdeliyoDp.NET_NOTICE)) {
                controller.toggleBooleanDp(AdeliyoDp.NET_NOTICE)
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
            SectionHeaderWithInfo(title = "Auto-Clean Timing", help = TimingHelp)
            Spacer(modifier = Modifier.height(8.dp))
            IntSliderRow(
                label = "Wait before auto-clean",
                value = state.dpInt(AdeliyoDp.INDUCTION_DELAY),
                unit = "min",
                range = AdeliyoDp.DELAY_MIN.toFloat()..AdeliyoDp.DELAY_MAX.toFloat(),
                onChange = { controller.updateIntDp(AdeliyoDp.INDUCTION_DELAY, it) },
            )
            Spacer(modifier = Modifier.height(8.dp))
            IntSliderRow(
                label = "Cooldown between cleans",
                value = state.dpInt(AdeliyoDp.INDUCTION_INTERVAL),
                unit = "min",
                range = AdeliyoDp.INTERVAL_MIN.toFloat()..AdeliyoDp.INTERVAL_MAX.toFloat(),
                onChange = { controller.updateIntDp(AdeliyoDp.INDUCTION_INTERVAL, it) },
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
            SectionHeaderWithInfo(title = "Fine-Tuning & Calibration", help = FineTuningHelp)
            Spacer(modifier = Modifier.height(8.dp))
            IntSliderRow(
                label = "Weight sensor sensitivity",
                value = state.dpInt(AdeliyoDp.DETECTION_SENSITIVITY),
                unit = "",
                range = AdeliyoDp.SENSITIVITY_MIN.toFloat()..AdeliyoDp.SENSITIVITY_MAX.toFloat(),
                onChange = { controller.updateIntDp(AdeliyoDp.DETECTION_SENSITIVITY, it) },
            )
            IntSliderRow(
                label = "Waste bin level calibration",
                value = state.dpInt(AdeliyoDp.CAPACITY_CALIBRATION),
                unit = "",
                range = AdeliyoDp.CAL_MIN.toFloat()..AdeliyoDp.CAL_MAX.toFloat(),
                onChange = { controller.updateIntDp(AdeliyoDp.CAPACITY_CALIBRATION, it) },
            )
            IntSliderRow(
                label = "Litter depth calibration",
                value = state.dpInt(AdeliyoDp.SAND_SURFACE_CALIBRATION),
                unit = "",
                range = AdeliyoDp.CAL_MIN.toFloat()..AdeliyoDp.CAL_MAX.toFloat(),
                onChange = { controller.updateIntDp(AdeliyoDp.SAND_SURFACE_CALIBRATION, it) },
            )
            ControlSwitchRow(
                label = "Show weight in kilograms (kg)",
                checked = state.dpBool(AdeliyoDp.UNIT),
                onToggle = { controller.toggleBooleanDp(AdeliyoDp.UNIT) },
            )
            Spacer(modifier = Modifier.height(12.dp))
            UnlockedActionButtonsRow(
                onCalibrate = { controller.toggleBooleanDp(AdeliyoDp.CALIBRATION) },
                onEmptyLitter = { controller.toggleBooleanDp(AdeliyoDp.EMPTY) },
            )
        }
    }
}

@Composable
private fun UnlockedActionButtonsRow(
    onCalibrate: () -> Unit,
    onEmptyLitter: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            OutlinedButton(
                onClick = onCalibrate,
                modifier = Modifier.weight(1f),
            ) {
                Text("Zero Weight Scale")
            }
            FeatureInfoButton(help = ZeroScaleHelp)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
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
            FeatureInfoButton(help = EmptyLitterHelp)
        }
    }
}

@Composable
private fun ControlSwitchRow(
    label: String,
    checked: Boolean,
    help: FeatureHelp? = null,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f).padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
            )
            if (help != null) {
                FeatureInfoButton(help = help)
            }
        }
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
