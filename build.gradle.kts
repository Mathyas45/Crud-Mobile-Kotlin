// Archivo build.gradle.kts del PROYECTO (raíz)
// Este archivo configura los plugins y repositorios a nivel de proyecto

plugins {
    // Plugin de Android para aplicaciones
    id("com.android.application") version "8.2.0" apply false
    
    // Plugin de Kotlin para Android
    id("org.jetbrains.kotlin.android") version "2.0.0" apply false
    
    // Plugin de Compose Compiler
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.0" apply false
}

// Tarea para limpiar el directorio build
tasks.register("clean", Delete::class) {
    delete(rootProject.buildDir)
}
