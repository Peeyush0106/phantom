package phantom.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import phantom.app.core.designsystem.component.PhantomBottomBar
import phantom.app.core.designsystem.component.PhantomScreen
import phantom.app.core.designsystem.component.PhantomTopBar
import phantom.app.core.designsystem.theme.PhantomColors
import phantom.app.core.designsystem.theme.PhantomTheme
import phantom.app.core.navigation.PhantomNavHost
import phantom.app.core.navigation.RootUiState
import phantom.app.core.navigation.RootViewModel
import phantom.app.core.navigation.isTabRoot
import phantom.app.core.navigation.navigateToTab
import phantom.app.core.navigation.toBottomTabOrNull

/**
 * The app's single root [Scaffold]. Every screen — auth, onboarding, and
 * every tab — shares one persistent PHANTOM top bar, so the brand is always
 * visible. The bottom nav only appears once the current destination belongs
 * to one of the 5 tabs (i.e. after auth/onboarding is complete).
 *
 * Material3's [androidx.compose.material3.TopAppBar] and
 * [androidx.compose.material3.NavigationBar] both apply their standard
 * window-insets padding by default, so the status bar, display cutout /
 * pinhole camera, and gesture-navigation area are all cleared automatically
 * without manual insets code anywhere else in the app.
 */
@Composable
fun PhantomApp(rootViewModel: RootViewModel = hiltViewModel()) {
    val rootState by rootViewModel.state.collectAsState()

    PhantomTheme {
        when (val current = rootState) {
            is RootUiState.Resolving -> {
                Scaffold(
                    topBar = { PhantomTopBar(showBack = false, onBack = {}) },
                    containerColor = PhantomColors.Ink
                ) { innerPadding ->
                    Box(Modifier.fillMaxSize().padding(innerPadding)) { SplashScreen() }
                }
            }
            is RootUiState.Resolved -> {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = backStackEntry?.destination

                val selectedTab = currentDestination.toBottomTabOrNull()
                val showBottomNav = selectedTab != null
                val showBack = navController.previousBackStackEntry != null && !currentDestination.isTabRoot()

                Scaffold(
                    topBar = {
                        PhantomTopBar(showBack = showBack, onBack = { navController.popBackStack() })
                    },
                    bottomBar = {
                        if (showBottomNav && selectedTab != null) {
                            PhantomBottomBar(selected = selectedTab, onSelect = navController::navigateToTab)
                        }
                    },
                    containerColor = PhantomColors.Ink
                ) { innerPadding ->
                    Box(Modifier.fillMaxSize().padding(innerPadding)) {
                        PhantomNavHost(navController = navController, startDestination = current.start)
                    }
                }
            }
        }
    }
}

@Composable
private fun SplashScreen() {
    PhantomScreen {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PhantomColors.Purple)
        }
    }
}
