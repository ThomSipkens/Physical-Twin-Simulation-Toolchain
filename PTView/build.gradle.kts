import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm")
    id("org.jetbrains.compose") version "1.12.0"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.20"
    id("org.jetbrains.compose.hot-reload") version "1.1.0"
}

group = "com.github.ThomSipkens"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    google()
}

dependencies {
    // This is the bridge. It gives the GUI access to your engine's logic.
    implementation(project(":PTEngine"))

    implementation(compose.desktop.currentOs)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.8.1")
    implementation("org.jetbrains.compose.ui:ui-tooling-preview:1.12.0")
}

compose.desktop {
    application {
        mainClass = "com.github.ThomSipkens.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "com.github.ThomSipkens"
            packageVersion = "1.0.0"
        }
    }
}