package phantom.app.core.designsystem.theme

import androidx.compose.ui.graphics.Color

/**
 * PHANTOM's dark-purple palette. Centralised here so every screen draws from
 * the same tokens instead of hard-coding hex values inline.
 */
object PhantomColors {
    val Ink = Color(0xFF08070D)
    val InkElevated = Color(0xFF0C0A13)
    val Panel = Color(0xFF15111E)
    val PanelElevated = Color(0xFF1D1829)
    val Border = Color(0xFF2A2338)
    val BorderFocused = Color(0xFF53417A)

    val Purple = Color(0xFFB99AFF)
    val PurpleDim = Color(0xFF8465C9)
    val PurpleGlow = Color(0xFF6B4FA8)

    val White = Color(0xFFF7F3FF)
    val Muted = Color(0xFF9690A4)
    val MutedFaint = Color(0xFF615B71)

    val Danger = Color(0xFFFF8B9B)
    val Success = Color(0xFF8FE3B0)
    val Warning = Color(0xFFF4C98B)
}
