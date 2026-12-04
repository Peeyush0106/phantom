package phantom.app.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import phantom.app.core.designsystem.component.BottomTab
import phantom.app.feature.auth.AuthOutcome
import phantom.app.feature.auth.AuthRoute
import phantom.app.feature.detect.DetectGalleryRoute
import phantom.app.feature.detect.DetectReportRoute
import phantom.app.feature.detect.DetectViewModel
import phantom.app.feature.home.HomeRoute
import phantom.app.feature.onboarding.details.ProfileDetailsRoute
import phantom.app.feature.onboarding.permissions.PermissionsRoute
import phantom.app.feature.onboarding.picture.CropEditorRoute
import phantom.app.feature.onboarding.picture.ProfilePictureRoute
import phantom.app.feature.onboarding.picture.ProfilePictureViewModel
import phantom.app.feature.onboarding.walkthrough.WalkthroughRoute
import phantom.app.feature.profile.EditProfileRoute
import phantom.app.feature.profile.ProfileRoute
import phantom.app.feature.protect.ProtectGalleryRoute
import phantom.app.feature.protect.ProtectResultRoute
import phantom.app.feature.protect.ProtectViewModel
import phantom.app.feature.share.ShareRoute

private const val ANIM_MS = 260

private val enter: AnimatedContentTransitionScope<*>.() -> androidx.compose.animation.EnterTransition = {
    slideInHorizontally(tween(ANIM_MS)) { it / 4 } + fadeIn(tween(ANIM_MS))
}
private val exit: AnimatedContentTransitionScope<*>.() -> androidx.compose.animation.ExitTransition = {
    slideOutHorizontally(tween(ANIM_MS)) { -it / 4 } + fadeOut(tween(ANIM_MS))
}
private val popEnter: AnimatedContentTransitionScope<*>.() -> androidx.compose.animation.EnterTransition = {
    slideInHorizontally(tween(ANIM_MS)) { -it / 4 } + fadeIn(tween(ANIM_MS))
}
private val popExit: AnimatedContentTransitionScope<*>.() -> androidx.compose.animation.ExitTransition = {
    slideOutHorizontally(tween(ANIM_MS)) { it / 4 } + fadeOut(tween(ANIM_MS))
}

@Composable
fun PhantomNavHost(
    navController: NavHostController,
    startDestination: Destination
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = enter,
        exitTransition = exit,
        popEnterTransition = popEnter,
        popExitTransition = popExit
    ) {
        // ---- Authentication -------------------------------------------------
        composable<Destination.SignIn> {
            AuthRoute(onAuthenticated = { outcome ->
                val target = if (outcome is AuthOutcome.Home) Destination.Home else Destination.ProfileDetails
                navController.navigate(target) {
                    popUpTo<Destination.SignIn> { inclusive = true }
                }
            })
        }

        // ---- Onboarding -------------------------------------------------------
        composable<Destination.ProfileDetails> {
            ProfileDetailsRoute(onContinue = {
                navController.navigate(Destination.Walkthrough) {
                    popUpTo<Destination.ProfileDetails> { inclusive = true }
                }
            })
        }

        composable<Destination.Walkthrough> {
            WalkthroughRoute(onFinished = {
                navController.navigate(Destination.Permissions) {
                    popUpTo<Destination.Walkthrough> { inclusive = true }
                }
            })
        }

        composable<Destination.Permissions> {
            PermissionsRoute(
                onGranted = {
                    navController.navigate(Destination.ProfilePicture) {
                        popUpTo<Destination.Permissions> { inclusive = true }
                    }
                },
                onSignOut = { navController.navigateToSignOut() }
            )
        }

        composable<Destination.ProfilePicture> { backStackEntry ->
            val vm: ProfilePictureViewModel = hiltViewModel(backStackEntry)
            ProfilePictureRoute(
                viewModel = vm,
                onPhotoReady = { navController.navigate(Destination.CropEditor) }
            )
        }

        composable<Destination.CropEditor> { backStackEntry ->
            // Scoped to the *previous* (ProfilePicture) back stack entry so the
            // decoded bitmap and selection survive this navigation hop.
            val parentEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Destination.ProfilePicture)
            }
            val vm: ProfilePictureViewModel = hiltViewModel(parentEntry)
            CropEditorRoute(
                viewModel = vm,
                onConfirmed = {
                    navController.navigate(Destination.Home) {
                        popUpTo<Destination.ProfileDetails> { inclusive = true }
                    }
                }
            )
        }

        // ---- Home -----------------------------------------------------------------
        composable<Destination.Home> {
            HomeRoute(
                onProtectImages = { navController.navigateToTab(BottomTab.PROTECT) },
                onDetector = { navController.navigateToTab(BottomTab.DETECT) },
                onShare = { navController.navigateToTab(BottomTab.SHARE) }
            )
        }

        // ---- Share ------------------------------------------------------------------
        composable<Destination.Share> {
            ShareRoute()
        }

        // ---- Profile (nested graph) -----------------------------------------------
        navigation<Destination.ProfileGraph>(startDestination = Destination.Profile) {
            composable<Destination.Profile> {
                ProfileRoute(
                    onEditProfile = { navController.navigate(Destination.EditProfile) },
                    onSignedOut = { navController.navigateToSignOut() }
                )
            }
            composable<Destination.EditProfile> {
                EditProfileRoute(onSaved = { navController.popBackStack() })
            }
        }

        // ---- Image Protection (nested graph, shared ViewModel) -----------------
        navigation<Destination.ProtectGraph>(startDestination = Destination.ProtectGallery) {
            composable<Destination.ProtectGallery> { backStackEntry ->
                val parentEntry = remember(backStackEntry) { navController.getBackStackEntry(Destination.ProtectGraph) }
                val vm: ProtectViewModel = hiltViewModel(parentEntry)
                ProtectGalleryRoute(
                    viewModel = vm,
                    onProtected = { navController.navigate(Destination.ProtectResult) }
                )
            }
            composable<Destination.ProtectResult> { backStackEntry ->
                val parentEntry = remember(backStackEntry) { navController.getBackStackEntry(Destination.ProtectGraph) }
                val vm: ProtectViewModel = hiltViewModel(parentEntry)
                ProtectResultRoute(
                    viewModel = vm,
                    onDone = {
                        navController.navigate(Destination.Home) {
                            popUpTo<Destination.ProtectGraph> { inclusive = true }
                        }
                    }
                )
            }
        }

        // ---- AI Image Detector (nested graph, shared ViewModel) -----------------
        navigation<Destination.DetectGraph>(startDestination = Destination.DetectGallery) {
            composable<Destination.DetectGallery> { backStackEntry ->
                val parentEntry = remember(backStackEntry) { navController.getBackStackEntry(Destination.DetectGraph) }
                val vm: DetectViewModel = hiltViewModel(parentEntry)
                DetectGalleryRoute(
                    viewModel = vm,
                    onInspected = { navController.navigate(Destination.DetectReport) }
                )
            }
            composable<Destination.DetectReport> { backStackEntry ->
                val parentEntry = remember(backStackEntry) { navController.getBackStackEntry(Destination.DetectGraph) }
                val vm: DetectViewModel = hiltViewModel(parentEntry)
                DetectReportRoute(
                    viewModel = vm,
                    onDone = {
                        navController.navigate(Destination.Home) {
                            popUpTo<Destination.DetectGraph> { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

/** Signs out and clears the whole back stack down to a fresh sign-in screen. */
private fun NavHostController.navigateToSignOut() {
    // Firebase sign-out itself is triggered by the calling ViewModel; this just
    // resets navigation state so no onboarding/home screens remain reachable
    // with the back button.
    navigate(Destination.SignIn) {
        popUpTo(graph.id) { inclusive = true }
    }
}
