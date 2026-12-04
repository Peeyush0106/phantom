package phantom.app.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import coil.compose.AsyncImage
import phantom.app.core.designsystem.component.PhantomPrimaryButton
import phantom.app.core.designsystem.component.PhantomScreen
import phantom.app.core.designsystem.theme.PhantomColors

@Composable
fun ProfileRoute(
    onEditProfile: () -> Unit,
    onSignedOut: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.signedOut) {
        if (state.signedOut) onSignedOut()
    }

    // The NavHost keeps this screen's composition alive while Edit Profile is
    // on top of it, so a plain LaunchedEffect(Unit) would only fire once and
    // miss edits made there. Refresh explicitly whenever this screen resumes.
    val currentOnResume = rememberUpdatedState(viewModel::refresh)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) currentOnResume.value()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    PhantomScreen {
        Column(Modifier.fillMaxSize().padding(top = 16.dp)) {
            val profile = state.profile

            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (profile?.profilePhotoURL != null) {
                    AsyncImage(
                        model = profile.profilePhotoURL,
                        contentDescription = "Profile photo",
                        modifier = Modifier.size(96.dp).clip(CircleShape)
                    )
                } else {
                    Column(
                        Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(PhantomColors.Panel),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = PhantomColors.Purple)
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    profile?.username?.takeIf { it.isNotBlank() }?.let { "@$it" } ?: "Your profile",
                    color = PhantomColors.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                profile?.email?.takeIf { it.isNotBlank() }?.let {
                    Text(it, color = PhantomColors.Muted, modifier = Modifier.padding(top = 2.dp))
                }
            }

            Spacer(Modifier.height(28.dp))

            ProfileInfoRow(label = "Phone", value = profile?.phone?.takeIf { it.isNotBlank() } ?: "Not set")
            ProfileInfoRow(label = "Bio", value = profile?.bio?.takeIf { it.isNotBlank() } ?: "Not set")

            Spacer(Modifier.height(20.dp))

            OutlinedButton(
                onClick = onEditProfile,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PhantomColors.Purple)
            ) {
                Text("Edit profile", fontWeight = FontWeight.Bold)
            }

            // Pushes sign-out to the bottom of the screen regardless of how
            // much account info is above it.
            Spacer(Modifier.weight(1f))

            PhantomPrimaryButton(
                text = "Sign out",
                onClick = viewModel::signOut
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(PhantomColors.Panel)
            .padding(14.dp)
            .padding(top = 2.dp)
    ) {
        Text(label.uppercase(), color = PhantomColors.Muted, style = MaterialTheme.typography.labelSmall)
        Text(value, color = PhantomColors.White, modifier = Modifier.padding(top = 4.dp))
    }
    Spacer(Modifier.height(10.dp))
}
