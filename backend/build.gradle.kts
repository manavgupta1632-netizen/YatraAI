plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

kotlin {
    jvmToolchain(17)
}

application {
    mainClass.set("com.yatra.ai.backend.ServerKt")
}

dependencies {
    implementation("io.ktor:ktor-client-cio:${libs.versions.ktor.get()}")
    testImplementation("io.ktor:ktor-client-mock:${libs.versions.ktor.get()}")
    implementation(project(":shared"))
    implementation("io.ktor:ktor-server-cio:${libs.versions.ktor.get()}")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
    testImplementation("io.ktor:ktor-server-test-host:${libs.versions.ktor.get()}")
    testImplementation(libs.junit)
}
