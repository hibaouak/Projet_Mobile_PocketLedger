plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.projet_mobile_gestion_budget_personnel"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.projet_mobile_gestion_budget_personnel"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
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
}