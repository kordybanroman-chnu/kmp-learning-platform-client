package rommmmaha.learning_platform_client.ui.catalog

import androidx.paging.PagingSource
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import rommmmaha.learning_platform_client.FakeCatalogRepository
import rommmmaha.learning_platform_client.domain.catalog.Course
import rommmmaha.learning_platform_client.domain.catalog.CoursePage
import rommmmaha.learning_platform_client.domain.catalog.LoadCoursesPageUseCase

class CoursePagingSourceTest {

  private fun course(id: Long) = Course(
    id = id,
    title = "Course $id",
    instructor = "Instructor",
    categories = emptyList(),
    price = 0.0,
    seats = 1,
    rating = 0.0,
    reviewCount = 0,
  )

  private fun source(repo: FakeCatalogRepository, search: String? = null) =
    CoursePagingSource(LoadCoursesPageUseCase(repo), search)

  @Test
  fun firstPageHasNoPrevKeyAndNextKeyWhenHasNext() = runBlocking {
    val repo = FakeCatalogRepository().apply {
      pageResult = Result.success(CoursePage(listOf(course(1)), hasNext = true))
    }

    val result = source(repo).load(PagingSource.LoadParams.Refresh(key = null, loadSize = COURSE_PAGE_SIZE, placeholdersEnabled = false))

    assertTrue(result is PagingSource.LoadResult.Page)
    assertEquals(listOf(1L), result.data.map { it.id })
    assertNull(result.prevKey)
    assertEquals(2, result.nextKey)
    assertEquals(1, repo.lastPage)
    assertEquals(COURSE_PAGE_SIZE, repo.lastPageSize)
  }

  @Test
  fun laterPageHasPrevKeyAndNoNextKeyAtEnd() = runBlocking {
    val repo = FakeCatalogRepository().apply {
      pageResult = Result.success(CoursePage(listOf(course(2)), hasNext = false))
    }

    val result = source(repo).load(PagingSource.LoadParams.Append(key = 3, loadSize = COURSE_PAGE_SIZE, placeholdersEnabled = false))

    assertTrue(result is PagingSource.LoadResult.Page)
    assertEquals(2, result.prevKey)
    assertNull(result.nextKey)
    assertEquals(3, repo.lastPage)
  }

  @Test
  fun searchIsPassedToRepository() = runBlocking {
    val repo = FakeCatalogRepository()

    source(repo, search = "kot").load(PagingSource.LoadParams.Refresh(key = null, loadSize = COURSE_PAGE_SIZE, placeholdersEnabled = false))

    assertEquals("kot", repo.lastSearch)
  }

  @Test
  fun failureReturnsErrorResult() = runBlocking {
    val repo = FakeCatalogRepository().apply {
      pageResult = Result.failure(IllegalStateException("boom"))
    }

    val result = source(repo).load(PagingSource.LoadParams.Refresh(key = null, loadSize = COURSE_PAGE_SIZE, placeholdersEnabled = false))

    assertTrue(result is PagingSource.LoadResult.Error)
    assertEquals("boom", result.throwable.message)
  }
}
