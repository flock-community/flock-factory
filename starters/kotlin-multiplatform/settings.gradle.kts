// Maven Central rate-limits addresses that many builds share (HTTP 429), so its Google-hosted mirror
// is asked first; Central itself stays as the fallback. The androidx libraries that Compose is built on
// are only in Google's own repository. It is asked for those alone and before the others: a refusal by
// Central for a library it never had would otherwise end the search.
pluginManagement {
    repositories {
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            content {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google.android")
            }
        }
        maven("https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
    }
}

rootProject.name = "my-app"

include("domain", "contract", "server", "app")
