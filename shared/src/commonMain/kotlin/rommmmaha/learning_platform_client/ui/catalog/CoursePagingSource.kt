package rommmmaha.learning_platform_client.ui.catalog

import androidx.paging.PagingSource
import androidx.paging.PagingState
import rommmmaha.learning_platform_client.domain.catalog.Course
import rommmmaha.learning_platform_client.domain.catalog.LoadCoursesPageUseCase

internal const val COURSE_PAGE_SIZE = 10

private const val FIRST_PAGE = 1

class CoursePagingSource(
  private val loadCoursesPage: LoadCoursesPageUseCase,
  private val search: String? = null,
) : PagingSource<Int, Course>() {
  override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Course> {
    val page = params.key ?: FIRST_PAGE
    return loadCoursesPage(page, COURSE_PAGE_SIZE, search).fold(
      onSuccess = { result ->
        LoadResult.Page(
          data = result.courses,
          prevKey = if (page == FIRST_PAGE) null else page - 1,
          nextKey = if (result.hasNext) page + 1 else null,
        )
      },
      onFailure = { error -> LoadResult.Error(error) },
    )
  }

  override fun getRefreshKey(state: PagingState<Int, Course>): Int? =
    state.anchorPosition?.let { anchor ->
      val page = state.closestPageToPosition(anchor)
      page?.prevKey?.plus(1) ?: page?.nextKey?.minus(1)
    }
}
