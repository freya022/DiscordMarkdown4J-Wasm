plugins {
    kotlin("jvm") version "2.5.0"
    application
}

group = "dev.freya02"
version = "1.0-SNAPSHOT"

application {
    mainClass = "MainKt"
}

dependencies {
    implementation("org.slf4j:slf4j-api:2.0.20")
    implementation("ch.qos.logback:logback-classic:1.6.6")
    implementation("io.github.oshai:kotlin-logging-jvm:8.0.7")
    implementation("com.dylibso.chicory:runtime:1.7.5")
}

kotlin {
    jvmToolchain(25)
}
