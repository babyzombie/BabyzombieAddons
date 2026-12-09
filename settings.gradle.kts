pluginManagement {
    repositories {
        maven {
            name = "Fabric"
            url = uri("https://maven.fabricmc.net/")
        }
        maven {
            name = "KikuGie"
            url = uri("https://maven.kikugie.dev/releases")
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10"
}

stonecutter {
    // 共享源码在根 src/，每个版本各自生成到 versions/<版本>/build/generated
    centralScript = "build.gradle.kts"

    create(rootProject) {
        versions("26.2", "26.3")
        vcsVersion = "26.2"
    }
}
