package phantom.app.feature.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import phantom.app.core.designsystem.component.BrandMark
import phantom.app.core.designsystem.component.ErrorBanner
import phantom.app.core.designsystem.component.PhantomPrimaryButton
import phantom.app.core.designsystem.component.PhantomScreen
import phantom.app.core.designsystem.component.PhantomTextField
import phantom.app.core.designsystem.component.PhantomTextLink
import phantom.app.core.designsystem.theme.PhantomColors

@Composable
fun AuthRoute(
    onAuthenticated: (AuthOutcome) -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.outcome) {
        state.outcome?.let {
            onAuthenticated(it)
            viewModel.consumeOutcome()
        }
    }

    AuthScreen(
        state = state,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onModeToggle = { viewModel.setMode(if (state.mode == AuthMode.SIGN_UP) AuthMode.SIGN_IN else AuthMode.SIGN_UP) },
        onSubmit = viewModel::submit
    )
}

@Composable
private fun AuthScreen(
    state: AuthUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onModeToggle: () -> Unit,
    onSubmit: () -> Unit
) {
    PhantomScreen(scrollable = true) {
        Column(
            Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 480.dp),
            verticalArrangement = Arrangement.Center
        ) {
            BrandMark()
            Spacer(Modifier.height(30.dp))

            Text(
                if (state.mode == AuthMode.SIGN_UP) "Create your account." else "Welcome back.",
                color = PhantomColors.White,
                style = androidx.compose.material3.MaterialTheme.typography.headlineMedium
            )
            Text(
                "Your images. Your boundaries.",
                color = PhantomColors.Muted,
                modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
            )

            PhantomTextField(state.email, onEmailChange, "Email address")
            Spacer(Modifier.height(12.dp))
            PhantomTextField(state.password, onPasswordChange, "Password", isPassword = true)

            ErrorBanner(state.error)

            PhantomPrimaryButton(
                text = if (state.mode == AuthMode.SIGN_UP) "Create account" else "Sign in",
                enabled = state.email.isNotBlank() && state.password.isNotBlank(),
                loading = state.isLoading,
                onClick = onSubmit
            )

            PhantomTextLink(
                text = if (state.mode == AuthMode.SIGN_UP) "Already have an account? Sign in" else "New here? Create an account!",
                modifier = Modifier.align(Alignment.CenterHorizontally),
                onClick = onModeToggle
            )
        }
    }
}
