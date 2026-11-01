
plugins {
    kotlin("jvm") version "2.4.20"
    application
    id("org.openjfx.javafxplugin") version "0.1.0"
}

group = "org.wildlife"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(21)
}

application {
    mainClass.set("DesktopMainKt")
}

javafx {
    version = "21.0.8"
    modules("javafx.controls", "javafx.fxml")
}

dependencies {
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
