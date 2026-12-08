package com.dogo.klotinecommercemvvm.core

import com.dogo.klotinecommercemvvm.BuildConfig

object Config {
    // definidas en app/build.gradle.kts (BACKEND_URL en gradle.properties o backend.url en local.properties)
    val BASE_URL: String = BuildConfig.API_URL
    val WS_URL: String = BuildConfig.WS_URL
    const val AUTH_PREFERENCE = "AUTH_PREF"

    const val AUTH_KEY = "AUTH_KEY"

}
