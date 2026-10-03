plugins {
    // TODO There is an experimental compoonent for ToolTipArea in the current (2.4.20) Kotlin version. Verify when changing versions (TaskBarComposable).
    kotlin("plugin.serialization") version "2.4.20" apply false
    kotlin("jvm") version "2.4.20" apply false
}

repositories {
    mavenCentral()
}