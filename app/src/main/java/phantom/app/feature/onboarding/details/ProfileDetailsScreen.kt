package phantom.app.feature.onboarding.details

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import phantom.app.core.designsystem.component.ErrorBanner
import phantom.app.core.designsystem.component.PhantomPrimaryButton
import phantom.app.core.designsystem.component.PhantomScreen
import phantom.app.core.designsystem.component.PhantomTextField
import phantom.app.core.designsystem.component.ScreenTitle
import phantom.app.core.designsystem.component.SectionKicker
import androidx.compose.material3.Text
import phantom.app.core.designsystem.theme.PhantomColors

@Composable
fun ProfileDetailsRoute(
    onContinue: () -> Unit,
    viewModel: ProfileDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.saved) {
        if (state.saved) {
            onContinue()
            viewModel.consumeSaved()
        }
    }

    PhantomScreen(scrollable = true) {
        Column(
            Modifier.fillMaxWidth().defaultMinSize(minHeight = 420.dp),
            verticalArrangement = Arrangement.Center
        ) {
            SectionKicker("Step 1")
            ScreenTitle("Tell us about you.")
            Text(
                "This helps people recognize you on PHANTOM.",
                color = PhantomColors.Muted,
                modifier = Modifier.padding(bottom = 22.dp)
            )

            PhantomTextField(state.username, viewModel::onUsernameChange, "Username")
            Spacer(Modifier.height(10.dp))
            PhantomTextField(state.phone, viewModel::onPhoneChange, "Phone number")
            Spacer(Modifier.height(10.dp))
            PhantomTextField(state.bio, viewModel::onBioChange, "Short bio", minLines = 3)

            ErrorBanner(state.error)

            PhantomPrimaryButton(
                "Continue →",
                enabled = state.username.isNotBlank() && state.phone.isNotBlank(),
                loading = state.isLoading,
                onClick = viewModel::save
            )
        }
    }
}
