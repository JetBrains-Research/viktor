pluginManagement {
    repositories {
        // On CI route through JetBrains cache-redirector to avoid Maven Central / plugin portal 429 rate limits.
        // Skipped locally so IDEA Gradle import isn't slowed by the extra hop. CI is detected via -PbuildCounter,
        // which TeamCity always passes (-PbuildCounter=%build.counter%) and which is absent for local builds / IDEA import.
        if (providers.gradleProperty("buildCounter").isPresent || System.getenv("TEAMCITY_VERSION") != null) {
            maven("https://cache-redirector.jetbrains.com/plugins.gradle.org/m2")
            maven("https://cache-redirector.jetbrains.com/maven-central")
        } else {
            gradlePluginPortal()
            mavenCentral()
        }
    }
}

rootProject.name = "viktor"
