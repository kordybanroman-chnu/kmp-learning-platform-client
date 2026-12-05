package rommmmaha.learning_platform_client.ui.home

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import rommmmaha.learning_platform_client.ui.catalog.CatalogScreen
import rommmmaha.learning_platform_client.ui.saved.SavedCoursesScreen

import kmp_learning_platform_client.shared.generated.resources.Res
import kmp_learning_platform_client.shared.generated.resources.tabs_catalog
import kmp_learning_platform_client.shared.generated.resources.tabs_saved

@Composable
fun HomeTabsScreen(onOpenSettings: () -> Unit) {
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }

  Scaffold(
    bottomBar = {
      NavigationBar {
        NavigationBarItem(
          selected = selectedTab == 0,
          onClick = { selectedTab = 0 },
          icon = { Icon(imageVector = Icons.AutoMirrored.Filled.List, contentDescription = null) },
          label = { Text(stringResource(Res.string.tabs_catalog)) },
        )
        NavigationBarItem(
          selected = selectedTab == 1,
          onClick = { selectedTab = 1 },
          icon = { Icon(imageVector = Icons.Filled.Favorite, contentDescription = null) },
          label = { Text(stringResource(Res.string.tabs_saved)) },
        )
      }
    },
  ) { innerPadding ->
    when (selectedTab) {
      0 -> CatalogScreen(
        onOpenSettings = onOpenSettings,
        modifier = Modifier.padding(innerPadding),
      )
      else -> SavedCoursesScreen(
        modifier = Modifier.padding(innerPadding),
      )
    }
  }
}
