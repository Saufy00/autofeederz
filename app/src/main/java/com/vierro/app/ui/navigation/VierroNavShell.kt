package com.vierro.app.ui.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vierro.app.ui.cats.CatsHealthScreen
import com.vierro.app.ui.components.FeatureHelp
import com.vierro.app.ui.components.FeatureInfoButton
import com.vierro.app.ui.controls.ControlsScreen
import com.vierro.app.ui.dashboard.DashboardScreen
import com.vierro.app.ui.dplab.DpLabScreen
import com.vierro.app.ui.mock.PendingConfirmation
import com.vierro.app.ui.mock.TransportMode
import com.vierro.app.ui.mock.VierroMockController
import com.vierro.app.ui.settings.SettingsScreen
import com.vierro.app.ui.theme.LocalVierroStatusColors
import com.vierro.app.ui.theme.VierroTheme

private val ConnectionHelp =
    FeatureHelp(
        title = "Automatic Connection Mode",
        whatItDoes =
            "Shows whether Vierro is talking directly over Home Wi-Fi or remotely via " +
                "Cloud.",
        howToUse =
            "Vierro switches automatically when you leave home. Tap the pill here to " +
                "preview each connection state.",
    )

enum class VierroTab(
    val label: String,
    val icon: ImageVector,
) {
    DASHBOARD("Home", Icons.Outlined.Home),
    CONTROLS("Controls", Icons.Outlined.Build),
    CATS("Cats", Icons.Outlined.FavoriteBorder),
    DP_LAB("DP Lab", Icons.AutoMirrored.Outlined.List),
    SETTINGS("Settings", Icons.Outlined.Settings),
}

@Composable
fun VierroNavShell(
    widthSizeClass: WindowWidthSizeClass,
    controller: VierroMockController = remember { VierroMockController() },
) {
    var currentTab by remember { mutableStateOf(VierroTab.DASHBOARD) }
    val useRail = widthSizeClass != WindowWidthSizeClass.Compact
    val state = controller.state

    Scaffold(
        topBar = {
            VierroTopBar(
                transportMode = state.transportMode,
                onTransportClick = controller::cycleTransportMode,
            )
        },
        bottomBar = {
            if (!useRail) {
                NavigationBar {
                    VierroTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentTab == tab,
                            onClick = { currentTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Row(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
        ) {
            if (useRail) {
                NavigationRail {
                    VierroTab.entries.forEach { tab ->
                        NavigationRailItem(
                            selected = currentTab == tab,
                            onClick = { currentTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                state.statusBanner?.let { banner ->
                    StatusFeedbackBanner(
                        message = banner,
                        onDismiss = controller::clearBanner,
                    )
                }
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    TabContent(
                        currentTab = currentTab,
                        controller = controller,
                        onOpenCats = { currentTab = VierroTab.CATS },
                    )
                }
            }
        }
    }

    state.pendingConfirmation?.let { pending ->
        ConfirmationGuardDialog(
            pending = pending,
            onConfirm = controller::confirmPendingAction,
            onDismiss = controller::dismissPendingAction,
        )
    }
}

@Composable
private fun TabContent(
    currentTab: VierroTab,
    controller: VierroMockController,
    onOpenCats: () -> Unit,
) {
    when (currentTab) {
        VierroTab.DASHBOARD -> DashboardScreen(controller, onOpenCats = onOpenCats)
        VierroTab.CONTROLS -> ControlsScreen(controller)
        VierroTab.CATS -> CatsHealthScreen(controller)
        VierroTab.DP_LAB -> DpLabScreen(controller)
        VierroTab.SETTINGS -> SettingsScreen(controller)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VierroTopBar(
    transportMode: TransportMode,
    onTransportClick: () -> Unit,
) {
    TopAppBar(
        title = {
            Text(
                text = "Vierro",
                style = MaterialTheme.typography.headlineMedium,
            )
        },
        actions = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 8.dp),
            ) {
                TransportPill(
                    mode = transportMode,
                    onClick = onTransportClick,
                )
                FeatureInfoButton(help = ConnectionHelp)
            }
        },
    )
}

@Composable
private fun TransportPill(
    mode: TransportMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusColors = LocalVierroStatusColors.current
    val (bg, fg) =
        when (mode) {
            TransportMode.LOCAL -> statusColors.localBadge to statusColors.onLocalBadge
            TransportMode.CLOUD -> statusColors.cloudBadge to statusColors.onCloudBadge
            TransportMode.OFFLINE -> statusColors.offlineBadge to statusColors.onOfflineBadge
        }
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = bg,
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Text(
            text = mode.label,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun StatusFeedbackBanner(
    message: String,
    onDismiss: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onDismiss) {
                Icon(Icons.Outlined.Close, contentDescription = "Dismiss")
            }
        }
    }
}

@Composable
private fun ConfirmationGuardDialog(
    pending: PendingConfirmation,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val (title, body, actionLabel) =
        when (pending) {
            PendingConfirmation.EmptyLitter ->
                Triple(
                    "Empty all litter?",
                    "This dumps all remaining litter into the waste drawer.",
                    "Empty Litter",
                )
            PendingConfirmation.WeightCalibration ->
                Triple(
                    "Zero the weight scale?",
                    "Make sure no cat is inside and litter is at the fill line.",
                    "Zero Scale",
                )
            is PendingConfirmation.RawDpWrite ->
                Triple(
                    "Confirm Raw DP ${pending.dpId} Write?",
                    "Write \"${pending.newValue}\" to DP ${pending.dpId} (${pending.code})?",
                    "Write DP",
                )
        }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(actionLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, name = "Compact")
@Composable
private fun VierroCompactPreview() {
    VierroTheme {
        VierroNavShell(widthSizeClass = WindowWidthSizeClass.Compact)
    }
}

@Preview(showBackground = true, widthDp = 700, heightDp = 900, name = "Medium")
@Composable
private fun VierroMediumPreview() {
    VierroTheme {
        VierroNavShell(widthSizeClass = WindowWidthSizeClass.Medium)
    }
}

@Preview(showBackground = true, widthDp = 1280, heightDp = 800, name = "Expanded")
@Composable
private fun VierroExpandedPreview() {
    VierroTheme {
        VierroNavShell(widthSizeClass = WindowWidthSizeClass.Expanded)
    }
}
