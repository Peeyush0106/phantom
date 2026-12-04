package phantom.app.feature.protect

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import phantom.app.core.designsystem.component.ScreenTitle
import phantom.app.core.designsystem.theme.PhantomColors

@Composable
fun ProtectGalleryRoute(
    viewModel: ProtectViewModel,
    onProtected: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadGallery() }
    LaunchedEffect(state.protectedBytes) {
        if (state.protectedBytes != null) onProtected()
    }

    PhantomScreen {
        Column(Modifier.fillMaxSize().padding(top = 12.dp)) {
            ScreenTitle("Choose an image")
            Text(
                "Select one photograph to process.",
                color = PhantomColors.Muted,
                modifier = Modifier.padding(top = 6.dp)
            )
            Spacer(Modifier.height(12.dp))

            MediaGrid(
                media = state.media,
                selected = state.selected,
                onSelect = viewModel::select,
                modifier = Modifier.weight(1f)
            )

            ErrorBanner(state.error)

            PhantomPrimaryButton(
                "Protect image →",
                enabled = state.selected != null,
                loading = state.isProcessing,
                onClick = viewModel::protect
            )
        }
    }
}
