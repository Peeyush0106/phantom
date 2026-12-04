package phantom.app.core.designsystem.theme

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush

/** The single dark color scheme PHANTOM ships. There is no light variant by design. */
private val PhantomColorScheme = darkColorScheme(
    background = PhantomColors.Ink,
    onBackground = PhantomColors.White,
    surface = PhantomColors.Panel,
    onSurface = PhantomColors.White,
    surfaceVariant = PhantomColors.PanelElevated,
    onSurfaceVariant = PhantomColors.Muted,
    primary = PhantomColors.Purple,
    onPrimary = PhantomColors.Ink,
    secondary = PhantomColors.PurpleDim,
    onSecondary = PhantomColors.Ink,
    error = PhantomColors.Danger,
    onError = PhantomColors.Ink,
    outline = PhantomColors.Border,
    outlineVariant = PhantomColors.BorderFocused
)

/** Subtle radial glow used behind hero content on auth / onboarding / home screens. */
val PhantomBackgroundBrush: Brush
    @Composable get() = Brush.radialGradient(
        colors = listOf(PhantomColors.PanelElevated, PhantomColors.Ink),
        radius = 1200f
    )

@Composable
fun PhantomTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PhantomColorScheme,
        typography = PhantomTypography,
        content = content
    )
}

/** Convenience modifier for screens that want the standard app background. */
fun Modifier.phantomBackground(): Modifier = this.fillMaxSize()
