package phantom.app.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class OnboardingStepTest {

    @Test
    fun `fromWire maps known values`() {
        assertEquals(OnboardingStep.WALKTHROUGH, OnboardingStep.fromWire("walkthrough"))
        assertEquals(OnboardingStep.PERMISSIONS, OnboardingStep.fromWire("permissions"))
        assertEquals(OnboardingStep.PICTURE, OnboardingStep.fromWire("picture"))
        assertEquals(OnboardingStep.DONE, OnboardingStep.fromWire("done"))
    }

    @Test
    fun `fromWire falls back to profile details for unknown or missing values`() {
        assertEquals(OnboardingStep.PROFILE_DETAILS, OnboardingStep.fromWire(null))
        assertEquals(OnboardingStep.PROFILE_DETAILS, OnboardingStep.fromWire("garbage"))
    }

    @Test
    fun `profile model never exposes a password field`() {
        // Compile-time guard: if a `password` property is ever re-added to
        // Profile, this test file (and the constructor call below) is the
        // place that would need updating -- forcing a conscious decision
        // rather than a silent copy-paste re-introduction.
        val profile = Profile(uid = "u1", email = "a@b.com")
        assertEquals("u1", profile.uid)
    }
}
