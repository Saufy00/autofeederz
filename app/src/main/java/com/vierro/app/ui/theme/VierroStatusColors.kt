package com.vierro.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class VierroStatusColors(
    val localBadge: Color,
    val onLocalBadge: Color,
    val cloudBadge: Color,
    val onCloudBadge: Color,
    val offlineBadge: Color,
    val onOfflineBadge: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
)
