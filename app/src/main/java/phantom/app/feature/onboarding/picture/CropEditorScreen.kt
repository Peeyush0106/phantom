package phantom.app.feature.onboarding.picture

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.min
import phantom.app.core.designsystem.component.ErrorBanner
import phantom.app.core.designsystem.component.PhantomPrimaryButton
import phantom.app.core.designsystem.component.PhantomScreen
import phantom.app.core.designsystem.component.ScreenTitle
import phantom.app.core.designsystem.component.SectionKicker
import phantom.app.core.designsystem.theme.PhantomColors
import androidx.compose.foundation.Canvas as ComposeCanvas

private const val EXPORT_SIZE = 640
private const val MIN_USER_SCALE = 1f
private const val MAX_USER_SCALE = 4f

@Composable
fun CropEditorRoute(
    viewModel: ProfilePictureViewModel,
    onConfirmed: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val bitmap = state.selectedBitmap

    LaunchedEffect(state.completed) {
        if (state.completed) {
            onConfirmed()
            viewModel.consumeCompleted()
        }
    }

    PhantomScreen {
        Column(Modifier.fillMaxSize()) {
            SectionKicker("Final onboarding step")
            ScreenTitle("Frame your photo")
            Text(
                "Drag to reposition, pinch to zoom. The circle shows how your avatar will be cropped.",
                color = PhantomColors.Muted,
                modifier = Modifier.padding(top = 6.dp, bottom = 16.dp)
            )

            if (bitmap == null) {
                Box(Modifier.weight(1f, false).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PhantomColors.Purple)
                }
            } else {
                CropCanvas(
                    bitmap = bitmap,
                    onCropped = { viewModel.confirmCrop(it) }
                )
            }

            ErrorBanner(state.error)
        }
    }
}

@Composable
private fun CropCanvas(
    bitmap: Bitmap,
    onCropped: (ByteArray) -> Unit
) {
    var userScale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var boxSizePx by remember { mutableFloatStateOf(0f) }
    var isExporting by remember { mutableStateOf(false) }
    val density = LocalDensity.current

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .pointerInput(bitmap) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val newScale = (userScale * zoom).coerceIn(MIN_USER_SCALE, MAX_USER_SCALE)
                        userScale = newScale
                        offset += pan
                    }
                }
                .onSizeChanged { boxSizePx = min(it.width, it.height).toFloat() },
            contentAlignment = Alignment.Center
        ) {
            val baseScale = remember(bitmap, boxSizePx) {
                if (boxSizePx <= 0f) 1f
                else max(boxSizePx / bitmap.width, boxSizePx / bitmap.height)
            }
            val effectiveScale = baseScale * userScale

            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Selected photo",
                contentScale = ContentScale.None,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = effectiveScale
                        scaleY = effectiveScale
                        translationX = offset.x
                        translationY = offset.y
                    }
            )

            // Darkened frame with a clear circular boundary showing the final crop.
            // CompositingStrategy.Offscreen is required for BlendMode.Clear to
            // actually punch a transparent hole rather than silently no-op.
            ComposeCanvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            ) {
                val radius = size.minDimension / 2f
                drawRect(color = Color.Black.copy(alpha = 0.55f))
                drawCircle(
                    color = Color.Transparent,
                    radius = radius,
                    center = center,
                    blendMode = BlendMode.Clear
                )
                drawCircle(
                    color = PhantomColors.Purple,
                    radius = radius,
                    center = center,
                    style = Stroke(width = with(density) { 2.dp.toPx() })
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        PhantomPrimaryButton(
            text = "Use this photo →",
            loading = isExporting
        ) {
            isExporting = true
            val cropped = exportCircularCrop(
                bitmap = bitmap,
                boxSizePx = boxSizePx,
                baseScale = if (boxSizePx > 0f) max(boxSizePx / bitmap.width, boxSizePx / bitmap.height) else 1f,
                userScale = userScale,
                offset = offset
            )
            isExporting = false
            onCropped(cropped)
        }
    }
}

/**
 * Maps the on-screen crop box (with its current pan/zoom) back onto source
 * bitmap coordinates and renders a square JPEG of that region at
 * [EXPORT_SIZE]. The *editor* shows a circular boundary so the person can see
 * how the avatar will be framed; the exported file itself is a square
 * (same convention as most apps — the circle is applied by the UI that
 * displays the avatar later, not baked into the stored image).
 */
private fun exportCircularCrop(
    bitmap: Bitmap,
    boxSizePx: Float,
    baseScale: Float,
    userScale: Float,
    offset: Offset
): ByteArray {
    val effectiveScale = baseScale * userScale
    val displayedWidth = bitmap.width * effectiveScale
    val displayedHeight = bitmap.height * effectiveScale
    val displayedLeft = (boxSizePx - displayedWidth) / 2f + offset.x
    val displayedTop = (boxSizePx - displayedHeight) / 2f + offset.y

    val srcLeft = (0f - displayedLeft) / effectiveScale
    val srcTop = (0f - displayedTop) / effectiveScale
    val srcRight = (boxSizePx - displayedLeft) / effectiveScale
    val srcBottom = (boxSizePx - displayedTop) / effectiveScale

    val clampedLeft = srcLeft.coerceIn(0f, bitmap.width.toFloat())
    val clampedTop = srcTop.coerceIn(0f, bitmap.height.toFloat())
    val clampedRight = srcRight.coerceIn(0f, bitmap.width.toFloat())
    val clampedBottom = srcBottom.coerceIn(0f, bitmap.height.toFloat())
    val srcSide = max(1f, min(clampedRight - clampedLeft, clampedBottom - clampedTop))

    val output = Bitmap.createBitmap(EXPORT_SIZE, EXPORT_SIZE, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(output)
    val matrix = Matrix().apply {
        val destScale = EXPORT_SIZE / srcSide
        postTranslate(-clampedLeft, -clampedTop)
        postScale(destScale, destScale)
    }
    canvas.drawBitmap(bitmap, matrix, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))

    return ByteArrayOutputStream().use { out ->
        output.compress(Bitmap.CompressFormat.JPEG, 92, out)
        output.recycle()
        out.toByteArray()
    }
}
