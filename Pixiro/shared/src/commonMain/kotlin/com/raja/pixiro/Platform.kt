package com.raja.pixiro

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform