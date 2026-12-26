package com.example.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val CreatorPaisaDarkColorScheme = darkColorScheme(
    primary = SaffronPrimary,
    onPrimary = Color.White,
    primaryContainer = SaffronContainer,
    onPrimaryContainer = OnSaffronContainer,
    secondary = PaisaGoldSecondary,
    onSecondary = Color(0xFF1F1600),
    secondaryContainer = PaisaGoldContainer,
    onSecondaryContainer = OnPaisaGoldContainer,
    tertiary = CreatorMintTertiary,
    onTertiary = Color(0xFF00241A),
    tertiaryContainer = CreatorMintContainer,
    onTertiaryContainer = OnCreatorMintContainer,
    background = ObsidianBackground,
    onBackground = IvoryText,
    surface = ObsidianSurface,
    onSurface = IvoryText,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = SlateTextMuted,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineVariant,
    error = StudioError,
    onError = Color.White,
    errorContainer = StudioErrorContainer,
    onErrorContainer = Color(0xFFFFD9DF)
)

private val CreatorPaisaLightColorScheme = lightColorScheme(
    primary = SaffronPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = SaffronContainerLight,
    onPrimaryContainer = OnSaffronContainerLight,
    secondary = PaisaGoldLight,
    onSecondary = Color.White,
    secondaryContainer = PaisaGoldContainerLight,
    onSecondaryContainer = OnPaisaGoldContainerLight,
    tertiary = CreatorMintLight,
    onTertiary = Color.White,
    tertiaryContainer = CreatorMintContainerLight,
    onTertiaryContainer = OnCreatorMintContainerLight,
    background = PureWhiteBackground,
    onBackground = CharcoalText,
    surface = PureWhiteSurface,
    onSurface = CharcoalText,
    surfaceVariant = SoftStoneVariant,
    onSurfaceVariant = MutedInk,
    outline = SoftStoneOutline,
    outlineVariant = SoftStoneOutlineVariant,
    error = Color(0xFFD62848),
    onError = Color.White,
    errorContainer = Color(0xFFFFE5EA),
    onErrorContainer = Color(0xFF5A0B1C)
)

val CreatorPaisaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private tailrec fun Context.findActivityOrNull(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivityOrNull()
    else -> null
}

@Composable
fun CreatorPaisaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) CreatorPaisaDarkColorScheme else CreatorPaisaLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivityOrNull()?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = CreatorPaisaTypography,
        shapes = CreatorPaisaShapes,
        content = content
    )
}
