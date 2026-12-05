package rommmmaha.learning_platform_client.ui.catalog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationEventHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rommmmaha.learning_platform_client.domain.catalog.Course
import rommmmaha.learning_platform_client.platform.supportsPullToRefresh
import rommmmaha.learning_platform_client.ui.adaptive.WindowWidthClass
import rommmmaha.learning_platform_client.ui.adaptive.currentWindowWidthClass
import rommmmaha.learning_platform_client.ui.components.AppCard

import kmp_learning_platform_client.shared.generated.resources.Res
import kmp_learning_platform_client.shared.generated.resources.catalog_detail_placeholder
import kmp_learning_platform_client.shared.generated.resources.catalog_empty
import kmp_learning_platform_client.shared.generated.resources.catalog_empty_hint
import kmp_learning_platform_client.shared.generated.resources.catalog_error
import kmp_learning_platform_client.shared.generated.resources.catalog_no_results
import kmp_learning_platform_client.shared.generated.resources.catalog_refresh
import kmp_learning_platform_client.shared.generated.resources.catalog_retry
import kmp_learning_platform_client.shared.generated.resources.catalog_search
import kmp_learning_platform_client.shared.generated.resources.catalog_settings
import kmp_learning_platform_client.shared.generated.resources.catalog_subtitle
import kmp_learning_platform_client.shared.generated.resources.catalog_title
import kmp_learning_platform_client.shared.generated.resources.saved_course_remove
import kmp_learning_platform_client.shared.generated.resources.saved_course_save

@Composable
fun CatalogScreen(
  onOpenSettings: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: CatalogViewModel = koinViewModel(),
) {
  val lazyItems = viewModel.courses.collectAsLazyPagingItems()
  val query by viewModel.query.collectAsState()
  val overview by viewModel.overview.collectAsState()
  val savedIds by viewModel.savedCourseIds.collectAsState()
  var selected by remember { mutableStateOf<Course?>(null) }
  val backState = rememberNavigationEventState(NavigationEventInfo.None)
  NavigationEventHandler(
    state = backState,
    isBackEnabled = selected != null,
    onBackCompleted = { selected = null },
  )
  val expanded = currentWindowWidthClass() == WindowWidthClass.Expanded
  val selectCourse: (Course) -> Unit = { course ->
    selected = course
    viewModel.openCourse(course.id)
  }

  if (expanded) {
    Row(
      modifier = modifier.fillMaxSize(),
    ) {
      CourseList(
        lazyItems = lazyItems,
        query = query,
        savedIds = savedIds,
        onQueryChange = viewModel::search,
        onOpenSettings = onOpenSettings,
        onSelect = selectCourse,
        onToggleSaved = viewModel::toggleSaved,
        modifier = Modifier
          .weight(0.42f)
          .fillMaxHeight(),
      )
      VerticalDivider()
      Box(
        modifier = Modifier
          .weight(0.58f)
          .fillMaxHeight(),
      ) {
        val course = selected
        if (course == null) {
          Text(
            text = stringResource(Res.string.catalog_detail_placeholder),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.Center),
          )
        } else {
          CourseDetails(
            course = course,
            state = overview,
            isSaved = course.id in savedIds,
            onToggleSaved = { viewModel.toggleSaved(course) },
            onRetry = { viewModel.openCourse(course.id) },
          )
        }
      }
    }
  } else {
    val course = selected
    if (course == null) {
      CourseList(
        lazyItems = lazyItems,
        query = query,
        savedIds = savedIds,
        onQueryChange = viewModel::search,
        onOpenSettings = onOpenSettings,
        onSelect = selectCourse,
        onToggleSaved = viewModel::toggleSaved,
        modifier = modifier.fillMaxSize(),
      )
    } else {
      CourseDetails(
        course = course,
        state = overview,
        isSaved = course.id in savedIds,
        onToggleSaved = { viewModel.toggleSaved(course) },
        onBack = { selected = null },
        onRetry = { viewModel.openCourse(course.id) },
        modifier = modifier.fillMaxSize(),
      )
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CourseList(
  lazyItems: LazyPagingItems<Course>,
  query: String,
  savedIds: Set<Long>,
  onQueryChange: (String) -> Unit,
  onOpenSettings: () -> Unit,
  onSelect: (Course) -> Unit,
  onToggleSaved: (Course) -> Unit,
  modifier: Modifier = Modifier,
) {
  val refreshState = lazyItems.loadState.refresh
  Column(modifier = modifier) {
    CatalogHeader(
      query = query,
      onQueryChange = onQueryChange,
      onOpenSettings = onOpenSettings,
      onRefresh = { lazyItems.refresh() },
    )
    PullToRefreshBox(
      isRefreshing = refreshState is LoadState.Loading,
      onRefresh = { lazyItems.refresh() },
      enabled = supportsPullToRefresh,
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
    ) {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        if (refreshState is LoadState.Error && lazyItems.itemCount > 0) {
          item(key = "refresh_error") {
            MessageRow(
              title = stringResource(Res.string.catalog_error),
              onRetry = lazyItems::retry,
            )
          }
        }
        when {
          refreshState is LoadState.Error && lazyItems.itemCount == 0 ->
            item(key = "error") {
              MessageRow(
                title = stringResource(Res.string.catalog_error),
                onRetry = lazyItems::retry,
              )
            }
          lazyItems.itemCount == 0 && refreshState is LoadState.NotLoading ->
            item(key = "empty") {
              if (query.isBlank()) {
                MessageRow(
                  title = stringResource(Res.string.catalog_empty),
                  hint = stringResource(Res.string.catalog_empty_hint),
                )
              } else {
                MessageRow(title = stringResource(Res.string.catalog_no_results))
              }
            }
        }
        items(
          count = lazyItems.itemCount,
          key = lazyItems.itemKey { course -> course.id },
        ) { index ->
          lazyItems[index]?.let { course ->
            CourseRow(
              course = course,
              isSaved = course.id in savedIds,
              onClick = { onSelect(course) },
              onToggleSaved = { onToggleSaved(course) },
            )
          }
        }
        when (val appendState = lazyItems.loadState.append) {
          is LoadState.Loading ->
            item(key = "append") {
              LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
          is LoadState.Error ->
            item(key = "append_error") {
              MessageRow(
                title = stringResource(Res.string.catalog_error),
                onRetry = lazyItems::retry,
              )
            }
          else -> Unit
        }
      }
    }
  }
}

@Composable
private fun CatalogHeader(
  query: String,
  onQueryChange: (String) -> Unit,
  onOpenSettings: () -> Unit,
  onRefresh: () -> Unit,
) {
  Column(
    modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(Res.string.catalog_title),
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = stringResource(Res.string.catalog_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      IconButton(onClick = onOpenSettings) {
        Icon(
          imageVector = Icons.Filled.Settings,
          contentDescription = stringResource(Res.string.catalog_settings),
        )
      }
    }
    Spacer(Modifier.height(12.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
      OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.weight(1f),
        placeholder = { Text(stringResource(Res.string.catalog_search)) },
        leadingIcon = {
          Icon(imageVector = Icons.Filled.Search, contentDescription = null)
        },
        singleLine = true,
      )
      Spacer(Modifier.size(8.dp))
      OutlinedIconButton(
        onClick = onRefresh,
        modifier = Modifier.size(56.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
      ) {
        Icon(
          imageVector = Icons.Filled.Refresh,
          contentDescription = stringResource(Res.string.catalog_refresh),
        )
      }
    }
  }
}

@Composable
private fun CourseRow(
  course: Course,
  isSaved: Boolean,
  onClick: () -> Unit,
  onToggleSaved: () -> Unit,
) {
  AppCard(
    modifier = Modifier.fillMaxWidth(),
    onClick = onClick,
  ) {
    Column(modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 4.dp, bottom = 16.dp)) {
      Row(verticalAlignment = Alignment.Top) {
        Column(modifier = Modifier.weight(1f).padding(top = 8.dp)) {
          Text(
            text = course.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(Modifier.height(4.dp))
          Text(
            text = course.instructor,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(onClick = onToggleSaved) {
          Icon(
            imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = stringResource(
              if (isSaved) Res.string.saved_course_remove else Res.string.saved_course_save,
            ),
            tint = if (isSaved) {
              MaterialTheme.colorScheme.primary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
          )
        }
      }
      Spacer(Modifier.height(10.dp))
      Row(
        modifier = Modifier.padding(end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = priceLabel(course.price),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.weight(1f))
        Text(
          text = seatsLabel(course.seats),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
internal fun MessageRow(
  title: String,
  hint: String? = null,
  onRetry: (() -> Unit)? = null,
) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface,
    )
    if (hint != null) {
      Text(
        text = hint,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    if (onRetry != null) {
      Spacer(Modifier.height(12.dp))
      Button(onClick = onRetry) {
        Text(stringResource(Res.string.catalog_retry))
      }
    }
  }
}
