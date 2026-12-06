package rommmmaha.learning_platform_client.ui.saved

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rommmmaha.learning_platform_client.domain.catalog.CourseModule
import rommmmaha.learning_platform_client.domain.saved.SavedCourse
import rommmmaha.learning_platform_client.ui.catalog.MessageRow
import rommmmaha.learning_platform_client.ui.catalog.formatRating
import rommmmaha.learning_platform_client.ui.catalog.priceLabel
import rommmmaha.learning_platform_client.ui.catalog.seatsLabel
import rommmmaha.learning_platform_client.ui.components.AppCard

import kmp_learning_platform_client.shared.generated.resources.Res
import kmp_learning_platform_client.shared.generated.resources.catalog_hours
import kmp_learning_platform_client.shared.generated.resources.catalog_lessons
import kmp_learning_platform_client.shared.generated.resources.catalog_minutes
import kmp_learning_platform_client.shared.generated.resources.catalog_program
import kmp_learning_platform_client.shared.generated.resources.catalog_reviews_count
import kmp_learning_platform_client.shared.generated.resources.saved_course_remove
import kmp_learning_platform_client.shared.generated.resources.saved_empty
import kmp_learning_platform_client.shared.generated.resources.saved_empty_hint
import kmp_learning_platform_client.shared.generated.resources.saved_subtitle
import kmp_learning_platform_client.shared.generated.resources.saved_title

@Composable
fun SavedCoursesScreen(
  modifier: Modifier = Modifier,
  viewModel: SavedCoursesViewModel = koinViewModel(),
) {
  val courses by viewModel.courses.collectAsState()

  Column(modifier = modifier.fillMaxSize()) {
    Column(
      modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp),
    ) {
      Text(
        text = stringResource(Res.string.saved_title),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = stringResource(Res.string.saved_subtitle),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    if (courses.isEmpty()) {
      MessageRow(
        title = stringResource(Res.string.saved_empty),
        hint = stringResource(Res.string.saved_empty_hint),
      )
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        items(
          count = courses.size,
          key = { index -> courses[index].course.id },
        ) { index ->
          val course = courses[index]
          SavedCourseRow(
            savedCourse = course,
            onRemove = { viewModel.remove(course.course.id) },
          )
        }
      }
    }
  }
}

@Composable
private fun SavedCourseRow(
  savedCourse: SavedCourse,
  onRemove: () -> Unit,
) {
  val course = savedCourse.course
  AppCard(modifier = Modifier.fillMaxWidth()) {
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
          if (savedCourse.durationHours != null && savedCourse.durationHours > 0) {
            Spacer(Modifier.height(2.dp))
            Text(
              text = durationLabel(savedCourse.durationHours),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(Modifier.height(4.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.Star,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(4.dp))
            Text(
              text = formatRating(course.rating) + " · " + pluralStringResource(
                Res.plurals.catalog_reviews_count,
                course.reviewCount,
                course.reviewCount,
              ),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        IconButton(onClick = onRemove) {
          Icon(
            imageVector = Icons.Filled.Favorite,
            contentDescription = stringResource(Res.string.saved_course_remove),
            tint = MaterialTheme.colorScheme.primary,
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
      val syllabus = savedCourse.syllabus
      if (!syllabus.isNullOrBlank()) {
        Spacer(Modifier.height(10.dp))
        Text(
          text = syllabus,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
          modifier = Modifier.padding(end = 12.dp),
        )
      }
      if (savedCourse.modules.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        Text(
          text = stringResource(Res.string.catalog_program),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        savedCourse.modules.forEach { module ->
          Spacer(Modifier.height(6.dp))
          Row(
            modifier = Modifier.padding(end = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = module.order.toString(),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = module.title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = moduleMeta(module),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun durationLabel(hours: Int): String = stringResource(Res.string.catalog_hours, hours)

@Composable
private fun moduleMeta(module: CourseModule): String = buildList {
  add(pluralStringResource(Res.plurals.catalog_lessons, module.lessonCount, module.lessonCount))
  add(stringResource(Res.string.catalog_minutes, module.durationMin))
}.joinToString(" · ")
