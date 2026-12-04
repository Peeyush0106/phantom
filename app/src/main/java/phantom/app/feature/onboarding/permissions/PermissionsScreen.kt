package phantom.app.feature.onboarding.permissions

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import phantom.app.core.designsystem.component.ErrorBanner
import phantom.app.core.designsystem.component.PhantomPrimaryButton
import phantom.app.core.designsystem.component.PhantomScreen
import phantom.app.core.designsystem.component.PhantomTextLink
import phantom.app.core.designsystem.component.ScreenTitle
import phantom.app.core.designsystem.component.SectionKicker
import phantom.app.core.designsystem.theme.PhantomColors

@Composable
fun PermissionsRoute(
    onGranted: () -> Unit,
    onSignOut: () -> Unit,
    viewModel: PermissionsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    val permissions = remember {
        when {
            Build.VERSION.SDK_INT >= 34 -> arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO,
                Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
            )
            Build.VERSION.SDK_INT >= 33 -> arrayOf(
                Manifest.permission.READ_MEDIA_IMAGES,
                Manifest.permission.READ_MEDIA_VIDEO
            )
            else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val full = result[Manifest.permission.READ_MEDIA_IMAGES] == true &&
            (Build.VERSION.SDK_INT < 33 || result[Manifest.permission.READ_MEDIA_VIDEO] == true)
        viewModel.onPermissionResult(full)
    }

    LaunchedEffect(state.granted) {
        if (state.granted) {
            onGranted()
            viewModel.consumeGranted()
        }
    }

    LaunchedEffect(state.signedOut) {
        if (state.signedOut) onSignOut()
    }

    PhantomScreen {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
            SectionKicker("Step 3")
            ScreenTitle("Allow photo & video access")
            Text(
                "PHANTOM needs access to your media library to set your profile picture and unlock image tools. Without full access, features remain disabled.",
                color = PhantomColors.Muted,
                modifier = Modifier.padding(vertical = 16.dp)
            )

            ErrorBanner(state.error)

            PhantomPrimaryButton("Grant access") { launcher.launch(permissions) }

            PhantomTextLink("Open app settings") {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                }
                context.startActivity(intent)
            }

            PhantomTextLink("Sign out", onClick = viewModel::signOut)
        }
    }
}
