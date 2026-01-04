package com.placards

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
