plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.esfocar"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.esfocar"
        minSdk = 33
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // URL del microservicio Spring Boot. Se cambia en gradle.properties (ESFOCAR_API_URL):
        //   Emulador:        http://10.0.2.2:8080/
        //   Celular físico:  http://IP_DE_TU_PC:8080/
        val apiUrl = (findProperty("ESFOCAR_API_URL") as String?) ?: "http://10.0.2.2:8080/"
        buildConfigField("String", "API_URL", "\"$apiUrl\"")
    }

    // Firma del APK release. Llave: esfocar-key.jks (raíz del proyecto).
    // Las contraseñas y el alias se leen desde gradle.properties.
    signingConfigs {
        create("release") {
            storeFile = rootProject.file("esfocar-key.jks")
            storePassword = findProperty("ESFOCAR_STORE_PASSWORD") as String?
            keyAlias = findProperty("ESFOCAR_KEY_ALIAS") as String?
            keyPassword = findProperty("ESFOCAR_KEY_PASSWORD") as String?
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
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
    buildFeatures {
        compose = true
        buildConfig = true
    }
    testOptions {
        unitTests {
            isReturnDefaultValues = true
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.compose.material:material-icons-extended")

    // ViewModel + corrutinas
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    // Consumo de APIs (microservicio propio + API externa)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Pruebas unitarias
    testImplementation(libs.junit)
    testImplementation("io.mockk:mockk:1.13.13")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
