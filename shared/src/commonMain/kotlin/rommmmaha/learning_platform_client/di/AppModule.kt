package rommmmaha.learning_platform_client.di

import com.russhwolf.settings.Settings
import io.ktor.client.HttpClient
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import androidx.room3.RoomDatabase
import rommmmaha.learning_platform_client.data.auth.TokenStore
import rommmmaha.learning_platform_client.data.local.LearningPlatformDatabase
import rommmmaha.learning_platform_client.data.local.getRoomDatabase
import rommmmaha.learning_platform_client.data.network.AuthApi
import rommmmaha.learning_platform_client.data.network.CatalogApi
import rommmmaha.learning_platform_client.data.network.KtorAuthApi
import rommmmaha.learning_platform_client.data.network.KtorCatalogApi
import rommmmaha.learning_platform_client.data.network.createAuthedHttpClient
import rommmmaha.learning_platform_client.data.network.createPlainHttpClient
import rommmmaha.learning_platform_client.domain.auth.AuthRepository
import rommmmaha.learning_platform_client.domain.auth.IsAuthorizedUseCase
import rommmmaha.learning_platform_client.domain.auth.NetworkAuthRepository
import rommmmaha.learning_platform_client.domain.auth.RefreshSessionUseCase
import rommmmaha.learning_platform_client.domain.auth.SignInUseCase
import rommmmaha.learning_platform_client.domain.auth.SignOutUseCase
import rommmmaha.learning_platform_client.domain.catalog.CatalogRepository
import rommmmaha.learning_platform_client.domain.catalog.LoadCourseOverviewUseCase
import rommmmaha.learning_platform_client.domain.catalog.LoadCoursesPageUseCase
import rommmmaha.learning_platform_client.domain.catalog.NetworkCatalogRepository
import rommmmaha.learning_platform_client.domain.onboarding.CompleteOnboardingUseCase
import rommmmaha.learning_platform_client.domain.onboarding.IsOnboardingCompletedUseCase
import rommmmaha.learning_platform_client.domain.onboarding.OnboardingRepository
import rommmmaha.learning_platform_client.domain.onboarding.RestartOnboardingUseCase
import rommmmaha.learning_platform_client.domain.onboarding.SettingsOnboardingRepository
import rommmmaha.learning_platform_client.domain.saved.IsCourseSavedUseCase
import rommmmaha.learning_platform_client.domain.saved.ObserveSavedCourseUseCase
import rommmmaha.learning_platform_client.domain.saved.ObserveSavedCoursesUseCase
import rommmmaha.learning_platform_client.domain.saved.ObserveSavedIdsUseCase
import rommmmaha.learning_platform_client.domain.saved.RemoveSavedCourseUseCase
import rommmmaha.learning_platform_client.domain.saved.RoomSavedCoursesRepository
import rommmmaha.learning_platform_client.domain.saved.SaveCourseUseCase
import rommmmaha.learning_platform_client.domain.saved.SavedCoursesRepository
import rommmmaha.learning_platform_client.platform.API_BASE_URL
import rommmmaha.learning_platform_client.settings.UserSettings
import rommmmaha.learning_platform_client.ui.auth.AuthViewModel
import rommmmaha.learning_platform_client.ui.catalog.CatalogViewModel
import rommmmaha.learning_platform_client.ui.main.MainViewModel
import rommmmaha.learning_platform_client.ui.onboarding.OnboardingViewModel
import rommmmaha.learning_platform_client.ui.saved.SavedCoursesViewModel

fun appModule(
  settings: Settings,
  tokenStore: TokenStore,
  databaseBuilder: RoomDatabase.Builder<LearningPlatformDatabase>,
) = module {
  single { UserSettings(settings) }
  single { tokenStore }
  single<OnboardingRepository> { SettingsOnboardingRepository(get()) }
  single<AuthApi> { KtorAuthApi(createPlainHttpClient(), API_BASE_URL) }
  single<HttpClient> { createAuthedHttpClient(get(), get()) }
  single<AuthRepository> { NetworkAuthRepository(get(), get()) }
  single<CatalogApi> { KtorCatalogApi(get(), API_BASE_URL) }
  single<CatalogRepository> { NetworkCatalogRepository(get()) }
  single { getRoomDatabase(databaseBuilder) }
  single { get<LearningPlatformDatabase>().savedCourseDao() }
  single { get<LearningPlatformDatabase>().courseDetailDao() }
  single { get<LearningPlatformDatabase>().courseSyllabusDao() }
  single { get<LearningPlatformDatabase>().courseModuleDao() }
  single<SavedCoursesRepository> { RoomSavedCoursesRepository(get(), get(), get(), get(), get()) }

  factory { IsOnboardingCompletedUseCase(get()) }
  factory { CompleteOnboardingUseCase(get()) }
  factory { RestartOnboardingUseCase(get()) }
  factory { SignInUseCase(get()) }
  factory { SignOutUseCase(get()) }
  factory { IsAuthorizedUseCase(get()) }
  factory { RefreshSessionUseCase(get()) }
  factory { LoadCoursesPageUseCase(get()) }
  factory { LoadCourseOverviewUseCase(get()) }
  factory { ObserveSavedCoursesUseCase(get()) }
  factory { ObserveSavedCourseUseCase(get()) }
  factory { ObserveSavedIdsUseCase(get()) }
  factory { IsCourseSavedUseCase(get()) }
  factory { SaveCourseUseCase(get()) }
  factory { RemoveSavedCourseUseCase(get()) }

  viewModel { MainViewModel(get(), get(), get()) }
  viewModel { OnboardingViewModel(get()) }
  viewModel { AuthViewModel(get()) }
  viewModel { CatalogViewModel(get(), get(), get(), get(), get(), get()) }
  viewModel { SavedCoursesViewModel(get(), get()) }
}
