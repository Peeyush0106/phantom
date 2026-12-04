package phantom.app.feature.profile

import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import phantom.app.core.designsystem.component.ErrorBanner
import phantom.app.core.designsystem.component.PhantomPrimaryButton
import phantom.app.core.designsystem.component.PhantomScreen
import phantom.app.core.designsystem.component.PhantomTextField
import phantom.app.core.designsystem.component.ScreenTitle
import phantom.app.core.designsystem.theme.PhantomColors

@Composable
fun EditProfileRoute(
    onSaved: () -> Unit,
    viewModel: EditProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.saved) {
        if (state.saved) {
            onSaved()
            viewModel.consumeSaved()
        }
    }

    // scrollable = true: this screen has text fields, so the content scrolls
    // and shifts above the on-screen keyboard rather than being hidden by it.
    PhantomScreen(scrollable = true) {
        Spacer(Modifier.height(16.dp))
        ScreenTitle("Edit profile")
        Text(
            "Update how you appear across PHANTOM.",
            color = PhantomColors.Muted,
            modifier = Modifier.padding(top = 6.dp, bottom = 22.dp)
        )

        PhantomTextField(state.username, viewModel::onUsernameChange, "Username", enabled = !state.isLoading)
        Spacer(Modifier.height(10.dp))
        PhantomTextField(state.phone, viewModel::onPhoneChange, "Phone number", enabled = !state.isLoading)
        Spacer(Modifier.height(10.dp))
        PhantomTextField(state.bio, viewModel::onBioChange, "Short bio", minLines = 3, enabled = !state.isLoading)

        ErrorBanner(state.error)

        PhantomPrimaryButton(
            text = "Save changes",
            enabled = state.username.isNotBlank() && !state.isLoading,
            loading = state.isSaving,
            onClick = viewModel::save
        )

        Spacer(Modifier.height(24.dp))
    }
}
