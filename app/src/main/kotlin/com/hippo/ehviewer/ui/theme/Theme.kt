package com.hippo.ehviewer.ui.theme

import androidx.compose.animation.core.snap
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.scrollbar.LocalScrollbarStyle
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import com.ehviewer.core.ui.component.scrollbarStyle

@Composable
fun EhTheme(useDarkTheme: Boolean, content: @Composable () -> Unit) {
    val paper = if (useDarkTheme) Color.Black else Color.White
    val ink = if (useDarkTheme) Color.White else Color.Black
    val shade = if (useDarkTheme) Color(0xFF333333) else Color(0xFFE0E0E0)
    val colors = (if (useDarkTheme) darkColorScheme() else lightColorScheme()).copy(
        background = paper,
        onBackground = ink,
        surface = paper,
        onSurface = ink,
        surfaceTint = Color.Transparent,
        surfaceVariant = shade,
        onSurfaceVariant = ink,
        surfaceContainerLowest = paper,
        surfaceContainerLow = paper,
        surfaceContainer = paper,
        surfaceContainerHigh = shade,
        surfaceContainerHighest = shade,
        outline = ink,
        outlineVariant = ink,
        primary = ink,
        onPrimary = paper,
        primaryContainer = ink,
        onPrimaryContainer = paper,
        secondary = ink,
        onSecondary = paper,
        secondaryContainer = ink,
        onSecondaryContainer = paper,
        tertiary = ink,
        onTertiary = paper,
        tertiaryContainer = shade,
        onTertiaryContainer = ink,
        error = ink,
        onError = paper,
        errorContainer = shade,
        onErrorContainer = ink,
        inverseSurface = ink,
        inverseOnSurface = paper,
        inversePrimary = paper,
    )
    MaterialTheme(colorScheme = colors, motionScheme = CustomMotionScheme) {
        val scrollbarStyle = scrollbarStyle(color = MaterialTheme.colorScheme.primary)
        CompositionLocalProvider(
            LocalContentColor provides MaterialTheme.colorScheme.onBackground,
            LocalScrollbarStyle provides scrollbarStyle,
            content = content,
        )
    }
}

@Composable
fun Color.scrim() = copy(alpha = if (isSystemInDarkTheme()) 0.5f else 0.9f)

private object CustomMotionScheme : MotionScheme {
    override fun <T> defaultSpatialSpec() = snap<T>()
    override fun <T> defaultEffectsSpec() = snap<T>()
    override fun <T> fastSpatialSpec() = snap<T>()
    override fun <T> fastEffectsSpec() = snap<T>()
    override fun <T> slowSpatialSpec() = snap<T>()
    override fun <T> slowEffectsSpec() = snap<T>()
}
