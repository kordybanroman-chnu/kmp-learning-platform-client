package rommmmaha.learning_platform_client.ui.main

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import rommmmaha.learning_platform_client.FakeAuthRepository
import rommmmaha.learning_platform_client.FakeOnboardingRepository
import rommmmaha.learning_platform_client.domain.auth.AuthUser
import rommmmaha.learning_platform_client.domain.auth.RefreshSessionUseCase
import rommmmaha.learning_platform_client.domain.onboarding.IsOnboardingCompletedUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {
  private val testDispatcher = StandardTestDispatcher()

  @BeforeTest
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @AfterTest
  fun tearDown() {
    Dispatchers.resetMain()
  }

  private fun viewModel(onboarding: FakeOnboardingRepository, auth: FakeAuthRepository) =
    MainViewModel(
      isOnboardingCompleted = IsOnboardingCompletedUseCase(onboarding),
      authRepository = auth,
      refreshSession = RefreshSessionUseCase(auth),
    )

  @Test
  fun incompleteOnboardingStartsAtOnboarding() = runTest(testDispatcher) {
    val auth = FakeAuthRepository(user = AuthUser("1", "a@b.c", "User"))
    val vm = viewModel(FakeOnboardingRepository(completed = false), auth)

    assertEquals(StartDestination.Onboarding, vm.start.value)

    advanceUntilIdle()

    assertEquals(StartDestination.Onboarding, vm.start.value)
    assertEquals(1, auth.refreshCalls)
  }

  @Test
  fun completedOnboardingWithoutUserStartsAtAuth() = runTest(testDispatcher) {
    val auth = FakeAuthRepository(user = null)
    val vm = viewModel(FakeOnboardingRepository(completed = true), auth)

    assertEquals(StartDestination.Auth, vm.start.value)

    advanceUntilIdle()

    assertEquals(StartDestination.Auth, vm.start.value)
  }

  @Test
  fun completedOnboardingWithUserStartsAtHome() = runTest(testDispatcher) {
    val auth = FakeAuthRepository(user = AuthUser("1", "a@b.c", "User"))
    val vm = viewModel(FakeOnboardingRepository(completed = true), auth)

    assertEquals(StartDestination.Home, vm.start.value)

    advanceUntilIdle()

    assertEquals(StartDestination.Home, vm.start.value)
  }

  @Test
  fun authorizationChangeSwitchesBetweenAuthAndHome() = runTest(testDispatcher) {
    val auth = FakeAuthRepository(user = null)
    val vm = viewModel(FakeOnboardingRepository(completed = true), auth)
    advanceUntilIdle()
    assertEquals(StartDestination.Auth, vm.start.value)

    auth.authorized.value = true
    advanceUntilIdle()
    assertEquals(StartDestination.Home, vm.start.value)

    auth.authorized.value = false
    advanceUntilIdle()
    assertEquals(StartDestination.Auth, vm.start.value)
  }
}
