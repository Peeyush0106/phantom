package phantom.app.core.navigation

import kotlinx.serialization.Serializable

/**
 * Every screen PHANTOM can navigate to, expressed as serializable types rather
 * than string routes. Navigation Compose 2.8+ resolves these to routes and
 * arguments automatically, so there is no hand-rolled route-string parsing
 * anywhere in the app.
 */
sealed interface Destination {

    // ---- Authentication -------------------------------------------------
    @Serializable data object SignIn : Destination
    @Serializable data object SignUp : Destination

    // ---- Onboarding -------------------------------------------------------
    @Serializable data object ProfileDetails : Destination
    @Serializable data object Walkthrough : Destination
    @Serializable data object Permissions : Destination
    @Serializable data object ProfilePicture : Destination
    @Serializable data object CropEditor : Destination

    // ---- Home / Share --------------------------------------------------------
    @Serializable data object Home : Destination
    @Serializable data object Share : Destination

    // ---- Profile (nested graph) ---------------------------------------------
    @Serializable data object ProfileGraph : Destination
    @Serializable data object Profile : Destination
    @Serializable data object EditProfile : Destination

    // ---- Image Protection (nested graph) ----------------------------------
    @Serializable data object ProtectGraph : Destination
    @Serializable data object ProtectGallery : Destination
    @Serializable data object ProtectResult : Destination

    // ---- AI Image Detector (nested graph) ----------------------------------
    @Serializable data object DetectGraph : Destination
    @Serializable data object DetectGallery : Destination
    @Serializable data object DetectReport : Destination
}
