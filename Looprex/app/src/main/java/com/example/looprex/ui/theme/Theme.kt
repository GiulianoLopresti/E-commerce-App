package com.example.looprex.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    // Colores principales
    primary = Primary,
    onPrimary = White,
    primaryContainer = Steel,
    onPrimaryContainer = White,

    // Colores secundarios
    secondary = Accent,
    onSecondary = White,
    secondaryContainer = AccentDark,
    onSecondaryContainer = White,

    // Colores terciarios
    tertiary = Teal,
    onTertiary = White,
    tertiaryContainer = Cyan,
    onTertiaryContainer = Navy,

    // Fondos
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = OffWhite,
    onSurfaceVariant = TextSecondary,

    // Estados
    error = Accent,
    onError = White,
    errorContainer = AccentDark,
    onErrorContainer = White,

    // Bordes y divisores
    outline = Muted,
    outlineVariant = Divider,

    // Contenedores
    surfaceTint = Primary,
    inverseSurface = Navy,
    inverseOnSurface = White,
    inversePrimary = Teal,

    // Scrim para overlays
    scrim = Color(0x80000000)
)

// ============================================
// TEMA PRINCIPAL
// ============================================

@Composable
fun EcommerceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Deja en false si solo quieres modo claro por ahora
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        // Por ahora solo usamos modo claro
        // Cambia a 'darkTheme' si quieres soporte dark mode
        darkTheme -> LightColorScheme // Cambiar a DarkColorScheme cuando esté listo
        else -> LightColorScheme
    }

    // Configurar barra de estado
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// ============================================
// PREVIEW HELPER (PARA TESTING EN COMPOSE)
// ============================================

@Composable
fun EcommerceThemePreview(
    content: @Composable () -> Unit
) {
    EcommerceTheme {
        content()
    }
}