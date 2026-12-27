plugins {
    id("org.jetbrains.kotlin.jvm")
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    testImplementation(libs.konsist)
    testImplementation(libs.kotlin.test.junit5)
    testRuntimeOnly(libs.junit.jupiter.engine)
    testRuntimeOnly(libs.junit.platform.launcher)
}

val domainSources = rootProject.layout.projectDirectory.dir("core/domain/src/commonMain")

tasks.test {
    useJUnitPlatform()
    workingDir(rootProject.layout.projectDirectory)
    inputs.dir(domainSources).withPathSensitivity(PathSensitivity.RELATIVE)
}
