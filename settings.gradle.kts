pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    plugins {
        // Android Gradle Plugin
        id("com.android.application") version "8.2.0"
        // Kotlin
        id("org.jetbrains.kotlin.android") version "1.9.0"


        // KSP (caso use)
        id("com.google.devtools.ksp") version "1.9.0-1.0.13"
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "MyAppSaleOne"
include(":app")