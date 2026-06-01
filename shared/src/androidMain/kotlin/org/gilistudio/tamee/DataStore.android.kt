package org.gilistudio.tamee

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import okio.Path.Companion.toPath

private val lock = Any()
private var dataStoreInstance: DataStore<Preferences>? = null

actual fun createDataStore(context: Any?): DataStore<Preferences> {
    return dataStoreInstance ?: synchronized(lock) {
        dataStoreInstance ?: run {
            require(context is Context) { "Android DataStore requires a valid Context" }
            PreferenceDataStoreFactory.createWithPath(
                produceFile = { context.filesDir.resolve(DATA_STORE_FILE_NAME).absolutePath.toPath() }
            ).also { dataStoreInstance = it }
        }
    }
}
