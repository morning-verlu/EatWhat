package org.kukro.eatwhat

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform