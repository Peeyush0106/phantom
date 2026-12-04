package phantom.app.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import phantom.app.core.designsystem.component.BrandMark
import phantom.app.core.designsystem.component.PhantomScreen
import phantom.app.core.designsystem.component.ScreenTitle
import phantom.app.core.designsystem.component.SectionKicker
import phantom.app.core.designsystem.theme.PhantomColors

@Composable
fun HomeRoute(
    onProtectImages: () -> Unit,
    onDetector: () -> Unit,
    onSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    HomeScreen(
        username = state.profile?.username,
        onProtectImages = onProtectImages,
        onDetector = onDetector,
        onSettings = onSettings
    )
}

@Composable
private fun HomeScreen(
    username: String?,
    onProtectImages: () -> Unit,
    onDetector: () -> Unit,
    onSettings: () -> Unit
) {
    PhantomScreen(
        actions = {
            IconButton(onClick = onSettings) {
                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = PhantomColors.Purple)
            }
        }
    ) {
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            BrandMark()
            username?.let {
                Text("@$it", color = PhantomColors.Muted, modifier = Modifier.padding(top = 12.dp))
            }

            Spacer(Modifier.height(18.dp))
            SectionKicker("Image intelligence")
            ScreenTitle("Your images.\nYour boundaries.")
            Text(
                "A private workspace for image protection and provenance inspection.",
                color = PhantomColors.Muted
            )

            Spacer(Modifier.height(26.dp))

            HomeAction(Icons.Default.Shield, "Protect Images", "Apply experimental pixel perturbations", onClick = onProtectImages)
            HomeAction(Icons.Default.Search, "AI Image Detector", "Inspect metadata and provenance indicators", onClick = onDetector)
            HomeAction(Icons.Default.Share, "File Sharing", "Coming soon", enabled = false) {}
        }
    }
}

@Composable
private fun HomeAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(PhantomColors.Panel)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (enabled) PhantomColors.Purple else PhantomColors.Muted,
            modifier = Modifier.padding(end = 14.dp)
        )
        Column(Modifier.weight(1f)) {
            Text(title, color = if (enabled) PhantomColors.White else PhantomColors.Muted, fontWeight = FontWeight.Bold)
            Text(subtitle, color = PhantomColors.Muted, style = MaterialTheme.typography.bodySmall)
        }
        if (!enabled) {
            Text("SOON", color = PhantomColors.Muted, style = MaterialTheme.typography.labelSmall)
        }
    }
}
