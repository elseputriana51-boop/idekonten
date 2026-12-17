package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.ContentStage
import com.example.data.model.PlatformCategory

@Immutable
data class CreatorSemanticColors(
    val instagramAccent: Color,
    val instagramContainer: Color,
    val whatsappAccent: Color,
    val whatsappContainer: Color,
    val threadsAccent: Color,
    val threadsContainer: Color,
    val stageIdea: Color,
    val stageDrafting: Color,
    val stageReady: Color,
    val stagePublished: Color,
    val isDark: Boolean
) {
    fun accentFor(platform: PlatformCategory): Color = when (platform) {
        PlatformCategory.INSTAGRAM -> instagramAccent
        PlatformCategory.WHATSAPP -> whatsappAccent
        PlatformCategory.THREADS -> threadsAccent
    }

    fun containerFor(platform: PlatformCategory): Color = when (platform) {
        PlatformCategory.INSTAGRAM -> instagramContainer
        PlatformCategory.WHATSAPP -> whatsappContainer
        PlatformCategory.THREADS -> threadsContainer
    }

    fun colorFor(stage: ContentStage): Color = when (stage) {
        ContentStage.IDEA -> stageIdea
        ContentStage.DRAFTING -> stageDrafting
        ContentStage.READY -> stageReady
        ContentStage.PUBLISHED -> stagePublished
    }
}

val LocalCreatorColors = staticCompositionLocalOf {
    CreatorSemanticColors(
        instagramAccent = InstagramAccentLight,
        instagramContainer = InstagramContainerLight,
        whatsappAccent = WhatsAppAccentLight,
        whatsappContainer = WhatsAppContainerLight,
        threadsAccent = ThreadsAccentLight,
        threadsContainer = ThreadsContainerLight,
        stageIdea = StageIdeaLight,
        stageDrafting = StageDraftingLight,
        stageReady = StageReadyLight,
        stagePublished = StagePublishedLight,
        isDark = false
    )
}

private val LightColorScheme = lightColorScheme(
    primary = CoralPrimaryLight,
    onPrimary = OnCoralLight,
    primaryContainer = CoralContainerLight,
    onPrimaryContainer = OnCoralContainerLight,
    secondary = AmberSecondaryLight,
    onSecondary = OnAmberLight,
    secondaryContainer = AmberContainerLight,
    onSecondaryContainer = OnAmberContainerLight,
    tertiary = IndigoTertiaryLight,
    onTertiary = OnIndigoLight,
    tertiaryContainer = IndigoContainerLight,
    onTertiaryContainer = OnIndigoContainerLight,
    background = BackgroundLight,
    onBackground = OnBackgroundLight,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = OutlineLight,
    outlineVariant = OutlineVariantLight
)

private val DarkColorScheme = darkColorScheme(
    primary = CoralPrimaryDark,
    onPrimary = OnCoralDark,
    primaryContainer = CoralContainerDark,
    onPrimaryContainer = OnCoralContainerDark,
    secondary = AmberSecondaryDark,
    onSecondary = OnAmberDark,
    secondaryContainer = AmberContainerDark,
    onSecondaryContainer = OnAmberContainerDark,
    tertiary = IndigoTertiaryDark,
    onTertiary = OnIndigoDark,
    tertiaryContainer = IndigoContainerDark,
    onTertiaryContainer = OnIndigoContainerDark,
    background = BackgroundDark,
    onBackground = OnBackgroundDark,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = OutlineDark,
    outlineVariant = OutlineVariantDark
)

private val LightSemanticColors = CreatorSemanticColors(
    instagramAccent = InstagramAccentLight,
    instagramContainer = InstagramContainerLight,
    whatsappAccent = WhatsAppAccentLight,
    whatsappContainer = WhatsAppContainerLight,
    threadsAccent = ThreadsAccentLight,
    threadsContainer = ThreadsContainerLight,
    stageIdea = StageIdeaLight,
    stageDrafting = StageDraftingLight,
    stageReady = StageReadyLight,
    stagePublished = StagePublishedLight,
    isDark = false
)

private val DarkSemanticColors = CreatorSemanticColors(
    instagramAccent = InstagramAccentDark,
    instagramContainer = InstagramContainerDark,
    whatsappAccent = WhatsAppAccentDark,
    whatsappContainer = WhatsAppContainerDark,
    threadsAccent = ThreadsAccentDark,
    threadsContainer = ThreadsContainerDark,
    stageIdea = StageIdeaDark,
    stageDrafting = StageDraftingDark,
    stageReady = StageReadyDark,
    stagePublished = StagePublishedDark,
    isDark = true
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun IdeKontenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity
            if (activity != null) {
                WindowCompat.getInsetsController(activity.window, view)
                    .isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalCreatorColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AppShapes,
            content = content
        )
    }
}
