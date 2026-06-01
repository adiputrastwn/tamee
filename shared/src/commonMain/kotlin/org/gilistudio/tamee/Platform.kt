package org.gilistudio.tamee

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect fun getCurrentEpochMilliseconds(): Long
expect fun formatEpochMilliseconds(epochMillis: Long): String