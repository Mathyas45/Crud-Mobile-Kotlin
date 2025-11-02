// Archivo settings.gradle.kts
// Configura los repositorios de plugins y los módulos del proyecto

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

// Nombre del proyecto raíz
rootProject.name = "UserApp"

// Incluye el módulo app
include(":app")
