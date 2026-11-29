package rommmmaha.learning_platform_client.ui.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import rommmmaha.learning_platform_client.ui.adaptive.WindowWidthClass
import rommmmaha.learning_platform_client.ui.adaptive.currentWindowWidthClass
import rommmmaha.learning_platform_client.ui.components.LogoMark

import kmp_learning_platform_client.shared.generated.resources.Res
import kmp_learning_platform_client.shared.generated.resources.app_name
import kmp_learning_platform_client.shared.generated.resources.onboarding_next
import kmp_learning_platform_client.shared.generated.resources.onboarding_skip
import kmp_learning_platform_client.shared.generated.resources.onboarding_slide_catalog_body
import kmp_learning_platform_client.shared.generated.resources.onboarding_slide_catalog_title
import kmp_learning_platform_client.shared.generated.resources.onboarding_slide_enrollment_body
import kmp_learning_platform_client.shared.generated.resources.onboarding_slide_enrollment_title
import kmp_learning_platform_client.shared.generated.resources.onboarding_slide_learning_body
import kmp_learning_platform_client.shared.generated.resources.onboarding_slide_learning_title
import kmp_learning_platform_client.shared.generated.resources.onboarding_slide_progress_body
import kmp_learning_platform_client.shared.generated.resources.onboarding_slide_progress_title
import kmp_learning_platform_client.shared.generated.resources.onboarding_demo_course_aspnet
import kmp_learning_platform_client.shared.generated.resources.onboarding_demo_course_csharp
import kmp_learning_platform_client.shared.generated.resources.onboarding_demo_meta_aspnet
import kmp_learning_platform_client.shared.generated.resources.onboarding_demo_meta_csharp
import kmp_learning_platform_client.shared.generated.resources.onboarding_start

private data class OnboardingSlide(val title: StringResource, val body: StringResource)

private val slides = listOf(
  OnboardingSlide(
    title = Res.string.onboarding_slide_catalog_title,
    body = Res.string.onboarding_slide_catalog_body,
  ),
  OnboardingSlide(
    title = Res.string.onboarding_slide_enrollment_title,
    body = Res.string.onboarding_slide_enrollment_body,
  ),
  OnboardingSlide(
    title = Res.string.onboarding_slide_learning_title,
    body = Res.string.onboarding_slide_learning_body,
  ),
  OnboardingSlide(
    title = Res.string.onboarding_slide_progress_title,
    body = Res.string.onboarding_slide_progress_body,
  ),
)

@Composable
fun OnboardingScreen(
  onFinished: () -> Unit,
  viewModel: OnboardingViewModel = koinViewModel(),
) {
  val state by viewModel.state.collectAsState()
  val pagerState = rememberPagerState(pageCount = { slides.size })
  val scope = rememberCoroutineScope()
  val widthClass = currentWindowWidthClass()

  LaunchedEffect(pagerState.currentPage) {
    viewModel.onIntent(OnboardingIntent.PageChanged(pagerState.currentPage))
  }
  LaunchedEffect(state.isFinished) {
    if (state.isFinished) onFinished()
  }

  LaunchedEffect(widthClass) {
    if (widthClass == WindowWidthClass.Compact && pagerState.currentPage != state.page) {
      pagerState.scrollToPage(state.page)
    }
  }

  val onSkip: () -> Unit = { viewModel.onIntent(OnboardingIntent.Skip) }

  when (widthClass) {
    WindowWidthClass.Expanded -> ExpandedOnboarding(
      state = state,
      onSkip = onSkip,
      onPageChanged = { viewModel.onIntent(OnboardingIntent.PageChanged(it)) },
      onFinish = { viewModel.onIntent(OnboardingIntent.Finish) },
    )

    WindowWidthClass.Compact -> CompactOnboarding(
      state = state,
      pagerState = pagerState,
      onSkip = onSkip,
      onNext = {
        if (state.isLastPage) {
          viewModel.onIntent(OnboardingIntent.Finish)
        } else {
          scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
        }
      },
    )
  }
}

@Composable
private fun CompactOnboarding(
  state: OnboardingUiState,
  pagerState: PagerState,
  onSkip: () -> Unit,
  onNext: () -> Unit,
) {
  Box(
    modifier = Modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .fillMaxHeight()
        .widthIn(max = 600.dp)
        .fillMaxWidth()
        .safeContentPadding()
        .padding(vertical = 16.dp),
    ) {
      OnboardingHeader(
        state = state,
        onSkip = onSkip,
        horizontalPadding = 20.dp,
      )

      HorizontalPager(
        state = pagerState,
        contentPadding = PaddingValues(horizontal = 20.dp),
        pageSpacing = 20.dp,
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f)
          .padding(top = 16.dp),
      ) { page ->
        val slide = slides[page]
        OnboardingPage(
          page = page,
          title = stringResource(slide.title),
          body = stringResource(slide.body),
        )
      }

      Spacer(Modifier.height(12.dp))

      OnboardingDots(
        page = state.page,
        modifier = Modifier.fillMaxWidth(),
      )

      Spacer(Modifier.height(16.dp))

      OnboardingNextButton(
        state = state,
        onNext = onNext,
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp)
          .height(48.dp),
      )
    }
  }
}

@Composable
private fun ExpandedOnboarding(
  state: OnboardingUiState,
  onSkip: () -> Unit,
  onPageChanged: (Int) -> Unit,
  onFinish: () -> Unit,
) {
  val lastPage = slides.lastIndex
  val scope = rememberCoroutineScope()
  val pageOffset = remember { Animatable(state.page.toFloat()) }

  LaunchedEffect(state.page) {
    if (pageOffset.value.roundToInt() != state.page) {
      pageOffset.animateTo(state.page.toFloat())
    }
  }

  val settle: (Int) -> Unit = { target ->
    scope.launch {
      pageOffset.animateTo(target.toFloat(), tween(durationMillis = 280))
      onPageChanged(target)
    }
  }

  val onNext: () -> Unit = {
    if (state.isLastPage) onFinish() else settle(state.page + 1)
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .safeContentPadding()
      .padding(24.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxSize(),
      horizontalArrangement = Arrangement.spacedBy(24.dp),
    ) {
      BoxWithConstraints(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
      ) {
        val paneWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
        val cardWidth = (maxWidth * 0.82f).coerceIn(240.dp, 380.dp)
        Box(
          modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.primaryContainer)
            .pageSwipe(pageOffset, paneWidthPx, lastPage, scope, settle),
        ) {
          PaneCarousel(pageOffset = pageOffset.value) { page ->
            Surface(
              modifier = Modifier.width(cardWidth),
              shape = RoundedCornerShape(18.dp),
              color = MaterialTheme.colorScheme.surface,
              border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
              shadowElevation = 8.dp,
            ) {
              Box(
                modifier = Modifier.padding(16.dp),
                contentAlignment = Alignment.Center,
              ) {
                IllustrationContent(page)
              }
            }
          }
        }
      }

      Column(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
          .padding(horizontal = 40.dp, vertical = 28.dp),
      ) {
        OnboardingHeader(
          state = state,
          onSkip = onSkip,
          horizontalPadding = 0.dp,
        )

        BoxWithConstraints(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
        ) {
          val textWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
          Box(
            modifier = Modifier
              .fillMaxSize()
              .pageSwipe(pageOffset, textWidthPx, lastPage, scope, settle),
          ) {
            PaneCarousel(pageOffset = pageOffset.value) { page ->
              val slide = slides[page]
              Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                  text = stringResource(slide.title),
                  style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 40.sp,
                    lineHeight = 48.sp,
                    letterSpacing = (-0.8).sp,
                  ),
                  textAlign = TextAlign.Start,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                  text = stringResource(slide.body),
                  style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 17.sp,
                    lineHeight = 28.sp,
                  ),
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          OnboardingDots(
            page = pageOffset.value.roundToInt().coerceIn(0, lastPage),
          )
          Spacer(Modifier.weight(1f))
          OnboardingNextButton(
            state = state,
            onNext = onNext,
            modifier = Modifier
              .width(220.dp)
              .height(48.dp),
          )
        }
      }
    }
  }
}

private fun Modifier.pageSwipe(
  pageOffset: Animatable<Float, AnimationVector1D>,
  pageWidthPx: Float,
  lastPage: Int,
  scope: CoroutineScope,
  settle: (Int) -> Unit,
): Modifier = pointerInput(pageWidthPx, lastPage) {
  if (pageWidthPx <= 0f) return@pointerInput
  detectHorizontalDragGestures(
    onHorizontalDrag = { change, dragAmount ->
      change.consume()
      scope.launch {
        pageOffset.snapTo(
          (pageOffset.value - dragAmount / pageWidthPx)
            .coerceIn(0f, lastPage.toFloat()),
        )
      }
    },
    onDragEnd = {
      settle(pageOffset.value.roundToInt().coerceIn(0, lastPage))
    },
  )
}

@Composable
private fun PaneCarousel(
  pageOffset: Float,
  modifier: Modifier = Modifier,
  pageContent: @Composable (Int) -> Unit,
) {
  BoxWithConstraints(modifier = modifier.clipToBounds()) {
    val pageWidth = maxWidth
    val pageWidthPx = with(LocalDensity.current) { pageWidth.toPx() }
    Row(
      modifier = Modifier
        .offset { IntOffset((-pageOffset * pageWidthPx).roundToInt(), 0) }
        .wrapContentWidth(unbounded = true, align = Alignment.Start)
        .fillMaxHeight(),
    ) {
      slides.indices.forEach { index ->
        Box(
          modifier = Modifier
            .requiredWidth(pageWidth)
            .fillMaxHeight(),
          contentAlignment = Alignment.Center,
        ) {
          pageContent(index)
        }
      }
    }
  }
}

@Composable
private fun OnboardingHeader(
  state: OnboardingUiState,
  onSkip: () -> Unit,
  horizontalPadding: Dp,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .height(48.dp)
      .padding(horizontal = horizontalPadding),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    LogoMark(size = 28.dp)
    Spacer(Modifier.width(10.dp))
    Text(
      text = stringResource(Res.string.app_name),
      style = MaterialTheme.typography.titleSmall,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Spacer(Modifier.weight(1f))
    if (!state.isLastPage) {
      TextButton(
        onClick = onSkip,
        contentPadding = PaddingValues(horizontal = 8.dp),
      ) {
        Text(
          text = stringResource(Res.string.onboarding_skip),
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}

@Composable
private fun OnboardingDots(
  page: Int,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    slides.indices.forEach { index ->
      val active = index == page
      Box(
        modifier = Modifier
          .padding(horizontal = 3.dp)
          .size(width = if (active) 20.dp else 6.dp, height = 6.dp)
          .clip(CircleShape)
          .background(
            if (active) {
              MaterialTheme.colorScheme.primary
            } else {
              MaterialTheme.colorScheme.outlineVariant
            },
          ),
      )
    }
  }
}

@Composable
private fun OnboardingNextButton(
  state: OnboardingUiState,
  onNext: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Button(
    onClick = onNext,
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
  ) {
    Text(
      text = stringResource(
        if (state.isLastPage) Res.string.onboarding_start else Res.string.onboarding_next,
      ),
      style = MaterialTheme.typography.labelLarge,
    )
  }
}

@Composable
private fun OnboardingPage(
  page: Int,
  title: String,
  body: String,
) {
  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val halfHeight = maxHeight / 2
    val panelHeight = (halfHeight - 16.dp).coerceIn(140.dp, 318.dp)
    Column(modifier = Modifier.fillMaxSize()) {
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        contentAlignment = Alignment.Center,
      ) {
        IllustrationPanel(
          page = page,
          modifier = Modifier
            .fillMaxWidth()
            .height(panelHeight),
        )
      }
      Box(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        contentAlignment = Alignment.CenterStart,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.displayLarge,
            textAlign = TextAlign.Start,
          )
          Text(
            text = body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun IllustrationPanel(
  page: Int,
  modifier: Modifier = Modifier,
  cardWidth: Dp = 252.dp,
) {
  Box(
    modifier = modifier
      .clip(RoundedCornerShape(28.dp))
      .background(MaterialTheme.colorScheme.primaryContainer),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      modifier = Modifier.width(cardWidth),
      shape = RoundedCornerShape(18.dp),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      shadowElevation = 8.dp,
    ) {
      Box(
        modifier = Modifier.padding(16.dp),
        contentAlignment = Alignment.Center,
      ) {
        IllustrationContent(page)
      }
    }
  }
}

@Composable
private fun IllustrationContent(page: Int) {
  when (page) {
    0 -> CatalogIllustration()
    1 -> EnrollmentIllustration()
    2 -> LearningIllustration()
    else -> ProgressIllustration()
  }
}

@Composable
private fun CatalogIllustration() {
  Column {
    MiniCourseRow(
      initial = "О",
      title = stringResource(Res.string.onboarding_demo_course_csharp),
      meta = stringResource(Res.string.onboarding_demo_meta_csharp),
    )
    HorizontalDivider(
      thickness = 1.dp,
      color = MaterialTheme.colorScheme.outlineVariant,
    )
    MiniCourseRow(
      initial = "A",
      title = stringResource(Res.string.onboarding_demo_course_aspnet),
      meta = stringResource(Res.string.onboarding_demo_meta_aspnet),
    )
  }
}

@Composable
private fun MiniCourseRow(
  initial: String,
  title: String,
  meta: String,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(vertical = 9.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Box(
      modifier = Modifier
        .size(28.dp)
        .clip(RoundedCornerShape(8.dp))
        .background(MaterialTheme.colorScheme.primaryContainer),
      contentAlignment = Alignment.Center,
    ) {
      Text(
        text = initial,
        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
        color = MaterialTheme.colorScheme.primary,
      )
    }
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp, lineHeight = 16.sp),
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
      Text(
        text = meta,
        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, lineHeight = 14.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
      )
    }
    Text(
      text = "→",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun EnrollmentIllustration() {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      StepperCell("−")
      Text(
        text = "1",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      StepperCell("+")
    }
    Box(
      modifier = Modifier
        .width(150.dp)
        .height(8.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surfaceVariant),
    )
  }
}

@Composable
private fun StepperCell(text: String) {
  Box(
    modifier = Modifier
      .size(34.dp)
      .clip(RoundedCornerShape(10.dp))
      .background(MaterialTheme.colorScheme.surfaceVariant),
    contentAlignment = Alignment.Center,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun PlayGlyph() {
  val color = MaterialTheme.colorScheme.primary
  Canvas(modifier = Modifier.size(12.dp)) {
    val path = Path().apply {
      moveTo(0f, 0f)
      lineTo(size.width, size.height / 2f)
      lineTo(0f, size.height)
      close()
    }
    drawPath(path = path, color = color)
  }
}

@Composable
private fun CheckGlyph() {
  val color = MaterialTheme.colorScheme.primary
  Canvas(modifier = Modifier.size(24.dp)) {
    val stroke = 2.5.dp.toPx()
    drawLine(
      color = color,
      start = Offset(size.width * 0.12f, size.height * 0.55f),
      end = Offset(size.width * 0.42f, size.height * 0.82f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
    drawLine(
      color = color,
      start = Offset(size.width * 0.42f, size.height * 0.82f),
      end = Offset(size.width * 0.9f, size.height * 0.18f),
      strokeWidth = stroke,
      cap = StrokeCap.Round,
    )
  }
}

@Composable
private fun LearningIllustration() {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        PlayGlyph()
      }
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth(0.85f)
            .height(8.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        )
        Box(
          modifier = Modifier
            .fillMaxWidth(0.55f)
            .height(6.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
        )
      }
    }
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(8.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
      Box(
        modifier = Modifier
          .weight(0.42f)
          .fillMaxHeight()
          .background(MaterialTheme.colorScheme.primary),
      )
      Spacer(Modifier.weight(0.58f))
    }
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Box(
        modifier = Modifier
          .size(20.dp)
          .clip(RoundedCornerShape(6.dp))
          .background(MaterialTheme.colorScheme.surfaceVariant),
      )
      Box(
        modifier = Modifier
          .width(110.dp)
          .height(6.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.surfaceVariant),
      )
    }
  }
}

@Composable
private fun ProgressIllustration() {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Box(
      modifier = Modifier
        .size(56.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.primaryContainer),
      contentAlignment = Alignment.Center,
    ) {
      CheckGlyph()
    }
    Text(
      text = "80%",
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(8.dp)
        .clip(CircleShape)
        .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
      Box(
        modifier = Modifier
          .weight(0.8f)
          .fillMaxHeight()
          .background(MaterialTheme.colorScheme.primary),
      )
      Spacer(Modifier.weight(0.2f))
    }
  }
}
