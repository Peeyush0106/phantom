package phantom.app.feature.onboarding.picture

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
import phantom.app.core.designsystem.component.PhantomScreen
import phantom.app.core.designsystem.component.ScreenTitle
import phantom.app.core.designsystem.component.SectionKicker
import phantom.app.core.designsystem.theme.PhantomColors

@Composable
fun ProfilePictureRoute(
    viewModel: ProfilePictureViewModel,
    onPhotoReady: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadGallery() }

    PhantomScreen {
        Column(Modifier.fillMaxSize()) {
            SectionKicker("Final onboarding step")
            ScreenTitle("Choose your profile picture")
            Text("Pick a photo. This step can't be skipped.", color = PhantomColors.Muted)
            Spacer(Modifier.height(12.dp))

            MediaGrid(
                media = state.media,
                selected = state.selected,
                onSelect = { item -> viewModel.select(item, onReady = onPhotoReady) },
                modifier = Modifier.weight(1f)
            )

            ErrorBanner(state.error)
        }
    }
}
