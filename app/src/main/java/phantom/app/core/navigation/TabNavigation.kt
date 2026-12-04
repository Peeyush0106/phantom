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
 * Every [Destination] in this app is a parameterless `data object`, so
 * Navigation Compose's type-safe routing generates its route string as
 * simply the class's fully-qualified name (there are no fields to encode as
 * path/query segments). That makes plain string equality on
 * [NavDestination.route] a reliable way to ask "is this destination of type
 * T" — and, unlike `hasRoute<T>()`, it only depends on a single stable
 * property that has existed on [NavDestination] since long before type-safe
 * routes, so it isn't sensitive to exactly which navigation-compose version
 * ends up resolved.
 */
private fun routeOf(destination: Destination): String? = destination::class.qualifiedName

/**
 * Maps the current back-stack destination to the bottom-nav tab it belongs
 * to, if any. Walks [NavDestination.hierarchy] (the destination itself plus
 * every ancestor nested graph), so e.g. being on `ProtectResult` — inside
 * the `ProtectGraph` nested graph — still matches `ProtectGraph`'s route and
 * resolves to the Protect tab.
 */
fun NavDestination?.toBottomTabOrNull(): BottomTab? {
    val routes = this?.hierarchy?.mapNotNull { it.route }?.toSet() ?: return null
    return BottomTab.entries.firstOrNull { tab -> routeOf(tab.destination) in routes }
}

/**
 * True when the current destination is a tab's own landing screen — where
 * the bottom nav itself is the way to navigate, so the top bar's back arrow
 * would be redundant (and confusing, since there's nowhere further "back" to
 * go within that tab).
 */
fun NavDestination?.isTabRoot(): Boolean {
    val route = this?.route ?: return false
    return route == routeOf(Destination.Home) ||
        route == routeOf(Destination.ProtectGallery) ||
        route == routeOf(Destination.DetectGallery) ||
        route == routeOf(Destination.Share) ||
        route == routeOf(Destination.Profile)
}
