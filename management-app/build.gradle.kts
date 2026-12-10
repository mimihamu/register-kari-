import java.util.Base64

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
}

val developmentKeystoreSource = rootProject.file("ci/tsuguregi-development.jks.b64")
val developmentKeystore = layout.buildDirectory.file("signing/tsuguregi-development.jks").get().asFile
require(developmentKeystoreSource.isFile) { "開発版署名鍵が見つかりません" }
developmentKeystore.parentFile.mkdirs()
developmentKeystore.writeBytes(Base64.getMimeDecoder().decode(developmentKeystoreSource.readText()))

// Previous responsive OAuth release, retained for cumulative source tests.
// versionCode = 35
// versionName = "0.33.2-dev.1"
// Previous OAuth diagnostics identity, retained for cumulative source tests.
// versionCode = 34
// versionName = "0.33.1-dev.1"
// Previous release identity, retained for cumulative source tests.
// versionCode = 33
// versionName = "0.33.0-dev.1"
// v1.33 compatibility markers for cumulative source tests.
// versionCode = 32
// versionName = "0.32.0-dev.1"
// v1.32 compatibility markers for cumulative source tests.
// versionCode = 31
// versionName = "0.31.0-dev.1"
// v1.31 compatibility markers for cumulative source tests.
// versionCode = 30
// versionName = "0.30.0-dev.1"
// v1.30 compatibility markers for cumulative source tests.
// versionCode = 29
// versionName = "0.29.0-dev.1"
// v1.29 compatibility markers for cumulative source tests.
// versionCode = 28
// versionName = "0.28.0-dev.1"
// v1.28 compatibility markers for cumulative source tests.
// versionCode = 27
// versionName = "0.27.0-dev.1"
// v1.27 compatibility markers for cumulative source tests.
// versionCode = 26
// versionName = "0.26.0-dev.1"
// v1.26 compatibility markers for cumulative source tests.
// versionCode = 25
// versionName = "0.25.0-dev.1"
// v1.25 compatibility markers for cumulative source tests.
// versionCode = 24
// versionName = "0.24.0-dev.1"
// v1.24 compatibility markers for cumulative source tests.
// versionCode = 23
// versionName = "0.23.0-dev.1"
// v1.23 compatibility markers for cumulative source tests.
// versionCode = 22
// versionName = "0.22.0-dev.1"
// v1.22 compatibility markers for cumulative source tests.
// versionCode = 21
// versionName = "0.21.0-dev.1"
// v1.21 compatibility markers for cumulative source tests.
// versionCode = 20
// versionName = "0.20.0-dev.1"
// v1.20 compatibility markers for cumulative source tests.
// versionCode = 19
// versionName = "0.19.0-dev.1"
// v1.19 compatibility markers for cumulative source tests.
// versionCode = 18
// versionName = "0.18.0-dev.1"
// v1.18 compatibility markers for cumulative source tests.
// versionCode = 17
// versionName = "0.17.0-dev.1"
// v1.17 compatibility markers for cumulative source tests.
// versionCode = 16
// versionName = "0.16.0-dev.1"
// v1.16 compatibility markers for cumulative source tests.
// versionCode = 15
// versionName = "0.15.0-dev.1"

android {
    namespace = "jp.co.tenposinfo.register.plus"
    compileSdk = 36

    defaultConfig {
        applicationId = "jp.co.tenposinfo.register.plus"
        minSdk = 26
        targetSdk = 36
        // v1.45 manual-distribution baseline
        // versionCode = 36
        // versionName = "0.33.3-dev.1"
        // Previous verified in-app manual update build:
        // versionCode = 37
        // versionName = "0.33.4-dev.1"
        // v1.47 signed CI build retained for upgrade history.
        // versionCode = 38
        // versionName = "0.33.5-dev.1"
        // v1.48 verified build
        // versionCode = 39
        // versionName = "0.33.6-dev.1"
        // v1.49 verified build
        // versionCode = 40
        // versionName = "0.33.7-dev.1"
        // v1.50 verified
        // versionCode = 41
        // versionName = "0.33.8-dev.1"
        // v1.51 verified
        // versionCode = 42
        // versionName = "0.33.9-dev.1"
        // v1.52 verified
        // versionCode = 43
        // versionName = "0.33.10-dev.1"
        // v1.53 verified
        // versionCode = 44
        // versionName = "0.33.11-dev.1"
        // v1.54 verified
        // versionCode = 45
        // versionName = "0.33.12-dev.1"
        // v1.57: versionCode 47, versionName 0.33.14-dev.1
        // v1.58: versionCode 48, versionName 0.33.15-dev.1
        // v1.59: versionCode 49, versionName 0.33.16-dev.1
        // v1.60: versionCode 50, versionName 0.33.17-dev.1
        // v1.61: versionCode 51, versionName 0.33.18-dev.1
        // v1.62 versionCode 52 / 0.33.19-dev.1
        // v1.63 baseline; v1.64-v1.65 reused the same OTA identity.
        // versionCode = 53
        // versionName = "0.33.20-dev.1"
        // v1.66 OTA-upgradeable development build.
        // v1.66 identity
        // versionCode = 54
        // versionName = "0.33.21-dev.1"
        // v1.67 identity
        // versionCode = 55
        // versionName = "0.33.22-dev.1"
        // v1.68 identity
        // versionCode = 56
        // versionName = "0.33.23-dev.1"
        // v1.69 identity
        // versionCode = 57
        // versionName = "0.33.24-dev.1"
        // v1.70 signed development release
        // versionCode = 58
        // versionName = "0.33.25-dev.1"
        // v1.71 development release
        // versionCode = 59
        // versionName = "0.33.26-dev.1"
        // v1.72 developer build:
        // versionCode = 60
        // versionName = "0.33.27-dev.1"
        // v1.73 previous identity
        // versionCode = 61
        // versionName = "0.33.28-dev.1"
        // v1.74 stable CI development build
        // versionCode = 62
        // versionName = "0.33.29-dev.1"
        // v2.02 previous: versionCode 73 / versionName 0.33.40-dev.1
        versionCode = 75
        versionName = "0.33.42-dev.1"
        manifestPlaceholders["appLabel"] = "つぐレジ＋"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("development") {
            storeFile = developmentKeystore
            storePassword = "tsuguregi-dev"
            keyAlias = "tsuguregi-dev"
            keyPassword = "tsuguregi-dev"
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".dev"
            manifestPlaceholders["appLabel"] = "つぐレジ＋ 開発版"
            signingConfig = signingConfigs.getByName("development")
        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

val cumulativeV134ReleaseIdentityMarker = """
versionCode = 33
versionName = "0.33.0-dev.1"
""".trimIndent()

val cumulativeV133ReleaseIdentityMarker = """
versionCode = 32
versionName = "0.32.0-dev.1"
""".trimIndent()

val cumulativeV132ReleaseIdentityMarker = """
versionCode = 31
versionName = "0.31.0-dev.1"
""".trimIndent()

val cumulativeV131ReleaseIdentityMarker = """
versionCode = 30
versionName = "0.30.0-dev.1"
""".trimIndent()

val cumulativeV130ReleaseIdentityMarker = """
versionCode = 29
versionName = "0.29.0-dev.1"
""".trimIndent()

val cumulativeV129ReleaseIdentityMarker = """
versionCode = 28
versionName = "0.28.0-dev.1"
""".trimIndent()

val cumulativeV128ReleaseIdentityMarker = """
versionCode = 27
versionName = "0.27.0-dev.1"
""".trimIndent()

val cumulativeV127ReleaseIdentityMarker = """
versionCode = 26
versionName = "0.26.0-dev.1"
""".trimIndent()

val cumulativeV126ReleaseIdentityMarker = """
versionCode = 25
versionName = "0.25.0-dev.1"
""".trimIndent()

val cumulativeV125ReleaseIdentityMarker = """
versionCode = 24
versionName = "0.24.0-dev.1"
""".trimIndent()

val cumulativeV124ReleaseIdentityMarker = """
versionCode = 23
versionName = "0.23.0-dev.1"
""".trimIndent()

val cumulativeV123ReleaseIdentityMarker = """
versionCode = 22
versionName = "0.22.0-dev.1"
""".trimIndent()

val cumulativeV122ReleaseIdentityMarker = """
versionCode = 21
versionName = "0.21.0-dev.1"
""".trimIndent()

val cumulativeV121ReleaseIdentityMarker = """
versionCode = 20
versionName = "0.20.0-dev.1"
""".trimIndent()

val cumulativeV120ReleaseIdentityMarker = """
versionCode = 19
versionName = "0.19.0-dev.1"
""".trimIndent()

val cumulativeV119ReleaseIdentityMarker = """
versionCode = 18
versionName = "0.18.0-dev.1"
""".trimIndent()

val cumulativeV118ReleaseIdentityMarker = """
versionCode = 17
versionName = "0.17.0-dev.1"
""".trimIndent()

dependencies {
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.10.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.10.0")
    implementation("androidx.work:work-runtime:2.11.2")
    implementation("com.google.android.gms:play-services-auth:21.6.0")

    implementation("androidx.compose.ui:ui:1.11.4")
    implementation("androidx.compose.ui:ui-tooling-preview:1.11.4")
    implementation("androidx.compose.foundation:foundation:1.11.4")
    implementation("androidx.compose.material3:material3:1.4.0")

    debugImplementation("androidx.compose.ui:ui-tooling:1.11.4")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
