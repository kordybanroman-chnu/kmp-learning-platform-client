# Learning Platform - клієнт для Android і Desktop (Kotlin Multiplatform)

Клієнт навчальної платформи: студент переглядає каталог курсів, записується на курс і слідкує за статусом запису. Дані курсів надає серверний репозиторій `dotnet-learning-platform`; обрані курси зберігаються в локальній базі Room на пристрої.

UI і логіка написані один раз на Kotlin Multiplatform (Compose Multiplatform) і працюють на Android і Desktop. Різні лише точки входу і кілька платформних функцій.

На цьому етапі виконана лабораторна 11: база Room пройшла три міграції до версії 4, мапери і ViewModel закриті unit-тестами, база даних перевіряється інструментальним тестом на пристрої. Каталог з мережі та збережені курси працюють на одному екрані з нижньою навігацією, старі файли бази відкриваються без втрати даних.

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
│       │       ├── data/          Ktor-мережа, DTO, Room, сховище токенів
│       │       ├── di/            Koin-модуль
│       │       ├── domain/        репозиторії, use cases, збережені курси
│       │       ├── settings/      multiplatform-settings
│       │       ├── theme/         кольори, типографіка, MaterialTheme
│       │       └── ui/            каталог, збережені, онбординг, вхід, adaptive, налаштування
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
- Локальна база: Room 3 у `commonMain`, чотири таблиці `saved_courses`, `course_details`, `course_syllabi`, `course_modules`, DAO на `Flow` і `suspend`. Поточна версія схеми 4, файли 1.json–4.json лежать у `shared/schemas`.
- Міграції: 1→2 додає `categories` з `DEFAULT ''`; 2→3 перейменовує `instructor_name` у `instructor` через `@RenameColumn`; 3→4 переносить `course_details.syllabus` в окрему таблицю `course_syllabi` вручну в `MIGRATION_3_4`. `AutoMigration` описані в `LearningPlatformDatabase`, ручна міграція реєструється в `getRoomDatabase`.
- Зв'язки: `SavedCourseWithDetail` (1:1 з `course_details` і `course_syllabi`) і `SavedCourseWithModules` (1:N) читаються через `@Transaction`-запити. `CourseDetailEntity`, `CourseSyllabusEntity` і `CourseModuleEntity` мають зовнішній ключ на `saved_courses` з `ON DELETE CASCADE`.
- Збереження курсу: сердечко в рядку каталогу і на екрані огляду викликає `toggleSaved`; повторний натиск видаляє рядок. Заповнене сердечко береться з `savedCourseIds`, який читає таблицю через `Flow`. Перед зміною `toggleSaved` перевіряє `isSaved` у базі, тому натиск одразу після старту не перезаписує вже збережений курс.
- Нижня навігація: `HomeTabsScreen` перемикає каталог з мережі та сторінку збережених курсів, яка показує результат `observeCourseWithDetailAndModules()`.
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

Debug-APK важить близько 23 MB: R8 не вмикається, тому dex-файли містять весь Compose, Ktor, Koin і DataStore. Release проходить R8 і `shrinkResources`, тому важить близько 7,6 MB. Обидві збірки включають нативні бібліотеки bundled SQLite. Release підписаний debug-ключем, щоб APK ставився поверх debug-збірки; для публікації в Play потрібен власний ключ.

Desktop-запуск використовує JetBrains Runtime 21 через toolchain у `desktopApp/build.gradle.kts`. На XWayland OpenJDK 21 не передає зміну розміру вікна в AWT, тому контент обрізався або лишав чорні смуги. JBR обробляє resize коректно.

База Desktop лежить у `~/.local/share/LearningPlatformClient/learning_platform.db` (`%APPDATA%` на Windows, `~/Library/Application Support` на macOS). Android зберігає файл у внутрішньому сховищі застосунку. Файл версії 1–3 відкривається на версії 4 через зареєстровані міграції. Щоб почати з порожньої бази, видаліть файл або дані застосунку.

Тестові дані мока: `student1@example.com`, пароль `learning2026`.

Desktop-пакет збирається у `.deb`, `.msi` або `.dmg` через `nativeDistributions`; головний клас `rommmmaha.learning_platform_client.MainKt`.

## Межі

Каталог показує першу сторінку курсу і деталі з полів списку. Пошук, фільтри, запис, оплата, навчання, тести й сертифікати описані в `docs/design/SPEC.md` і в `docs/design/index.html`, але не реалізовані. Запит каталогу йде через авторизований `HttpClient` з Bearer-токеном.

Збережений курс містить поля списку. Опис лежить у `course_syllabi`, тривалість і кількість уроків у `course_details`, модулі в `course_modules`. Ці рядки з'являються після збереження курсу з відкритого огляду, де дані вже завантажені. Відгуки в базу не зберігаються. `categories` лежать одним рядком через кому, `test_id` не зберігається, `saved_at` залишається зайвою щодо JSON колонкою. Історія змін схеми є в `shared/schemas`.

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
| Відкриття після входу | `App.kt`: `HomeKey` показує `HomeTabsScreen`, `SettingsKey` показує налаштування |

## Відповідність лабораторній 9

| Вимога | Де в коді |
| --- | --- |
| room3-runtime 3.0.3, sqlite-bundled 2.7.1, coroutines-core, KSP і плагін room3 | `gradle/libs.versions.toml`, `shared/build.gradle.kts` |
| room3-compiler для кожного target | `shared/build.gradle.kts`: `kspAndroid`, `kspJvm` |
| Схема в `schemas` | `shared/build.gradle.kts`: `room3 { schemaDirectory(...) }`, `shared/schemas/` |
| Три сутності | `data/local/entity/SavedCourseEntity.kt`, `CourseDetailEntity.kt`, `CourseModuleEntity.kt` |
| DAO: insert, delete, observeAll; insert, update, deleteById, observeAll | `SavedCourseDao.kt` (insert, delete, observeAll), `CourseDetailDao.kt` і `CourseModuleDao.kt` (insert, update, deleteById, observeAll) |
| Клас бази, `@ConstructedBy`, `getRoomDatabase` | `data/local/LearningPlatformDatabase.kt` |
| Будівники для Android і Desktop, один екземпляр | `DatabaseBuilder.android.kt`, `DatabaseBuilder.jvm.kt`, `di/AppModule.kt` |
| Зв'язок 1:1 і запит `@Transaction` | `SavedCourseWithDetail`, `observeCourseWithDetail(courseId)` |
| Зв'язок 1:N і запит `@Transaction` | `SavedCourseWithModules`, `observeCourseWithModulesList()` |
| Репозиторій і use cases | `domain/saved/SavedCourses.kt` |
| Нижня навігація з двох сторінок | `ui/home/HomeTabsScreen.kt` |
| Збереження з мережевого списку і повторний натиск | `CatalogViewModel.toggleSaved`, `CatalogScreen.kt`, `CourseDetails.kt` |
| Правильний стан кнопки | `savedCourseIds: StateFlow<Set<Long>>` з таблиці `saved_courses`; `IsCourseSavedUseCase` перевіряє запис перед зміною |
| Сторінка SQL-запиту | `ui/saved/SavedCoursesScreen.kt`, `observeCourseWithDetailAndModules()` |
| Перевірка збереження, зв'язків і видалення | `shared/src/jvmTest/.../SavedCoursesRepositoryTest.kt` |

## Відповідність лабораторній 10

| Вимога | Де в коді |
| --- | --- |
| 1 → 2: обов'язковий стовпець зі значенням за замовчуванням | `SavedCourseEntity.categories` з `@ColumnInfo(defaultValue = "''")`, `LearningPlatformDatabase` version = 2, `AutoMigration(from = 1, to = 2)` |
| 2 → 3: перейменування через `AutoMigrationSpec` | `Migrations.kt`: `Migration2To3` з `@RenameColumn(instructor_name → instructor)`, `AutoMigration(from = 2, to = 3, spec = ...)` |
| 3 → 4: ручна міграція з перенесенням даних | `Migrations.kt`: `MIGRATION_3_4` створює `course_syllabi`, переносить туди `syllabus`, перебудовує `course_details` без цієї колонки, потім `DROP` і `RENAME` |
| Реєстрація ручної міграції | `LearningPlatformDatabase.kt`: `.addMigrations(MIGRATION_3_4)` |
| Схеми 1.json–4.json у Git | `shared/schemas/rommmmaha.learning_platform_client.data.local.LearningPlatformDatabase/` |
| Дані версії 1 видно у версії 4 | `MigrationTest.migrateAll_from1To4`, `MigrationTest.appConfiguration_opensVersion1Database` |
| Збереження id і зв'язків після 3 → 4 | `MigrationTest.migrate3To4_movesSyllabusAndKeepsRelations` перевіряє `course_id`, join із `saved_courses`, `course_syllabi` і модулі |
| Тести кожної міграції | `shared/src/jvmTest/.../MigrationTest.kt`, 5 тестів |
| Перенесений опис у збережених курсах | `CourseSyllabusEntity`, `SavedCourseWithDetail.syllabus`, `SavedCourse.syllabus` |

## Відповідність лабораторній 11

| Вимога | Де в коді |
| --- | --- |
| Unit-тести маперів DTO і сутностей | `CatalogMapperTest`: `CourseDto.toCourse`, мапінг сторінки, огляду, модулів і відгуків у `NetworkCatalogRepository`; `SavedCoursesMapperTest`: `SavedCourseEntity.toCourse` з розбором `categories` і `SavedCourseWithDetailAndModules.toSavedCourse` з сортуванням модулів; `AuthMapperTest`: `AuthSession.toUser`. Мапери мають видимість `internal` |
| Unit-тести ViewModel | `OnboardingViewModelTest`, `AuthViewModelTest`, `CatalogViewModelTest`, `SavedCoursesViewModelTest`, `MainViewModelTest` у `shared/src/jvmTest/.../ui/`; `CoursePagingSourceTest` окремо. Фейки репозиторіїв лежать у `FakeRepositories.kt`, `Main` підміняється на `StandardTestDispatcher` з `kotlinx-coroutines-test` |
| Інструментальний тест бази даних | `androidApp/src/androidTest/.../LearningPlatformDatabaseInstrumentedTest.kt`: вставка курсу з деталями, описом і модулями, читання зв'язків, каскадне видалення, `REPLACE` і `update` через DAO на in-memory Room |
| Запуск тестів | `./gradlew :shared:jvmTest` проходить 53 тести; `./gradlew :androidApp:connectedDebugAndroidTest` запускає інструментальний тест на пристрої або емуляторі |
