import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    // kotlin.android NO va aquí
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.android)
}

// push: solo si existe app/google-services.json (con el paquete com.dogo.klotinecommercemvvm); sin él compila sin notificaciones
if (file("google-services.json").exists()) {
    apply(plugin = "com.google.gms.google-services")
} else {
    logger.warn("Sin app/google-services.json: la app compila sin notificaciones push")
}

// URL del backend (una sola fuente): por defecto el servidor desplegado en Railway (gradle.properties: BACKEND_URL).
// Para usar el backend local sin tocar el repositorio, añade en local.properties (no se sube a git):
//   backend.url=http://10.0.2.2:3000/      (emulador)   o   http://IP_DEL_PC:3000/ (celular en la misma red)
val localProps = Properties().apply {
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { load(it) }
}
val backendUrl: String = (localProps.getProperty("backend.url")?.takeIf { it.isNotBlank() }
    ?: providers.gradleProperty("BACKEND_URL").get()).trim().trimEnd('/') + "/"
val backendWsUrl: String = backendUrl.replaceFirst(Regex("^http"), "ws") // https -> wss, http -> ws

android {
    namespace = "com.dogo.klotinecommercemvvm"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.dogo.klotinecommercemvvm"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // debug y release usan el mismo backend (BuildConfig.API_URL / BuildConfig.WS_URL)
        buildConfigField("String", "API_URL", "\"$backendUrl\"")
        buildConfigField("String", "WS_URL", "\"$backendWsUrl\"")
        // HTTP sin cifrar solo se permite si se configuró un backend local http://
        manifestPlaceholders["usesCleartextTraffic"] = backendUrl.startsWith("http://").toString()
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

//    kotlinOptions {
//        jvmTarget = "11"
//    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
    kotlinOptions {
        jvmTarget = "11"
    }

}
configurations.all {
    resolutionStrategy {
        force("org.jetbrains.kotlin:kotlin-stdlib:2.1.21")
        force("org.jetbrains.kotlin:kotlin-stdlib-jdk8:2.1.21")
        force("org.jetbrains.kotlin:kotlin-stdlib-jdk7:2.1.21")
    }
}
dependencies {

    // Core
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // Navigation Compose
    //implementation("androidx.navigation:navigation-compose:2.7.7")

    // Navigation —
    implementation("androidx.navigation:navigation-compose:2.9.0")


    // Hilt

    implementation("com.google.dagger:hilt-android:2.56.2")
    implementation("androidx.hilt:hilt-navigation-compose:1.3.0")
    ksp("com.google.dagger:hilt-android-compiler:2.56.2")

    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.9.3")


    //implementar pasarela de pago
    implementation("androidx.browser:browser:1.8.0")

    // QR de recogida en tienda: generar (cliente) y escanear (admin)
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")
    implementation("com.google.zxing:core:3.5.3")

    // notificaciones push: la BoM 33.x es compatible con Kotlin 2.1
    implementation(platform("com.google.firebase:firebase-bom:33.16.0"))
    implementation("com.google.firebase:firebase-messaging")

    //moshi
    implementation("com.squareup.moshi:moshi-kotlin:1.14.0")

    //sesion
    implementation("androidx.datastore:datastore-preferences:1.0.0")

    //imagen
    implementation("io.coil-kt.coil3:coil-compose:3.4.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.4.0")

    //pager (carrusel de imagenes)
    implementation("com.google.accompanist:accompanist-pager:0.22.0-rc")
    implementation("com.google.accompanist:accompanist-pager-indicators:0.22.0-rc")


    //file transformatiioon
    implementation("commons-io:commons-io:2.11.0")


    // Mapa: MapLibre Native con el estilo osm-bright de Geoapify, servido a través del backend (/geo/maps),
    // así la clave de Geoapify nunca viaja en la APK. 12.3.1 es la última versión compilada con Kotlin 2.0:
    // la serie 13 exige kotlin-stdlib 2.2 y choca con el force de 2.1.21.
    implementation("org.maplibre.gl:android-sdk:12.3.1")
    // Ubicación actual del dispositivo (Fused Location Provider) con corrutinas
    implementation("com.google.android.gms:play-services-location:21.3.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.10.1")

    // Así debe quedar romm:
    implementation("androidx.room:room-runtime:2.8.4")
    ksp("androidx.room:room-compiler:2.8.4")
    implementation("androidx.room:room-ktx:2.8.4")



    // Tests
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)


}