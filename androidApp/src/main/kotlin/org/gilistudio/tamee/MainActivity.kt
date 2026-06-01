package org.gilistudio.tamee

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val dataStore = createDataStore(applicationContext)
        val databaseDriver = createDatabaseDriver(applicationContext)

        setContent {
            App(dataStore, databaseDriver)
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    val context = LocalContext.current
    val dataStore = remember { createDataStore(context) }
    val databaseDriver = remember { createDatabaseDriver(context) }
    App(dataStore, databaseDriver)
}