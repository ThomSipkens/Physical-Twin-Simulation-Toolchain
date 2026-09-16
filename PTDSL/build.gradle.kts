plugins {
    kotlin("jvm")
    kotlin("plugin.serialization")
}

group = "com.github.ThomSipkens"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
}

tasks.test {
    useJUnitPlatform()
}

tasks.jar {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })

    // Prevents security signature errors from bundled META-INF files
    exclude("META-INF/*.SF", "META-INF/*.DSA", "META-INF/*.RSA")
}