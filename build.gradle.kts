import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("jvm") version "1.9.24"
    kotlin("plugin.serialization") version "1.9.24"
    id("org.jetbrains.compose") version "1.6.11"
    id("com.gradleup.shadow") version "8.3.0"
}

repositories {
    google()
    mavenCentral()
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
}

// Bundle skiko natives for ALL desktop OSes so ONE uber-jar runs on Mac/Win/Linux.
val skikoVersion = "0.8.4"

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")
    implementation("org.jetbrains.skiko:skiko-awt-runtime-windows-x64:$skikoVersion")
    implementation("org.jetbrains.skiko:skiko-awt-runtime-macos-x64:$skikoVersion")
    implementation("org.jetbrains.skiko:skiko-awt-runtime-macos-arm64:$skikoVersion")
    implementation("org.jetbrains.skiko:skiko-awt-runtime-linux-x64:$skikoVersion")
}

kotlin {
    jvmToolchain(17)
}

compose.desktop {
    application {
        mainClass = "MainKt"
        // Native installers (each builds only on its own OS via jpackage; bundles a JRE
        // so the user needs nothing installed). macOS .dmg = the daughter's build;
        // Msi/Deb are for the cross-platform GitHub Actions later.
        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "Dansk"
            packageVersion = "1.0.0"
            description = "DU2 Danish reading trainer"
            vendor = "Eugene Ostapets"
            macOS {
                bundleID = "com.eostapets.dansk"
            }
        }
    }
}

// `gradle shadowJar` -> build/libs/dansk-app.jar  (run anywhere: `java -jar dansk-app.jar`)
tasks.withType<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar> {
    archiveFileName.set("dansk-app.jar")
    manifest { attributes["Main-Class"] = "MainKt" }
    mergeServiceFiles()
}
