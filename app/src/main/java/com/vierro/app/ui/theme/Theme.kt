package com.vierro.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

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

private val LightColorScheme =
    lightColorScheme(
        primary = Color(0xFF1E6B5C),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFCDEEE5),
        onPrimaryContainer = Color(0xFF0A332A),
        secondary = Color(0xFF4A635D),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFE3ECE8),
        onSecondaryContainer = Color(0xFF192320),
        tertiary = Color(0xFFB4691E),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFFBE8D3),
        onTertiaryContainer = Color(0xFF472404),
        background = Color(0xFFF7F5F0),
        onBackground = Color(0xFF192320),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF192320),
        surfaceVariant = Color(0xFFEFECE5),
        onSurfaceVariant = Color(0xFF495450),
        outline = Color(0xFFC9C4B9),
        outlineVariant = Color(0xFFE2DDD3),
        error = Color(0xFFB33A2B),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFFADAD6),
        onErrorContainer = Color(0xFF4A110A),
    )

private val DarkColorScheme =
    darkColorScheme(
        primary = Color(0xFF6FD0BC),
        onPrimary = Color(0xFF07372E),
        primaryContainer = Color(0xFF184C42),
        onPrimaryContainer = Color(0xFFCDEEE5),
        secondary = Color(0xFF9EB5AE),
        onSecondary = Color(0xFF182A25),
        secondaryContainer = Color(0xFF232D29),
        onSecondaryContainer = Color(0xFFECEEEB),
        tertiary = Color(0xFFF0B86E),
        onTertiary = Color(0xFF3E2200),
        tertiaryContainer = Color(0xFF4A3114),
        onTertiaryContainer = Color(0xFFFBE8D3),
        background = Color(0xFF111614),
        onBackground = Color(0xFFECEEEB),
        surface = Color(0xFF1A221F),
        onSurface = Color(0xFFECEEEB),
        surfaceVariant = Color(0xFF232D29),
        onSurfaceVariant = Color(0xFFAAB5B0),
        outline = Color(0xFF3B4742),
        outlineVariant = Color(0xFF2B3631),
        error = Color(0xFFF28B82),
        onError = Color(0xFF4D120D),
        errorContainer = Color(0xFF5D211B),
        onErrorContainer = Color(0xFFFADAD6),
    )

private val LightStatusColors =
    VierroStatusColors(
        localBadge = Color(0xFFCDEEE5),
        onLocalBadge = Color(0xFF0A332A),
        cloudBadge = Color(0xFFD7E8F7),
        onCloudBadge = Color(0xFF10334E),
        offlineBadge = Color(0xFFE6E2D8),
        onOfflineBadge = Color(0xFF495450),
        warningContainer = Color(0xFFFBE8D3),
        onWarningContainer = Color(0xFF472404),
    )

private val DarkStatusColors =
    VierroStatusColors(
        localBadge = Color(0xFF184C42),
        onLocalBadge = Color(0xFFCDEEE5),
        cloudBadge = Color(0xFF1C3B57),
        onCloudBadge = Color(0xFFD7E8F7),
        offlineBadge = Color(0xFF2A332F),
        onOfflineBadge = Color(0xFFAAB5B0),
        warningContainer = Color(0xFF4A3114),
        onWarningContainer = Color(0xFFFBE8D3),
    )

val LocalVierroStatusColors =
    staticCompositionLocalOf { LightStatusColors }

val VierroTypography =
    Typography(
        headlineMedium =
            TextStyle(
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                letterSpacing = (-0.3).sp,
            ),
        titleLarge =
            TextStyle(
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                lineHeight = 26.sp,
            ),
        titleMedium =
            TextStyle(
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                lineHeight = 22.sp,
            ),
        bodyMedium =
            TextStyle(
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            ),
        labelMedium =
            TextStyle(
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                lineHeight = 16.sp,
            ),
    )

fun tabularTextStyle(base: TextStyle): TextStyle =
    base.copy(fontFeatureSettings = "tnum")

fun monoTabularTextStyle(base: TextStyle): TextStyle =
    base.copy(
        fontFamily = FontFamily.Monospace,
        fontFeatureSettings = "tnum",
    )

@Composable
fun VierroTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val statusColors = if (darkTheme) DarkStatusColors else LightStatusColors

    CompositionLocalProvider(LocalVierroStatusColors provides statusColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VierroTypography,
            content = content,
        )
    }
}
