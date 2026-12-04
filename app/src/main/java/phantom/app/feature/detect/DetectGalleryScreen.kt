package phantom.app.feature.detect

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import phantom.app.core.designsystem.component.ErrorBanner
import phantom.app.core.designsystem.component.MediaGrid
import phantom.app.core.designsystem.component.PhantomPrimaryButton
import phantom.app.core.designsystem.component.PhantomScreen
import phantom.app.core.designsystem.theme.PhantomColors

@Composable
fun DetectGalleryRoute(
    viewModel: DetectViewModel,
    onBack: () -> Unit,
    onInspected: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadGallery() }
    LaunchedEffect(state.report) {
        if (state.report != null) onInspected()
    }

    PhantomScreen(title = "Choose an image", onBack = onBack) {
        Column(Modifier.fillMaxSize()) {
            Text("Select one photograph to inspect.", color = PhantomColors.Muted)
            Spacer(Modifier.height(12.dp))

            MediaGrid(
                media = state.media,
                selected = state.selected,
                onSelect = viewModel::select,
                modifier = Modifier.weight(1f)
            )

            ErrorBanner(state.error)

            PhantomPrimaryButton(
                "Inspect image →",
                enabled = state.selected != null,
                loading = state.isInspecting,
                onClick = viewModel::inspect
            )
        }
    }
}
