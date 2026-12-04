package phantom.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import phantom.app.core.designsystem.component.PhantomScreen
import phantom.app.core.designsystem.theme.PhantomColors
import phantom.app.core.designsystem.theme.PhantomTheme
import phantom.app.core.navigation.PhantomNavHost
import phantom.app.core.navigation.RootUiState
import phantom.app.core.navigation.RootViewModel

@Composable
fun PhantomApp(rootViewModel: RootViewModel = hiltViewModel()) {
    val state by rootViewModel.state.collectAsState()

    PhantomTheme {
        when (val current = state) {
            is RootUiState.Resolving -> SplashScreen()
            is RootUiState.Resolved -> {
                val navController = rememberNavController()
                PhantomNavHost(navController = navController, startDestination = current.start)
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
