package com.sebas.tresentregasp3

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform