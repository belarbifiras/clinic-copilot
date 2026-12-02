package com.clinic.copilot.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ClinicLightColorScheme = lightColorScheme(
    primary = CcNavy,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEAF5FF),
    onPrimaryContainer = CcNavy,
    secondary = CcBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEAF5FF),
    onSecondaryContainer = CcBlue,
    tertiary = CcTurquoise,
    onTertiary = Color.White,
    background = CcBackground,
    onBackground = Color(0xFF14213D),
    surface = Color.White,
    onSurface = Color(0xFF14213D),
    surfaceVariant = Color(0xFFEAF0FB),
    onSurfaceVariant = Color(0xFF718096),
    outline = Color(0xFFE2E8F0),
    error = Color(0xFFE53E3E),
    onError = Color.White,
)

@Composable
fun ClinicCopilotTheme(
    darkTheme: Boolean = false,
    // dynamicColor désactivé par défaut : la palette claire Clinic Copilot reste lisible partout.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ClinicLightColorScheme,
        typography = Typography,
        content = content,
    )
}
