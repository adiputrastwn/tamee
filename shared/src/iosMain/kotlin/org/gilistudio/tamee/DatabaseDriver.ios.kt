package org.gilistudio.tamee

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import org.gilistudio.tamee.db.TameeDatabase

actual fun createDatabaseDriver(context: Any?): SqlDriver {
    val driver = NativeSqliteDriver(
        schema = TameeDatabase.Schema,
        name = "tamee.db"
    )
    try {
        driver.execute(null, "PRAGMA foreign_keys = ON;", 0)
    } catch (e: Exception) {
        // Ignore or handle
    }
    return driver
}
