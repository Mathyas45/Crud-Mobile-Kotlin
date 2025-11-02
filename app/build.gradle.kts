// Archivo build.gradle.kts del MÓDULO APP
// Este archivo configura todas las dependencias y configuraciones del módulo de la aplicación

plugins {
    // Aplica el plugin de Android Application
    id("com.android.application")
    
    // Aplica el plugin de Kotlin para Android
    id("org.jetbrains.kotlin.android")
    
    // Plugin de Compose Compiler (necesario para Jetpack Compose)
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.0"
}

android {
    // Namespace del paquete de la aplicación
    namespace = "com.ejemplo.userapp"
    
    // Versión del SDK que se usó para compilar
    compileSdk = 34

    defaultConfig {
        // Identificador único de la aplicación
        applicationId = "com.ejemplo.userapp"
        
        // Versión mínima de Android soportada (API 24 = Android 7.0)
        minSdk = 24
        
        // Versión objetivo de Android
        targetSdk = 34
        
        // Código de versión de la app
        versionCode = 1
        
        // Nombre de versión visible para usuarios
        versionName = "1.0"

        // Configuración de pruebas instrumentadas
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        // Configuración para el build de release (producción)
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    
    // Configuración de compatibilidad con Java
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    
    // Configuración de opciones de Kotlin
    kotlinOptions {
        jvmTarget = "1.8"
    }
    
    // Habilitar Jetpack Compose (UI moderna sin XML)
    buildFeatures {
        compose = true
    }
}

dependencies {
    // AndroidX Core - Funcionalidades básicas de Android
    implementation("androidx.core:core-ktx:1.12.0")
    
    // AppCompat - Compatibilidad con versiones anteriores de Android
    implementation("androidx.appcompat:appcompat:1.6.1")
    
    // Activity KTX - Extensiones de Kotlin para Activities
    implementation("androidx.activity:activity-ktx:1.8.2")
    
    // Compose Activity - Para usar Compose en Activities
    implementation("androidx.activity:activity-compose:1.8.2")

    // === JETPACK COMPOSE - UI MODERNA SIN XML ===
    // BOM (Bill of Materials) - Maneja versiones de Compose automáticamente
    implementation(platform("androidx.compose:compose-bom:2024.02.00"))
    
    // Material Design 3 para Compose
    implementation("androidx.compose.material3:material3")
    
    // Componentes de UI de Compose
    implementation("androidx.compose.ui:ui")
    
    // Gráficos y herramientas de Compose
    implementation("androidx.compose.ui:ui-graphics")
    
    // Preview de Compose en Android Studio
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
    
    // Navegación con Compose
    implementation("androidx.navigation:navigation-compose:2.7.6")
    
    // ViewModel para Compose
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    
    // Runtime de Compose
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")
    
    // Coil para cargar imágenes en Compose
    implementation("io.coil-kt:coil-compose:2.5.0")

    // === COROUTINES - Para operaciones asíncronas ===
    // Core de Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    
    // Coroutines para Android (con soporte para Main dispatcher)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // === LIFECYCLE - Para ViewModel y LiveData ===
    // ViewModel - Maneja la lógica de UI y sobrevive a cambios de configuración
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    
    // LiveData - Observable para actualizar la UI automáticamente
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
    
    // Runtime - Componentes de lifecycle
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")

    // === RETROFIT - Cliente HTTP para consumir APIs REST ===
    // Core de Retrofit
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    
    // Convertidor Gson - Convierte JSON a objetos Kotlin automáticamente
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // === OKHTTP - Cliente HTTP de bajo nivel (usado por Retrofit) ===
    // Core de OkHttp
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    
    // Logging Interceptor - Para ver las peticiones y respuestas HTTP en logs
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // === GSON - Para serializar/deserializar JSON ===
    implementation("com.google.code.gson:gson:2.10.1")

    // === TESTING - Dependencias para pruebas (opcional pero recomendado) ===
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")

    // Material Design 3
    implementation("com.google.android.material:material:1.11.0")
}
