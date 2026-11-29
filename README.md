# Learning Platform - клієнт для Android і Desktop (Kotlin Multiplatform)

Клієнт навчальної платформи: студент переглядає каталог курсів, записується на курс і слідкує за статусом запису. Дані надає серверний репозиторій `dotnet-learning-platform`; власної бази даних клієнт не має.

UI і логіка написані один раз на Kotlin Multiplatform (Compose Multiplatform) і працюють на Android і Desktop. Різні лише точки входу і кілька платформних функцій.

На цьому етапі виконана лабораторна 8: після входу відкривається каталог курсів зі списком на Paging 3. Compact показує список і деталі курсу окремими станами, expanded тримає обидві панелі поруч.

## Структура

```text
/
├── androidApp/    точка входу Android
├── desktopApp/    точка входу Desktop
├── docs/design/
│   ├── index.html  макети всіх екранів у compact і expanded
│   └── SPEC.md     специфікація дизайну
├── shared/
│   └── src/
│       ├── commonMain/
│       │   ├── composeResources/  рядки uk/en і шрифти Inter
│       │   └── kotlin/.../
│       │       ├── data/          Ktor-мережа, DTO, сховище токенів
│       │       ├── di/            Koin-модуль
│       │       ├── domain/        репозиторії та use cases
│       │       ├── settings/      multiplatform-settings
│       │       ├── theme/         кольори, типографіка, MaterialTheme
│       │       └── ui/            каталог, онбординг, вхід, adaptive, налаштування
│       ├── androidMain/  actual-реалізації для Android
│       └── jvmMain/      actual-реалізації для Desktop
└── gradle/        версії залежностей
```

`androidApp` і `desktopApp` містять лише точки входу. Екрани, навігація, DI і логіка лежать у `shared`.

## Що вже є

- Navigation 3: `NavDisplay` і `NavBackStack` на KMP-бібліотеці з AndroidX runtime. Стартовий екран залежить від прапорця онбордингу і стану авторизації: онбординг, вхід або головний екран.
- Koin: `di/AppModule.kt`, `KoinApplication` у `App.kt`, ViewModel-и на кожен NavEntry через `lifecycle-viewmodel-navigation3`.
- MVI онбордингу: `OnboardingContract`, `OnboardingViewModel`, `CompleteOnboardingUseCase`, `SettingsOnboardingRepository`. Чотири слайди: каталог, запис і оплата, навчання, тести й сертифікат.
- Екран входу: MVI з ефектами, валідація пошти і пароля, показ пароля, клавіатурні дії Next і Done. Помилки мережі й логіну показуються снекбаром через `AuthEffect.ShowError`.
- Мережевий стек: `data/network/AuthApi` з DTO `LoginRequest`, `RefreshRequest`, `AuthResponse`, `ProblemDetails`, `KtorAuthApi` на `HttpClient` з `ContentNegotiation` і `Logging`. Базовий URL: `https://learning-platform.r0ma.top`.
- Авторизований клієнт: `HttpClient` з плагіном `Auth` і Bearer-токенами. При `401` клієнт викликає `POST /api/auth/refresh` і повторює запит.
- Токени: сесія з `accessToken`, `refreshToken` і часом закінчення лежить у `TokenStore` на KSafe. Android: `KSafe(context)` з Keystore. Desktop: `KSafe()` з програмним ключем (`ksafe.jvm.keyVault=software` у `main.kt`), бо без розблокованого OS keyring KSafe відмовляється писати і сесія не зберігалася.
- Автооновлення: `NetworkAuthRepository.refreshIfNeeded()` перевіряє термін дії перед відображенням і оновлює сесію через `refresh`. Помилка оновлення очищає токени і повертає застосунок на екран входу. Стартовий екран береться з наявності збереженої сесії, а оновлення йде до підписки на стан авторизації, тому чинна сесія не показує форму входу.
- Каталог як головний екран: `Pager` із `PagingConfig(pageSize = 10, initialLoadSize = 10, enablePlaceholders = false)`, `CoursePagingSource` бере ключ сторінки, ставить `nextKey` з `hasNext` і повертає `LoadResult.Error` на помилку. Потік віддається через `cachedIn(viewModelScope)`. Пошук передає `search` у запит і створює новий `Pager` після 300 мс без введення.
- Список курсу: `collectAsLazyPagingItems()`, `LazyColumn` з `itemKey { it.id }`, повідомлення з кнопкою «Повторити» на помилку. Шапка з пошуком закріплена над списком, кнопка з іконкою викликає `refresh()`; на Android те саме робить свайп вниз (`PullToRefreshBox`, на Desktop вимкнений, бо колесо миші спрацьовувало як свайп). Індикатор показує оновлення і довантаження сторінок.
- Список-деталі: compact показує список, вибір курсу замінює його деталями з кнопкою «Назад»; expanded ділить екран на панель списку і панель деталей.
- Огляд курсу: опис і тривалість з `/api/courses/{id}`, програма з `/api/courses/{id}/program`, рейтинг і відгуки з `/api/reviews`. Картка ціни має кнопку «Записатися», яка поки не робить запиту.
- Екран налаштувань відкривається з каталогу: тема, мова, повторний онбординг, вихід. Вихід очищає токени через `SignOutUseCase` і веде на екран входу. Стан зберігається через multiplatform-settings.
- Адаптивна розмітка: `ui/adaptive/WindowWidthClass.kt` переводить `WindowSizeClass` у Compact або Expanded; Expanded вмикається від 600 dp. Compact тримає колонку до 600 dp, Expanded показує дві панелі для онбордингу, входу й каталогу. Клас вікна перераховується при зміні розміру вікна.
- Новий стиль: зелена палітра, картки з радіусом 16, типографіка Inter, сегментовані перемикачі, онбординг з ілюстраціями. Світла, темна і системна тема; системну ознаку «темно» дає `isSystemInDarkTheme()`.
- Іконка застосунку: біла «L» на зеленій плитці; адаптивна іконка Android з монохромним шаром для Themed icons.
- Локалізація українською та англійською без перезапуску застосунку.
- Логування через kermit з тегом `LearningPlatform` і Ktor `Logging`.

Динамічні кольори Material You і палітра KDE у темі не застосовуються: кольори завжди беруться з палітри застосунку.

## Запуск

Застосунок працює з деплоєним API `https://learning-platform.r0ma.top`. Локальний мок для запуску не потрібен.

```bash
./gradlew :androidApp:assembleDebug
./gradlew :androidApp:assembleRelease
./gradlew :desktopApp:run
```

Debug-APK важить близько 18 MB: R8 не вмикається, тому 15 dex-файлів містять весь Compose, Ktor, Koin і DataStore. Release проходить R8 і `shrinkResources`, тому важить близько 2,8 MB. Release підписаний debug-ключем, щоб APK ставився поверх debug-збірки; для публікації в Play потрібен власний ключ.

Desktop-запуск використовує JetBrains Runtime 21 через toolchain у `desktopApp/build.gradle.kts`. На XWayland OpenJDK 21 не передає зміну розміру вікна в AWT, тому контент обрізався або лишав чорні смуги. JBR обробляє resize коректно.

Тестові дані мока: `student1@example.com`, пароль `learning2026`.

Desktop-пакет збирається у `.deb`, `.msi` або `.dmg` через `nativeDistributions`; головний клас `rommmmaha.learning_platform_client.MainKt`.

## Межі

Каталог показує першу сторінку курсу і деталі з полів списку. Пошук, фільтри, запис, оплата, навчання, тести й сертифікати описані в `docs/design/SPEC.md` і в `docs/design/index.html`, але не реалізовані. Запит каталогу йде через авторизований `HttpClient` з Bearer-токеном.

## Відповідність лабораторній 6

| Вимога | Де в коді |
| --- | --- |
| Ktor | `gradle/libs.versions.toml`, `data/network/ApiClient.kt`, `data/network/AuthApi.kt` |
| KSafe | `data/auth/TokenStore.kt`, `App.kt`, точки входу |
| Мережевий стек авторизації | `data/network/`, `domain/auth/Auth.kt` |
| Токени в безпечному сховищі | `data/auth/Session.kt`, `data/auth/TokenStore.kt` |
| Автооновлення токенів | `Auth` плагін у `ApiClient.kt`, `refreshIfNeeded()` у `NetworkAuthRepository`, запуск у `MainViewModel` |
| MVI екрана авторизації | `ui/auth/AuthContract.kt`, `ui/auth/AuthViewModel.kt`, `ui/auth/AuthScreen.kt` |
| Обробка помилок і снекбар | `AuthEffect.ShowError`, `SnackbarHost` у `AuthScreen.kt` |
| Головний екран і перехід після входу | `ui/home/HomeScreen.kt`, `App.kt` |
| Навігація за ознакою авторизації | `ui/main/MainViewModel.kt`, `App.kt` |

## Відповідність лабораторній 7

| Вимога | Де в коді |
| --- | --- |
| `WindowSizeClass` | `ui/adaptive/WindowWidthClass.kt`, `org.jetbrains.compose.material3.adaptive:adaptive` у `libs.versions.toml` |
| Compact | вікна до 599 dp: онбординг тримає колонку до 600 dp, форма входу до 400 dp; обидва екрани без навігації; `CompactOnboarding` і `CompactAuth` |
| Expanded | від 600 dp дві панелі: ілюстрація і текст в онбордингу, брендова панель і форма у вході; `ExpandedOnboarding` і `ExpandedAuth` |
| Онбординг | `ui/onboarding/OnboardingScreen.kt`: compact гортає сторінку через `HorizontalPager`; expanded має дві синхронні каруселі, ілюстрація і текст рухаються в межах своїх панелей, шапка й кнопка стоять |
| Вхід | `ui/auth/AuthScreen.kt`: спільні поля, окремі compact і expanded розкладки |
| Перебудова при зміні вікна | `currentWindowWidthClass()` читає `WindowAdaptiveInfo` і перераховується під час resize |

## Відповідність лабораторній 8

| Вимога | Де в коді |
| --- | --- |
| `paging-common` і `paging-compose` у commonMain | `gradle/libs.versions.toml`, `shared/build.gradle.kts` |
| Метод API однієї сторінки | `data/network/CatalogApi.kt`: `GET /api/courses?page=&pageSize=` |
| Елементи й ознака наступної сторінки | `CoursePageResponse`: `items` і `hasNext` |
| Репозиторій як suspend-функція з `Result` | `domain/catalog/Catalog.kt`: `CatalogRepository.courses(page, pageSize)` |
| Use case і DI | `LoadCoursesPageUseCase`, `di/AppModule.kt` |
| `PagingSource` | `ui/catalog/CoursePagingSource.kt`: ключ сторінки, `nextKey` з `hasNext`, `getRefreshKey` |
| `Pager` і `cachedIn` | `ui/catalog/CatalogViewModel.kt` |
| Список зі стабільними ключами | `ui/catalog/CatalogScreen.kt`: `collectAsLazyPagingItems()`, `itemKey { it.id }` |
| Пошук | `CatalogViewModel`: `debounce(300)` і `flatMapLatest`, параметр `search` у `CatalogApi` |
| Стани refresh і append | індикатори в `CatalogScreen.kt`, `retry()` і `refresh()` |
| Список-деталі | `CourseList` і `CourseDetails`, дві панелі на expanded |
| Огляд курсу | `LoadCourseOverviewUseCase`, `CourseDetails.kt`: опис, програма модулів, відгуки |
| Відкриття після входу | `App.kt`: `HomeKey` показує `CatalogScreen`, `SettingsKey` показує налаштування |
