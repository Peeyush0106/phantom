package phantom.app.core.designsystem.component

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import phantom.app.core.designsystem.theme.PhantomColors
import phantom.app.core.navigation.Destination

/**
 * The single, persistent app bar every screen shares — auth, onboarding and
 * every tab alike — so the PHANTOM wordmark is always visible. It renders a
 * back chevron when [showBack] is true; otherwise just the brand.
 *
 * Material3's [TopAppBar] applies [TopAppBarDefaults.windowInsets] (status
 * bar + display cutout) by default, so this automatically clears the status
 * bar, camera cutout/pinhole, and similar top overlays without any manual
 * insets code in individual screens.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhantomTopBar(showBack: Boolean, onBack: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                "◈  PHANTOM",
                color = PhantomColors.White,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleLarge
            )
        },
        navigationIcon = {
            if (showBack) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = PhantomColors.Purple
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = PhantomColors.Ink,
            titleContentColor = PhantomColors.White,
            navigationIconContentColor = PhantomColors.Purple
        )
    )
}

enum class BottomTab(val label: String, val icon: ImageVector, val destination: Destination) {
    HOME("Home", Icons.Filled.Home, Destination.Home),
    PROTECT("Protect", Icons.Filled.Shield, Destination.ProtectGraph),
    DETECT("Detect", Icons.Filled.Search, Destination.DetectGraph),
    SHARE("Share", Icons.Filled.Share, Destination.Share),
    PROFILE("Profile", Icons.Filled.Person, Destination.ProfileGraph)
}

/**
 * Material3 [NavigationBar] applies navigation-bar-height insets
 * automatically, so this clears 3-button nav, gesture nav, and similar
 * bottom overlays without manual insets handling per screen.
 */
@Composable
fun PhantomBottomBar(selected: BottomTab, onSelect: (BottomTab) -> Unit) {
    NavigationBar(containerColor = PhantomColors.Ink) {
        BottomTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                icon = { Icon(tab.icon, contentDescription = tab.label, modifier = androidx.compose.ui.Modifier.size(24.dp)) },
                label = { Text(tab.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PhantomColors.Ink,
                    selectedTextColor = PhantomColors.Purple,
                    indicatorColor = PhantomColors.Purple,
                    unselectedIconColor = PhantomColors.Muted,
                    unselectedTextColor = PhantomColors.Muted
                )
            )
        }
    }
}
