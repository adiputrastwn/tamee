package org.gilistudio.tamee

import app.cash.sqldelight.db.SqlDriver

expect fun createDatabaseDriver(context: Any? = null): SqlDriver
