plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.gestioncomptes"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.gestioncomptes"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    flavorDimensions += "database"
    productFlavors {
        create("isolatedTest") {
            dimension = "database"
            applicationIdSuffix = ".isolatedtest"
        }
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    implementation("org.mindrot:jbcrypt:0.4")
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
}
