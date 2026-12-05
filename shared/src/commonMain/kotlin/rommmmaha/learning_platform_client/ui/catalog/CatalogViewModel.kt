package rommmmaha.learning_platform_client.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import rommmmaha.learning_platform_client.domain.catalog.Course
import rommmmaha.learning_platform_client.domain.catalog.CourseOverview
import rommmmaha.learning_platform_client.domain.catalog.LoadCourseOverviewUseCase
import rommmmaha.learning_platform_client.domain.catalog.LoadCoursesPageUseCase
import rommmmaha.learning_platform_client.domain.saved.IsCourseSavedUseCase
import rommmmaha.learning_platform_client.domain.saved.ObserveSavedIdsUseCase
import rommmmaha.learning_platform_client.domain.saved.RemoveSavedCourseUseCase
import rommmmaha.learning_platform_client.domain.saved.SaveCourseUseCase

sealed interface CourseOverviewState {
  data object Loading : CourseOverviewState
  data class Loaded(val overview: CourseOverview) : CourseOverviewState
  data object Error : CourseOverviewState
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class CatalogViewModel(
  loadCoursesPage: LoadCoursesPageUseCase,
  private val loadCourseOverview: LoadCourseOverviewUseCase,
  observeSavedIds: ObserveSavedIdsUseCase,
  private val isCourseSaved: IsCourseSavedUseCase,
  private val saveCourse: SaveCourseUseCase,
  private val removeSavedCourse: RemoveSavedCourseUseCase,
) : ViewModel() {
  private val _query = MutableStateFlow("")
  val query: StateFlow<String> = _query.asStateFlow()

  val courses: Flow<PagingData<Course>> = _query
    .debounce(SEARCH_DEBOUNCE_MS)
    .flatMapLatest { text ->
      Pager(
        config = PagingConfig(
          pageSize = COURSE_PAGE_SIZE,
          initialLoadSize = COURSE_PAGE_SIZE,
          enablePlaceholders = false,
        ),
        pagingSourceFactory = {
          CoursePagingSource(loadCoursesPage, text.trim().takeIf { it.isNotEmpty() })
        },
      ).flow
    }
    .cachedIn(viewModelScope)

  val savedCourseIds: StateFlow<Set<Long>> = observeSavedIds()
    .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

  private val _overview = MutableStateFlow<CourseOverviewState>(CourseOverviewState.Loading)
  val overview: StateFlow<CourseOverviewState> = _overview.asStateFlow()
  private var overviewJob: Job? = null
  private var overviewCourseId: Long? = null
  private val toggleMutex = Mutex()

  fun search(text: String) {
    _query.value = text
  }

  fun openCourse(courseId: Long) {
    overviewJob?.cancel()
    overviewCourseId = courseId
    _overview.value = CourseOverviewState.Loading
    overviewJob = viewModelScope.launch {
      _overview.value = loadCourseOverview(courseId).fold(
        onSuccess = { CourseOverviewState.Loaded(it) },
        onFailure = { CourseOverviewState.Error },
      )
    }
  }

  fun toggleSaved(course: Course) {
    viewModelScope.launch {
      toggleMutex.withLock {
        if (isCourseSaved(course.id)) {
          removeSavedCourse(course.id)
        } else {
          val loaded = _overview.value as? CourseOverviewState.Loaded
          saveCourse(course, loaded?.overview?.takeIf { overviewCourseId == course.id })
        }
      }
    }
  }

  private companion object {
    const val SEARCH_DEBOUNCE_MS = 300L
  }
}
