package phantom.app.feature.auth

import com.google.firebase.auth.FirebaseUser
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.assertEquals
import phantom.app.data.model.Profile
import phantom.app.data.repository.AuthRepository
import phantom.app.data.repository.ProfileRepository

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private lateinit var authRepository: AuthRepository
    private lateinit var profileRepository: ProfileRepository
    private lateinit var viewModel: AuthViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        authRepository = mockk()
        profileRepository = mockk()
        viewModel = AuthViewModel(authRepository, profileRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `sign in with completed onboarding routes to home`() = runTest {
        val user = mockk<FirebaseUser>()
        every { user.uid } returns "uid-1"
        coEvery { authRepository.signIn("a@b.com", "secret") } returns user
        coEvery { profileRepository.profile("uid-1") } returns Profile(uid = "uid-1", onboardingComplete = true)

        viewModel.onEmailChange("a@b.com")
        viewModel.onPasswordChange("secret")
        viewModel.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(AuthOutcome.Home, viewModel.state.value.outcome)
    }

    @Test
    fun `sign up with no profile yet routes to onboarding`() = runTest {
        val user = mockk<FirebaseUser>()
        every { user.uid } returns "uid-2"
        coEvery { authRepository.signUp("new@user.com", "secret") } returns user
        coEvery { profileRepository.ensureUserDocument("uid-2", "new@user.com") } returns Unit
        coEvery { profileRepository.profile("uid-2") } returns Profile(uid = "uid-2", onboardingComplete = false)

        viewModel.setMode(AuthMode.SIGN_UP)
        viewModel.onEmailChange("new@user.com")
        viewModel.onPasswordChange("secret")
        viewModel.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(AuthOutcome.Onboarding, viewModel.state.value.outcome)
    }

    @Test
    fun `failed sign in surfaces an error instead of an outcome`() = runTest {
        coEvery { authRepository.signIn(any(), any()) } throws IllegalStateException("bad credentials")

        viewModel.onEmailChange("a@b.com")
        viewModel.onPasswordChange("wrong")
        viewModel.submit()
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals("bad credentials", viewModel.state.value.error)
        assertEquals(null, viewModel.state.value.outcome)
    }
}
