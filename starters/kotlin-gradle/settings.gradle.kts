// Maven Central rate-limits addresses that many builds share (HTTP 429), so its Google-hosted mirror
// is asked first; Central itself stays as the fallback.
pluginManagement {
    repositories {
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
    }
}

rootProject.name = "my-app"
