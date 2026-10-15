package org.example.condominio

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform