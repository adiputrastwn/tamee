package org.gilistudio.tamee

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform