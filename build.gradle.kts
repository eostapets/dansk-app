import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    kotlin("multiplatform") version "1.9.24"
    kotlin("plugin.serialization") version "1.9.24"
    id("org.jetbrains.compose") version "1.6.11"
    id("com.android.application") version "8.2.2"
}

repositories {
    google()
    mavenCentral()
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
}

kotlin {
    androidTarget()
    jvm("desktop")

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material3)
                implementation(compose.ui)
                implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")
            }
        }
        // Intermediate source set for java.* code shared by both JVM targets
        // (android + desktop): ContentPack, BundleSync, ItemLoader, ContentPaths.
        val jvmShared by creating { dependsOn(commonMain) }
        val androidMain by getting {
            dependsOn(jvmShared)
            dependencies { implementation("androidx.activity:activity-compose:1.8.2") }
        }
        val desktopMain by getting {
            dependsOn(jvmShared)
            dependencies { implementation(compose.desktop.currentOs) }
        }
    }
}

android {
    namespace = "com.eostapets.dansk"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.eostapets.dansk"
        minSdk = 26
        targetSdk = 34
        versionCode = 2
        versionName = "0.2.0"
    }
    sourceSets["main"].manifest.srcFile("src/androidMain/AndroidManifest.xml")
    // bundled sample items (classpath resources) -> packaged into the APK
    sourceSets["main"].resources.srcDirs("src/commonMain/resources")
    buildTypes { getByName("release") { isMinifyEnabled = false } }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

compose.desktop {
    application {
        mainClass = "MainKt"
        nativeDistributions {
            // Linux: both .deb and .rpm (Fedora); mac .dmg; windows .msi.
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb, TargetFormat.Rpm)
            packageName = "Dansk"
            // Honest pre-release 0.2.0 stays on Linux (.deb/.rpm accept 0.x) and everywhere humans
            // look (git tag, in-app AppInfo.version, README). jpackage REFUSES major=0 for .dmg/.msi,
            // so only those installers carry a forced 1.0.0 — a tool floor, not a maturity claim.
            packageVersion = "0.2.0"
            macOS { packageVersion = "1.0.0" }
            windows { packageVersion = "1.0.0" }
        }
    }
}
