package phantom.app.core.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import phantom.app.core.designsystem.theme.KickerTextStyle
import phantom.app.core.designsystem.theme.PhantomBackgroundBrush
import phantom.app.core.designsystem.theme.PhantomColors

/**
 * Background + horizontal padding shared by every screen's content area.
 *
 * This no longer renders its own app bar — the app has exactly one
 * persistent top bar (the PHANTOM wordmark) owned by the root [Scaffold] in
 * `PhantomApp.kt`, plus a back button there when applicable. A screen that
 * needs its own heading text uses [SectionKicker] / [ScreenTitle] inline,
 * the same way every screen in this app already does.
 *
 * Set [scrollable] to true for any screen containing text fields: it wraps
 * the content in a scrolling column and applies [Modifier.imePadding], so
 * the active field is never hidden behind the on-screen keyboard.
 */
@Composable
fun PhantomScreen(
    modifier: Modifier = Modifier,
    scrollable: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PhantomBackgroundBrush)
    ) {
        val columnModifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
            .let { if (scrollable) it.imePadding().verticalScroll(rememberScrollState()) else it }

        Column(columnModifier, content = content)
    }
}

@Composable
fun BrandMark(modifier: Modifier = Modifier, size: androidx.compose.ui.unit.Dp = 64.dp) {
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .background(PhantomColors.Panel),
        contentAlignment = Alignment.Center
    ) {
        Text("◈", color = PhantomColors.Purple, style = MaterialTheme.typography.displaySmall)
    }
}

@Composable
fun SectionKicker(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        color = PhantomColors.Purple,
        style = KickerTextStyle,
        modifier = modifier.padding(bottom = 10.dp)
    )
}

@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        color = PhantomColors.White,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.ExtraBold,
        modifier = modifier
    )
}

@Composable
fun PhantomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    minLines: Int = 1,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        singleLine = minLines == 1,
        minLines = minLines,
        enabled = enabled,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PhantomColors.Purple,
            unfocusedBorderColor = PhantomColors.Border,
            focusedLabelColor = PhantomColors.Purple,
            unfocusedLabelColor = PhantomColors.Muted,
            focusedTextColor = PhantomColors.White,
            unfocusedTextColor = PhantomColors.White,
            cursorColor = PhantomColors.Purple,
            disabledTextColor = PhantomColors.Muted,
            disabledBorderColor = PhantomColors.Border
        )
    )
}

@Composable
fun PhantomPrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PhantomColors.Purple,
            disabledContainerColor = PhantomColors.Purple.copy(alpha = 0.35f)
        )
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = PhantomColors.Ink,
                strokeWidth = 2.dp
            )
        } else {
            Text(text, color = PhantomColors.Ink, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun PhantomTextLink(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    TextButton(onClick = onClick, modifier = modifier) {
        Text(text, color = PhantomColors.Purple)
    }
}

@Composable
fun ErrorBanner(message: String?, modifier: Modifier = Modifier) {
    AnimatedVisibility(visible = message != null) {
        if (message != null) {
            Box(
                modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(PhantomColors.Danger.copy(alpha = 0.12f))
                    .padding(12.dp)
            ) {
                Text(message, color = PhantomColors.Danger, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

/** Standard loading / empty / error state slot for list and detail screens. */
@Composable
fun StateAwareContent(
    isLoading: Boolean,
    isEmpty: Boolean,
    errorMessage: String?,
    emptyContent: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    when {
        isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PhantomColors.Purple)
        }
        errorMessage != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(errorMessage, color = PhantomColors.Danger, modifier = Modifier.padding(24.dp))
        }
        isEmpty -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { emptyContent() }
        else -> content()
    }
}

/** Gradient hairline used as a subtle divider between sections. */
val HairlineBrush: Brush
    get() = Brush.horizontalGradient(listOf(PhantomColors.Border, PhantomColors.Border.copy(alpha = 0f)))
