plugins {
    id("com.android.application") version "9.5.1"
}

android {
    namespace = "com.kuuzeeai.vidrio.prueba"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }
    defaultConfig {
        applicationId = "com.kuuzeeai.vidrio.prueba"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1"
        ndk { abiFilters += "arm64-v8a" }
    }
    signingConfigs {
        create("release") {
            storeFile = file("vidrio.jks")
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = "vidrio"
            keyPassword = System.getenv("KEYSTORE_PASSWORD")
        }
    }
    buildTypes {
        release { signingConfig = signingConfigs.getByName("release") }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation("org.mozilla.geckoview:geckoview-arm64-v8a:162.0.20261204170453")
}
