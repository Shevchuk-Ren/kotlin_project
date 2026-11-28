plugins {
    kotlin("jvm") version "2.4.20"
    kotlin("plugin.serialization") version "2.4.20"
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "org.wildlife"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(25)
}

application {
    mainClass.set("DesktopMainKt")
    applicationDefaultJvmArgs = listOf(
        "--enable-native-access=javafx.graphics",
    )
}

javafx {
    version = "25.0.1"
    modules("javafx.controls", "javafx.fxml")
}

dependencies {
    testImplementation(kotlin("test"))
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.11.0")
}

tasks.test {
    useJUnitPlatform()
}
