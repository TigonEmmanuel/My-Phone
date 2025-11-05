// C:/Users/TECH-BRO/Desktop/REACT/MyPhone/settings.gradle.kts

pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
        // ✅ Required for newer Compose compiler snapshots (optional safeguard)
        maven("https://androidx.dev/storage/compose-compiler/repository/")
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // ✅ Optional but useful if you use some Google Maps extensions or ML Kit updates
        maven("https://maven.google.com")
    }
}

rootProject.name = "MyPhone"
include(":app")
