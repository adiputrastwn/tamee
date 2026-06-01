package org.gilistudio.tamee

import androidx.compose.runtime.remember
import androidx.compose.ui.window.ComposeUIViewController

fun MainViewController() = ComposeUIViewController {
    val dataStore = remember { createDataStore() }
    val databaseDriver = remember { createDatabaseDriver() }
    App(dataStore, databaseDriver)
}