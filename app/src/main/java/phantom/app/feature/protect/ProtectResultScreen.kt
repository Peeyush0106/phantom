package phantom.app.feature.protect

import androidx.compose.foundation.layout.Arrangement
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
import phantom.app.core.designsystem.component.PhantomPrimaryButton
import phantom.app.core.designsystem.component.PhantomScreen
import phantom.app.core.designsystem.component.PhantomTextLink
import phantom.app.core.designsystem.component.ScreenTitle
import phantom.app.core.designsystem.component.SectionKicker
import phantom.app.core.designsystem.theme.PhantomColors

@Composable
fun ProtectResultRoute(
    viewModel: ProtectViewModel,
    onDone: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.savedToGallery) {
        if (state.savedToGallery) {
            viewModel.consumeSaved()
            viewModel.reset()
            onDone()
        }
    }

    PhantomScreen {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
            SectionKicker("Process complete")
            ScreenTitle("Protected copy created.")
            Text(
                "Experimental perturbation only. Not guaranteed to prevent AI editing or re-identification.",
                color = PhantomColors.Muted
            )
            Spacer(Modifier.height(20.dp))

            ErrorBanner(state.error)

            PhantomPrimaryButton("Save protected copy", onClick = viewModel::saveProtectedCopy)
            PhantomTextLink("Back to home") {
                viewModel.reset()
                onDone()
            }
        }
    }
}
