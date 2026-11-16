package rommmmaha.learning_platform_client.ui.adaptive

import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.window.core.layout.WindowSizeClass

enum class WindowWidthClass {
  Compact,
  Expanded,
}

@Composable
fun currentWindowWidthClass(): WindowWidthClass =
  currentWindowAdaptiveInfoV2().windowSizeClass.toWindowWidthClass()

internal fun WindowSizeClass.toWindowWidthClass(): WindowWidthClass =
  if (isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)) {
    WindowWidthClass.Expanded
  } else {
    WindowWidthClass.Compact
  }
