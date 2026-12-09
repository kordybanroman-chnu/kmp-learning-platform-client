package rommmmaha.learning_platform_client.ui.onboarding

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import rommmmaha.learning_platform_client.FakeOnboardingRepository
import rommmmaha.learning_platform_client.domain.onboarding.CompleteOnboardingUseCase

class OnboardingViewModelTest {

  private fun viewModel(repo: FakeOnboardingRepository) =
    OnboardingViewModel(CompleteOnboardingUseCase(repo))

  @Test
  fun initialStateIsFirstPage() {
    val state = viewModel(FakeOnboardingRepository()).state.value

    assertEquals(0, state.page)
    assertEquals(ONBOARDING_PAGE_COUNT, state.pageCount)
    assertFalse(state.isFinished)
    assertFalse(state.isLastPage)
  }

  @Test
  fun pageChangedUpdatesPageWithinRange() {
    val vm = viewModel(FakeOnboardingRepository())

    vm.onIntent(OnboardingIntent.PageChanged(2))

    assertEquals(2, vm.state.value.page)
    assertFalse(vm.state.value.isLastPage)
  }

  @Test
  fun pageChangedToLastPageMarksLastPage() {
    val vm = viewModel(FakeOnboardingRepository())

    vm.onIntent(OnboardingIntent.PageChanged(ONBOARDING_PAGE_COUNT - 1))

    assertTrue(vm.state.value.isLastPage)
  }

  @Test
  fun pageChangedOutOfRangeIsIgnored() {
    val vm = viewModel(FakeOnboardingRepository())

    vm.onIntent(OnboardingIntent.PageChanged(ONBOARDING_PAGE_COUNT))
    vm.onIntent(OnboardingIntent.PageChanged(-1))

    assertEquals(0, vm.state.value.page)
  }

  @Test
  fun skipCompletesOnboardingOnce() {
    val repo = FakeOnboardingRepository()
    val vm = viewModel(repo)

    vm.onIntent(OnboardingIntent.Skip)
    vm.onIntent(OnboardingIntent.Finish)

    assertTrue(vm.state.value.isFinished)
    assertEquals(listOf(true), repo.setCompletedCalls)
    assertTrue(repo.stored)
  }

  @Test
  fun finishCompletesOnboarding() {
    val repo = FakeOnboardingRepository()
    val vm = viewModel(repo)

    vm.onIntent(OnboardingIntent.Finish)

    assertTrue(vm.state.value.isFinished)
    assertEquals(listOf(true), repo.setCompletedCalls)
  }
}
