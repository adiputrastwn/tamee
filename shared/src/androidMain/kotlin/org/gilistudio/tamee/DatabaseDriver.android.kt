package org.gilistudio.tamee

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import org.gilistudio.tamee.db.TameeDatabase

actual fun createDatabaseDriver(context: Any?): SqlDriver {
    val androidContext = context as Context
    return AndroidSqliteDriver(
        schema = TameeDatabase.Schema,
        context = androidContext,
        name = "tamee.db",
        callback = object : AndroidSqliteDriver.Callback(TameeDatabase.Schema) {
            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                db.execSQL("PRAGMA foreign_keys = ON;")
            }
        }
    )
}
