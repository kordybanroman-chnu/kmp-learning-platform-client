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
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import rommmmaha.learning_platform_client.domain.catalog.Course
import rommmmaha.learning_platform_client.domain.catalog.CourseOverview
import rommmmaha.learning_platform_client.domain.catalog.LoadCourseOverviewUseCase
import rommmmaha.learning_platform_client.domain.catalog.LoadCoursesPageUseCase

sealed interface CourseOverviewState {
  data object Loading : CourseOverviewState
  data class Loaded(val overview: CourseOverview) : CourseOverviewState
  data object Error : CourseOverviewState
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class CatalogViewModel(
  loadCoursesPage: LoadCoursesPageUseCase,
  private val loadCourseOverview: LoadCourseOverviewUseCase,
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

  private val _overview = MutableStateFlow<CourseOverviewState>(CourseOverviewState.Loading)
  val overview: StateFlow<CourseOverviewState> = _overview.asStateFlow()
  private var overviewJob: Job? = null

  fun search(text: String) {
    _query.value = text
  }

  fun openCourse(courseId: Long) {
    overviewJob?.cancel()
    _overview.value = CourseOverviewState.Loading
    overviewJob = viewModelScope.launch {
      _overview.value = loadCourseOverview(courseId).fold(
        onSuccess = { CourseOverviewState.Loaded(it) },
        onFailure = { CourseOverviewState.Error },
      )
    }
  }

  private companion object {
    const val SEARCH_DEBOUNCE_MS = 300L
  }
}
