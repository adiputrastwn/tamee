package org.gilistudio.tamee

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences

internal const val DATA_STORE_FILE_NAME = "tamee.preferences_pb"

expect fun createDataStore(context: Any? = null): DataStore<Preferences>
