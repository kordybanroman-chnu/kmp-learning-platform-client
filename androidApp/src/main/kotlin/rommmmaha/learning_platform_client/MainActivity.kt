package rommmmaha.learning_platform_client

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import eu.anifantakis.lib.ksafe.KSafe
import rommmmaha.learning_platform_client.data.local.getDatabaseBuilder
import rommmmaha.learning_platform_client.settings.createSettings

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    enableEdgeToEdge()
    super.onCreate(savedInstanceState)

    setContent {
      val settings = remember { createSettings(applicationContext) }
      val ksafe = remember { KSafe(applicationContext) }
      val databaseBuilder = remember { getDatabaseBuilder(applicationContext) }
      App(settings = settings, ksafe = ksafe, databaseBuilder = databaseBuilder)
    }
  }
}
