pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
<<<<<<< HEAD
}
=======
    plugins {
        // Android Gradle Plugin
        id("com.android.application") version "8.2.0"
        // Kotlin
        id("org.jetbrains.kotlin.android") version "1.9.0"


        // KSP (caso use)
        id("com.google.devtools.ksp") version "1.9.0-1.0.13"
    }
}

>>>>>>> 619ddf3e7b14fe59ad09e4404bcde61d05673f09
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "MyAppSaleOne"
<<<<<<< HEAD
include(":app")
=======
include(":app")
>>>>>>> 619ddf3e7b14fe59ad09e4404bcde61d05673f09
