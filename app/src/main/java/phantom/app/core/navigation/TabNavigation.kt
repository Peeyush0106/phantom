package phantom.app.core.navigation

import androidx.navigation.*
import androidx.navigation.NavDestination.Companion.hierarchy
import phantom.app.core.designsystem.component.BottomTab

/**
 * Navigates to a bottom-nav tab using the standard save/restore-state
 * pattern, anchored on [Destination.Home] rather than
 * `graph.findStartDestination()`.
 *
 * Why not the graph's declared start destination (the usual recipe): this
 * NavHost's `startDestination` varies with auth state (SignIn, an
 * onboarding step, or Home) and that entry is removed from the back stack
 * via an inclusive `popUpTo` as soon as auth/onboarding completes. Once it's
 * gone, `popUpTo(graph.findStartDestination().id)` silently no-ops instead
 * of popping anything, so tab switches would stop clearing each other's back
 * stacks and grow without bound. `Destination.Home` is always present and
 * reachable by the time the bottom nav is even visible, so it's a stable
 * anchor regardless of how the user got there.
 */
fun NavHostController.navigateToTab(tab: BottomTab) {
    navigate(tab.destination) {
        popUpTo<Destination.Home> { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/**
 * Maps the current back-stack destination to the bottom-nav tab it belongs
 * to, if any. `hasRoute<T>()` is a reified inline function — it needs a
 * compile-time type argument, so this can't be written generically over
 * `BottomTab.entries` (there's no KClass-accepting overload to reflect with
 * at runtime); each tab's membership is checked explicitly instead. Each
 * check walks the destination's `hierarchy`, which includes ancestor nested
 * graphs, so e.g. being on `ProtectResult` (inside the `ProtectGraph` nested
 * graph) still matches `ProtectGraph` and resolves to the Protect tab.
 */
fun NavDestination?.toBottomTabOrNull(): BottomTab? {
    val h = this?.hierarchy ?: return null
    return when {
        h.any { it.hasRoute<Destination.Home>() } -> BottomTab.HOME
        h.any { it.hasRoute<Destination.ProtectGraph>() } -> BottomTab.PROTECT
        h.any { it.hasRoute<Destination.DetectGraph>() } -> BottomTab.DETECT
        h.any { it.hasRoute<Destination.Share>() } -> BottomTab.SHARE
        h.any { it.hasRoute<Destination.ProfileGraph>() } -> BottomTab.PROFILE
        else -> null
    }
}

/**
 * True when the current destination is a tab's own landing screen — where
 * the bottom nav itself is the way to navigate, so the top bar's back arrow
 * would be redundant (and confusing, since there's nowhere further "back" to
 * go within that tab).
 */
fun NavDestination?.isTabRoot(): Boolean {
    val current = this ?: return false
    return current.hasRoute<Destination.Home>() ||
        current.hasRoute<Destination.ProtectGallery>() ||
        current.hasRoute<Destination.DetectGallery>() ||
        current.hasRoute<Destination.Share>() ||
        current.hasRoute<Destination.Profile>()
}
