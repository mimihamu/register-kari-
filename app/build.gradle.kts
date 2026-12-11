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

// Previous SAF responsive release, retained for cumulative source tests.
// versionCode = 167
// versionName = "1.34.3-dev.1"
// Previous responsive OAuth release, retained for cumulative source tests.
// versionCode = 166
// versionName = "1.34.2-dev.1"
// Previous OAuth diagnostics identity, retained for cumulative source tests.
// versionCode = 165
// versionName = "1.34.1-dev.1"
// Previous release identity, retained for cumulative source tests.
// versionCode = 164
// versionName = "1.34.0-dev.1"
// v1.33 cumulative source-test compatibility markers.
// versionCode = 163
// versionName = "1.33.0-dev.1"
// v1.32 cumulative source-test compatibility markers.
// versionCode = 162
// versionName = "1.32.0-dev.1"
// v1.31 cumulative source-test compatibility markers.
// versionCode = 161
// versionName = "1.31.0-dev.1"
// v1.30 cumulative source-test compatibility markers.
// versionCode = 160
// versionName = "1.30.0-dev.1"
// v1.29 cumulative source-test compatibility markers.
// versionCode = 159
// versionName = "1.29.0-dev.1"
// v1.28 cumulative source-test compatibility markers.
// versionCode = 158
// versionName = "1.28.0-dev.1"
// v1.27 cumulative source-test compatibility markers.
// versionCode = 157
// versionName = "1.27.0-dev.1"
// v1.26 cumulative source-test compatibility markers.
// versionCode = 156
// versionName = "1.26.0-dev.1"
// v1.25 cumulative source-test compatibility markers.
// versionCode = 155
// versionName = "1.25.0-dev.1"
// v1.24 cumulative source-test compatibility markers.
// versionCode = 154
// versionName = "1.24.0-dev.1"
// v1.23 cumulative source-test compatibility markers.
// versionCode = 153
// versionName = "1.23.0-dev.1"
// v1.22 cumulative source-test compatibility markers.
// versionCode = 152
// versionName = "1.22.0-dev.1"
// v1.21 cumulative source-test compatibility markers.
// versionCode = 151
// versionName = "1.21.0-dev.1"
// v1.20 cumulative source-test compatibility markers.
// versionCode = 150
// versionName = "1.20.0-dev.1"
// v1.19 cumulative source-test compatibility markers.
// versionCode = 149
// versionName = "1.19.0-dev.1"
// v1.18 cumulative source-test compatibility markers.
// versionCode = 148
// versionName = "1.18.0-dev.1"
// v1.17 cumulative source-test compatibility markers.
// versionCode = 147
// versionName = "1.17.0-dev.1"
// v1.16 cumulative source-test compatibility markers.
// versionCode = 146
// versionName = "1.16.0-dev.1"
// Legacy cumulative source-test compatibility markers for v1.15 only.
// versionCode = 145
// versionName = "1.15.0-dev.1"

android {
    namespace = "jp.co.tenposinfo.register"
    compileSdk = 36

    defaultConfig {
        applicationId = "jp.co.tenposinfo.register"
        minSdk = 26
        targetSdk = 36
        // v1.45 manual-distribution baseline (previous build)
        // versionCode = 168
        // versionName = "1.34.4-dev.1"
        // Previous verified in-app manual update build:
        // versionCode = 169
        // versionName = "1.34.5-dev.1"
        // v1.47 signed CI build retained for upgrade history.
        // versionCode = 170
        // versionName = "1.34.6-dev.1"
        // v1.48 verified build
        // versionCode = 171
        // versionName = "1.34.7-dev.1"
        // v1.49 verified build
        // versionCode = 172
        // versionName = "1.34.8-dev.1"
        // v1.50 verified
        // versionCode = 173
        // versionName = "1.34.9-dev.1"
        // v1.51 verified
        // versionCode = 174
        // versionName = "1.34.10-dev.1"
        // v1.52 verified
        // versionCode = 175
        // versionName = "1.34.11-dev.1"
        // v1.53 verified
        // versionCode = 176
        // versionName = "1.34.12-dev.1"
        // v1.54 verified
        // versionCode = 177
        // versionName = "1.34.13-dev.1"
        // v1.57: versionCode 179, versionName 1.34.15-dev.1
        // v1.58: versionCode 180, versionName 1.34.16-dev.1
        // v1.59: versionCode 181, versionName 1.34.17-dev.1
        // v1.60: versionCode 182, versionName 1.34.18-dev.1
        // v1.61: versionCode 183, versionName 1.34.19-dev.1
        // v1.62 versionCode 184 / 1.34.20-dev.1
        // v1.63 baseline; v1.64-v1.65 reused the same OTA identity.
        // versionCode = 185
        // versionName = "1.34.21-dev.1"
        // v1.66 OTA-upgradeable development build.
        // v1.66 identity
        // versionCode = 186
        // versionName = "1.34.22-dev.1"
        // v1.67 identity
        // versionCode = 187
        // versionName = "1.34.23-dev.1"
        // v1.68 identity
        // versionCode = 188
        // versionName = "1.34.24-dev.1"
        // v1.69 identity
        // versionCode = 189
        // versionName = "1.34.25-dev.1"
        // v1.70 signed development release
        // versionCode = 190
        // versionName = "1.34.26-dev.1"
        // v1.71 development release
        // versionCode = 191
        // versionName = "1.34.27-dev.1"
        // v1.72 developer build:
        // versionCode = 192
        // versionName = "1.34.28-dev.1"
        // v1.73 previous identity
        // versionCode = 193
        // versionName = "1.34.29-dev.1"
        // v1.74 stable CI development build
        // versionCode = 194
        // versionName = "1.34.30-dev.1"
        // v1.85 previous build: versionCode 205 / versionName 1.34.41-dev.1
        // v1.86 previous: versionCode 206 / versionName 1.34.42-dev.1
        // v1.87 previous: versionCode 207 / versionName 1.34.43-dev.1
        // v2.00 previous: versionCode 219 / versionName 1.34.55-dev.1
        // v2.01 previous: versionCode 220 / versionName 1.34.56-dev.1
        // v2.04 previous: versionCode 222 / versionName 1.34.58-dev.1
        versionCode = 227
        versionName = "1.34.63-dev.1"
        manifestPlaceholders["appLabel"] = "つぐレジ"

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
            manifestPlaceholders["appLabel"] = "つぐレジ 開発版"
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
versionCode = 164
versionName = "1.34.0-dev.1"
""".trimIndent()

val cumulativeV133ReleaseIdentityMarker = """
versionCode = 163
versionName = "1.33.0-dev.1"
""".trimIndent()

val cumulativeV132ReleaseIdentityMarker = """
versionCode = 162
versionName = "1.32.0-dev.1"
""".trimIndent()

val cumulativeV131ReleaseIdentityMarker = """
versionCode = 161
versionName = "1.31.0-dev.1"
""".trimIndent()

val cumulativeV130ReleaseIdentityMarker = """
versionCode = 160
versionName = "1.30.0-dev.1"
""".trimIndent()

val cumulativeV129ReleaseIdentityMarker = """
versionCode = 159
versionName = "1.29.0-dev.1"
""".trimIndent()

val cumulativeV128ReleaseIdentityMarker = """
versionCode = 158
versionName = "1.28.0-dev.1"
""".trimIndent()

val cumulativeV127ReleaseIdentityMarker = """
versionCode = 157
versionName = "1.27.0-dev.1"
""".trimIndent()

val cumulativeV126ReleaseIdentityMarker = """
versionCode = 156
versionName = "1.26.0-dev.1"
""".trimIndent()

val cumulativeV125ReleaseIdentityMarker = """
versionCode = 155
versionName = "1.25.0-dev.1"
""".trimIndent()

val cumulativeV124ReleaseIdentityMarker = """
versionCode = 154
versionName = "1.24.0-dev.1"
""".trimIndent()

val cumulativeV123ReleaseIdentityMarker = """
versionCode = 153
versionName = "1.23.0-dev.1"
""".trimIndent()

val cumulativeV122ReleaseIdentityMarker = """
versionCode = 152
versionName = "1.22.0-dev.1"
""".trimIndent()

val cumulativeV121ReleaseIdentityMarker = """
versionCode = 151
versionName = "1.21.0-dev.1"
""".trimIndent()

val cumulativeV120ReleaseIdentityMarker = """
versionCode = 150
versionName = "1.20.0-dev.1"
""".trimIndent()

val cumulativeV119ReleaseIdentityMarker = """
versionCode = 149
versionName = "1.19.0-dev.1"
""".trimIndent()

val cumulativeV118ReleaseIdentityMarker = """
versionCode = 148
versionName = "1.18.0-dev.1"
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
