package rommmmaha.learning_platform_client.ui.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import rommmmaha.learning_platform_client.domain.catalog.Course
import rommmmaha.learning_platform_client.domain.catalog.CourseOverview
import rommmmaha.learning_platform_client.domain.catalog.CourseReview
import rommmmaha.learning_platform_client.ui.components.AppCard

import kmp_learning_platform_client.shared.generated.resources.Res
import kmp_learning_platform_client.shared.generated.resources.catalog_back
import kmp_learning_platform_client.shared.generated.resources.catalog_enroll
import kmp_learning_platform_client.shared.generated.resources.catalog_enroll_hint
import kmp_learning_platform_client.shared.generated.resources.catalog_enrollment_open
import kmp_learning_platform_client.shared.generated.resources.catalog_hours
import kmp_learning_platform_client.shared.generated.resources.catalog_lessons
import kmp_learning_platform_client.shared.generated.resources.catalog_minutes
import kmp_learning_platform_client.shared.generated.resources.catalog_modules
import kmp_learning_platform_client.shared.generated.resources.catalog_no_seats
import kmp_learning_platform_client.shared.generated.resources.catalog_overview_error
import kmp_learning_platform_client.shared.generated.resources.catalog_price_per_seat
import kmp_learning_platform_client.shared.generated.resources.catalog_program
import kmp_learning_platform_client.shared.generated.resources.catalog_program_empty
import kmp_learning_platform_client.shared.generated.resources.catalog_reviews
import kmp_learning_platform_client.shared.generated.resources.catalog_reviews_count
import kmp_learning_platform_client.shared.generated.resources.catalog_reviews_empty
import kmp_learning_platform_client.shared.generated.resources.catalog_seats
import kmp_learning_platform_client.shared.generated.resources.catalog_test
import kmp_learning_platform_client.shared.generated.resources.saved_course_remove
import kmp_learning_platform_client.shared.generated.resources.saved_course_save

@Composable
internal fun CourseDetails(
  course: Course,
  state: CourseOverviewState,
  isSaved: Boolean,
  onToggleSaved: () -> Unit,
  modifier: Modifier = Modifier,
  onBack: (() -> Unit)? = null,
  onRetry: () -> Unit,
) {
  Column(
    modifier = modifier
      .verticalScroll(rememberScrollState())
      .padding(20.dp),
  ) {
    if (onBack != null) {
      OutlinedButton(onClick = onBack) {
        Text("← " + stringResource(Res.string.catalog_back))
      }
      Spacer(Modifier.height(16.dp))
    }
    CourseHero(
      course = course,
      overview = (state as? CourseOverviewState.Loaded)?.overview,
      isSaved = isSaved,
      onToggleSaved = onToggleSaved,
    )
    Spacer(Modifier.height(12.dp))
    EnrollCard(course = course)
    Spacer(Modifier.height(12.dp))
    when (state) {
      CourseOverviewState.Loading ->
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
      CourseOverviewState.Error ->
        AppCard(modifier = Modifier.fillMaxWidth()) {
          MessageRow(
            title = stringResource(Res.string.catalog_overview_error),
            onRetry = onRetry,
          )
        }
      is CourseOverviewState.Loaded -> {
        ProgramCard(overview = state.overview)
        Spacer(Modifier.height(12.dp))
        ReviewsCard(overview = state.overview)
      }
    }
  }
}

@Composable
private fun CourseHero(
  course: Course,
  overview: CourseOverview?,
  isSaved: Boolean,
  onToggleSaved: () -> Unit,
) {
  AppCard(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 4.dp, bottom = 16.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        CourseTile(course.title)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
          Text(
            text = course.title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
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
      Column(modifier = Modifier.padding(end = 12.dp)) {
        val syllabus = overview?.syllabus
        if (!syllabus.isNullOrBlank()) {
          Spacer(Modifier.height(12.dp))
          Text(
            text = syllabus,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
        }
        Spacer(Modifier.height(12.dp))
        Text(
          text = course.instructor,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
          text = if (course.seats > 0) {
            stringResource(Res.string.catalog_enrollment_open)
          } else {
            stringResource(Res.string.catalog_no_seats)
          },
          style = MaterialTheme.typography.labelLarge,
          color = if (course.seats > 0) {
            MaterialTheme.colorScheme.primary
          } else {
            MaterialTheme.colorScheme.error
          },
        )
        Spacer(Modifier.height(6.dp))
        Text(
          text = buildList {
            overview?.durationHours?.let { add(stringResource(Res.string.catalog_hours, it)) }
            add(seatsLabel(course.seats))
          }.joinToString(" · "),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun CourseTile(title: String) {
  Box(
    modifier = Modifier
      .size(52.dp)
      .clip(RoundedCornerShape(14.dp))
      .background(MaterialTheme.colorScheme.primaryContainer),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = title.take(1).uppercase(),
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onPrimaryContainer,
    )
  }
}

@Composable
private fun EnrollCard(course: Course) {
  AppCard(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = stringResource(Res.string.catalog_price_per_seat),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(2.dp))
      Text(
        text = priceLabel(course.price),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(Modifier.height(6.dp))
      Text(
        text = seatsLabel(course.seats),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(12.dp))
      Button(
        onClick = {},
        enabled = course.seats > 0,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(
          text = if (course.seats > 0) {
            stringResource(Res.string.catalog_enroll)
          } else {
            stringResource(Res.string.catalog_no_seats)
          },
        )
      }
      Spacer(Modifier.height(8.dp))
      Text(
        text = stringResource(Res.string.catalog_enroll_hint),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun ProgramCard(overview: CourseOverview) {
  AppCard(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = stringResource(Res.string.catalog_program),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = pluralStringResource(
          Res.plurals.catalog_modules,
          overview.modules.size,
          overview.modules.size,
        ) + " · " + pluralStringResource(
          Res.plurals.catalog_lessons,
          overview.totalLessons,
          overview.totalLessons,
        ),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Spacer(Modifier.height(12.dp))
      if (overview.modules.isEmpty()) {
        Text(
          text = stringResource(Res.string.catalog_program_empty),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      overview.modules.forEachIndexed { index, module ->
        if (index > 0) Spacer(Modifier.height(12.dp))
        Row {
          Box(
            modifier = Modifier
              .size(28.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = module.order.toString(),
              style = MaterialTheme.typography.labelLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Spacer(Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = module.title,
              style = MaterialTheme.typography.bodyLarge,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = buildList {
                add(
                  pluralStringResource(
                    Res.plurals.catalog_lessons,
                    module.lessonCount,
                    module.lessonCount,
                  ),
                )
                add(stringResource(Res.string.catalog_minutes, module.durationMin))
                if (module.hasTest) add(stringResource(Res.string.catalog_test))
              }.joinToString(" · "),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ReviewsCard(overview: CourseOverview) {
  AppCard(modifier = Modifier.fillMaxWidth()) {
    Column(modifier = Modifier.padding(16.dp)) {
      Text(
        text = stringResource(Res.string.catalog_reviews),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = formatRating(overview.reviewAverage) + " · " + pluralStringResource(
          Res.plurals.catalog_reviews_count,
          overview.reviewCount,
          overview.reviewCount,
        ),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (overview.reviews.isEmpty()) {
        Spacer(Modifier.height(8.dp))
        Text(
          text = stringResource(Res.string.catalog_reviews_empty),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      overview.reviews.forEach { review -> ReviewRow(review) }
    }
  }
}

@Composable
private fun ReviewRow(review: CourseReview) {
  Column(modifier = Modifier.padding(top = 12.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = review.author,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(Modifier.width(8.dp))
      ReviewStars(rating = review.rating)
      Spacer(Modifier.weight(1f))
      Text(
        text = formatDate(review.createdAt),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
    Spacer(Modifier.height(4.dp))
    Text(
      text = review.text,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun ReviewStars(rating: Int) {
  Row {
    repeat(5) { index ->
      Icon(
        imageVector = Icons.Filled.Star,
        contentDescription = null,
        tint = if (index < rating) {
          MaterialTheme.colorScheme.primary
        } else {
          MaterialTheme.colorScheme.outlineVariant
        },
        modifier = Modifier.size(14.dp),
      )
    }
  }
}
