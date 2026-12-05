package rommmmaha.learning_platform_client.ui.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import rommmmaha.learning_platform_client.domain.saved.ObserveSavedCoursesUseCase
import rommmmaha.learning_platform_client.domain.saved.RemoveSavedCourseUseCase
import rommmmaha.learning_platform_client.domain.saved.SavedCourse

class SavedCoursesViewModel(
  observeSavedCourses: ObserveSavedCoursesUseCase,
  private val removeSavedCourse: RemoveSavedCourseUseCase,
) : ViewModel() {
  val courses: StateFlow<List<SavedCourse>> = observeSavedCourses()
    .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

  fun remove(courseId: Long) {
    viewModelScope.launch {
      removeSavedCourse(courseId)
    }
  }
}
