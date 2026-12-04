package phantom.app.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp

/**
 * Tuned Material 3 type scale. Uses the platform default font family (no
 * custom font assets ship with this project); weight and letter-spacing are
 * adjusted so the default font still reads as deliberate rather than stock.
 */
val PhantomTypography = Typography().let { base ->
    base.copy(
        displaySmall = base.displaySmall.copy(fontWeight = FontWeight.Bold),
        headlineMedium = base.headlineMedium.copy(
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.3).sp
        ),
        headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        labelSmall = base.labelSmall.copy(
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.6.sp
        ),
        bodyLarge = base.bodyLarge.copy(lineHeight = 22.sp),
        bodyMedium = base.bodyMedium.copy(lineHeight = 20.sp)
    )
}

val KickerTextStyle: TextStyle = TextStyle(
    fontWeight = FontWeight.Bold,
    letterSpacing = 1.8.sp,
    fontSize = 12.sp,
    textAlign = TextAlign.Start
)
