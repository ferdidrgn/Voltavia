plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
    id("com.android.application")
}

// Compose 1.13 UI-test transitives request newer Futures than
// ProfileInstaller 1.4.0's strict 1.1.0 constraint. Futures 1.3.0 is binary
// compatible and is the current stable AndroidX release.
configurations.configureEach {
    resolutionStrategy.force("androidx.concurrent:concurrent-futures:1.3.0")
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }
    iosArm64 {
        binaries.framework {
            baseName = "VoltaviaShared"
            linkerOpts(
                "-lc++", "-lz",
                "-framework", "CoreFoundation",
                "-framework", "CoreGraphics",
                "-framework", "CoreText",
                "-framework", "Foundation",
                "-framework", "ImageIO",
                "-framework", "Metal",
                "-framework", "QuartzCore",
            )
        }
    }
    iosSimulatorArm64 {
        binaries.framework {
            baseName = "VoltaviaShared"
            linkerOpts(
                "-lc++", "-lz",
                "-framework", "CoreFoundation",
                "-framework", "CoreGraphics",
                "-framework", "CoreText",
                "-framework", "Foundation",
                "-framework", "ImageIO",
                "-framework", "Metal",
                "-framework", "QuartzCore",
            )
        }
    }
    wasmJs {
        browser()
        binaries.executable()
    }

    sourceSets {
        androidInstrumentedTest.dependencies {
            implementation("androidx.compose.ui:ui-test-junit4:1.13.0")
            implementation("androidx.test.ext:junit:1.3.0")
            implementation("androidx.test:runner:1.7.0")
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation("org.jetbrains.compose.material3:material3:1.11.0-alpha07")
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation("org.maplibre.compose:maplibre-compose:0.21.0")
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
            implementation("androidx.datastore:datastore-core:1.3.0")
            implementation("androidx.datastore:datastore-core-okio:1.3.0")
            implementation("androidx.datastore:datastore-preferences-core:1.3.0")
            implementation("com.squareup.okio:okio:3.16.0")
        }
        androidMain.dependencies {
            implementation("androidx.activity:activity-compose:1.12.0")
            implementation("org.maplibre.compose:location:0.21.0")
            runtimeOnly("org.maplibre.compose:maplibre-compose-runtime-opengl-android:0.21.0")
            implementation("io.ktor:ktor-client-core:3.6.2")
            implementation("io.ktor:ktor-client-cio:3.6.2")
        }
        iosMain.dependencies {
            implementation("io.ktor:ktor-client-core:3.6.2")
            implementation("io.ktor:ktor-client-cio:3.6.2")
        }
    }
}

compose.resources {
    packageOfResClass = "com.ferdidrgn.voltavia.kmp.generated.resources"
    generateResClass = always
}

android {
    namespace = "com.ferdidrgn.voltavia.kmp"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.ferdidrgn.voltavia.kmp"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        getByName("release") {
            // Allows the local Macrobenchmark task to install a release build
            // with the machine's debug key. Never enable for distribution.
            if (providers.gradleProperty("localBenchmarkSigning").orNull == "true") {
                signingConfig = signingConfigs.getByName("debug")
            }
        }
    }

    testOptions { animationsDisabled = true }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    debugImplementation("androidx.compose.ui:ui-test-manifest:1.12.1")
}
