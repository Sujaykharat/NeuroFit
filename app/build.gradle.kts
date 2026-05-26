import java.util.Properties

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.android)
  alias(libs.plugins.kotlin.serialization)
  alias(libs.plugins.hilt)
  alias(libs.plugins.google.services)
  kotlin("kapt")
}

kotlin {
  jvmToolchain(17)
}

android {
  namespace = "com.sujay.fitness"
  compileSdk = 35

  defaultConfig {
    applicationId = "com.sujay.fitness"
    minSdk = 26
    targetSdk = 35
    versionCode = 1
    versionName = "1.0.0"

    // ── Load GEMINI_API_KEY from local.properties ─────────────────────────
    val localProperties = Properties()
    val localPropertiesFile = rootProject.file("local.properties")

    if (localPropertiesFile.exists()) {
      localProperties.load(localPropertiesFile.inputStream())
    }

    val apiKey = localProperties.getProperty("GEMINI_API_KEY")?.trim() ?: ""

    if (apiKey.isEmpty()) {
      println("⚠️  WARNING: GEMINI_API_KEY is missing from local.properties")
    } else {
      println("✅  GEMINI_API_KEY loaded (length=${apiKey.length})")
    }

    buildConfigField("String", "GEMINI_API_KEY", "\"$apiKey\"")
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      proguardFiles(
        getDefaultProguardFile("proguard-android-optimize.txt"),
        "proguard-rules.pro",
      )
    }
    debug {
      isMinifyEnabled = false
    }
  }

  buildFeatures {
    compose = true
    buildConfig = true
  }

  composeOptions {
    kotlinCompilerExtensionVersion = "1.5.14"
  }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }

  kotlinOptions {
    jvmTarget = "17"
  }

  packaging {
    resources {
      // The generativeai SDK bundles its own protobuf/grpc META-INF files
      // that clash with other dependencies — exclude them all here.
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
      excludes += "/META-INF/DEPENDENCIES"
      excludes += "META-INF/INDEX.LIST"
      excludes += "META-INF/io.netty.versions.properties"
    }
  }

  // ── Force consistent kotlinx-serialization version across all deps ────────
  // The google-generativeai SDK pulls in an older serialization-json version
  // that conflicts with the one used by Ktor. This resolution block pins
  // everything to 1.6.3 which is compatible with Kotlin 1.9.x / 2.0.x.
  configurations.all {
    resolutionStrategy {
      force("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")
      force("org.jetbrains.kotlinx:kotlinx-serialization-core:1.6.3")

      // Also force a consistent okhttp version — generativeai and ktor
      // both pull different okhttp versions which can cause runtime crashes.
      force("com.squareup.okhttp3:okhttp:4.12.0")
    }
  }
}

dependencies {
  // ── AndroidX core ─────────────────────────────────────────────────────────
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.activity.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)

  // ── Compose BOM (pins all compose versions consistently) ─────────────────
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.material.icons.extended)
  debugImplementation(libs.androidx.compose.ui.tooling)

  // ── Navigation ────────────────────────────────────────────────────────────
  implementation(libs.androidx.navigation.compose)

  // ── Coroutines ────────────────────────────────────────────────────────────
  implementation(libs.kotlinx.coroutines.android)

  // ── Serialization ─────────────────────────────────────────────────────────
  implementation(libs.kotlinx.serialization.json)

  // ── Ktor (HTTP client) ────────────────────────────────────────────────────
  implementation(libs.ktor.client.okhttp)
  implementation(libs.ktor.client.content.negotiation)
  implementation(libs.ktor.serialization.kotlinx.json)

  // ── Hilt DI ───────────────────────────────────────────────────────────────
  implementation(libs.hilt.android)
  kapt(libs.hilt.compiler)
  implementation(libs.hilt.navigation.compose)

  // ── Firebase ──────────────────────────────────────────────────────────────
  // BOM manages all firebase versions — do NOT specify versions on individual libs.
  implementation(platform(libs.firebase.bom))
  implementation(libs.firebase.auth)
  implementation(libs.firebase.firestore)
  implementation(libs.firebase.messaging)
  implementation(libs.play.services.auth)

  // ── DataStore ─────────────────────────────────────────────────────────────
  implementation(libs.androidx.datastore.preferences)

  // ── Room ──────────────────────────────────────────────────────────────────
  implementation(libs.room.runtime)
  implementation(libs.room.ktx)
  kapt(libs.room.compiler)
}

kapt {
  correctErrorTypes = true
}