package rommmmaha.learning_platform_client.ui.auth

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import rommmmaha.learning_platform_client.FakeAuthRepository
import rommmmaha.learning_platform_client.domain.auth.AuthError
import rommmmaha.learning_platform_client.domain.auth.AuthException
import rommmmaha.learning_platform_client.domain.auth.AuthUser
import rommmmaha.learning_platform_client.domain.auth.SignInUseCase

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {
  private val testDispatcher = StandardTestDispatcher()
  private val repo = FakeAuthRepository()

  @BeforeTest
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @AfterTest
  fun tearDown() {
    Dispatchers.resetMain()
  }

  private fun viewModel(): AuthViewModel = AuthViewModel(SignInUseCase(repo))

  private fun AuthViewModel.fillValid() {
    onIntent(AuthIntent.EmailChanged(" student@example.com "))
    onIntent(AuthIntent.PasswordChanged("secret1"))
  }

  @Test
  fun emailAndPasswordChangesUpdateStateAndClearErrors() = runTest(testDispatcher) {
    val vm = viewModel()
    vm.onIntent(AuthIntent.Submit)
    assertEquals(EmailError.Required, vm.state.value.emailError)

    vm.onIntent(AuthIntent.EmailChanged("a@b.c"))

    assertEquals("a@b.c", vm.state.value.email)
    assertNull(vm.state.value.emailError)

    vm.onIntent(AuthIntent.PasswordChanged("secret1"))

    assertEquals("secret1", vm.state.value.password)
    assertNull(vm.state.value.passwordError)
  }

  @Test
  fun togglePasswordVisibilityFlipsFlag() = runTest(testDispatcher) {
    val vm = viewModel()

    vm.onIntent(AuthIntent.TogglePasswordVisibility)
    assertTrue(vm.state.value.isPasswordVisible)

    vm.onIntent(AuthIntent.TogglePasswordVisibility)
    assertFalse(vm.state.value.isPasswordVisible)
  }

  @Test
  fun submitWithEmptyFieldsShowsRequiredErrorsAndSkipsRepo() = runTest(testDispatcher) {
    val vm = viewModel()

    vm.onIntent(AuthIntent.Submit)
    advanceUntilIdle()

    assertEquals(EmailError.Required, vm.state.value.emailError)
    assertEquals(PasswordError.Required, vm.state.value.passwordError)
    assertFalse(vm.state.value.isSubmitting)
    assertNull(repo.lastEmail)
  }

  @Test
  fun submitWithInvalidEmailShowsInvalidError() = runTest(testDispatcher) {
    val vm = viewModel()
    vm.onIntent(AuthIntent.EmailChanged("not-an-email"))
    vm.onIntent(AuthIntent.PasswordChanged("secret1"))

    vm.onIntent(AuthIntent.Submit)
    advanceUntilIdle()

    assertEquals(EmailError.Invalid, vm.state.value.emailError)
    assertNull(repo.lastEmail)
  }

  @Test
  fun submitWithShortPasswordShowsTooShortError() = runTest(testDispatcher) {
    val vm = viewModel()
    vm.onIntent(AuthIntent.EmailChanged("a@b.c"))
    vm.onIntent(AuthIntent.PasswordChanged("123"))

    vm.onIntent(AuthIntent.Submit)
    advanceUntilIdle()

    assertEquals(PasswordError.TooShort, vm.state.value.passwordError)
    assertNull(repo.lastEmail)
  }

  @Test
  fun submitSuccessSignsInWithTrimmedEmail() = runTest(testDispatcher) {
    repo.signInResult = Result.success(AuthUser("9", "student@example.com", "Student"))
    val vm = viewModel()
    vm.fillValid()

    vm.onIntent(AuthIntent.Submit)
    advanceUntilIdle()

    assertTrue(vm.state.value.isSignedIn)
    assertFalse(vm.state.value.isSubmitting)
    assertEquals("student@example.com", repo.lastEmail)
    assertEquals("secret1", repo.lastPassword)
  }

  @Test
  fun submitInvalidCredentialsEmitsErrorEffect() = runTest(testDispatcher) {
    repo.signInResult = Result.failure(AuthException(AuthError.InvalidCredentials()))
    val vm = viewModel()
    vm.fillValid()
    val effect = async { vm.effects.first() }

    vm.onIntent(AuthIntent.Submit)
    advanceUntilIdle()

    assertEquals(AuthEffect.ShowError(SignInError.InvalidCredentials), effect.await())
    assertFalse(vm.state.value.isSignedIn)
    assertFalse(vm.state.value.isSubmitting)
  }

  @Test
  fun submitNetworkErrorEmitsNetworkEffect() = runTest(testDispatcher) {
    repo.signInResult = Result.failure(AuthException(AuthError.Network))
    val vm = viewModel()
    vm.fillValid()
    val effect = async { vm.effects.first() }

    vm.onIntent(AuthIntent.Submit)
    advanceUntilIdle()

    assertEquals(AuthEffect.ShowError(SignInError.Network), effect.await())
  }
}
