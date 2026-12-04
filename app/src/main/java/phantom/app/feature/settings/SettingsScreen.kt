package phantom.app.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import phantom.app.core.designsystem.component.PhantomPrimaryButton
import phantom.app.core.designsystem.component.PhantomScreen
import phantom.app.core.designsystem.component.ScreenTitle
import phantom.app.core.designsystem.theme.PhantomColors

@Composable
fun SettingsRoute(
    onBack: () -> Unit,
    onSignedOut: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.signedOut) {
        if (state.signedOut) onSignedOut()
    }

    PhantomScreen(title = "Settings", onBack = onBack) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
            ScreenTitle("Account")
            state.email?.let {
                Text(it, color = PhantomColors.Muted, modifier = Modifier.padding(top = 8.dp, bottom = 24.dp))
            }
            PhantomPrimaryButton("Sign out", onClick = viewModel::signOut)
        }
    }
}
