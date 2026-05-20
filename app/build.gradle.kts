plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.appreceitas"
    compileSdk {

        version = release(36) {
            minorApiLevel = 1
        }

        buildFeatures {

            buildConfig = true
        }

    }

    defaultConfig {

        applicationId = "com.example.appreceitas"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        val spoonacularApiKey: String =
            project.rootProject.file("local.properties")
                .readLines()
                .find {
                    it.startsWith("SPOONACULAR_API_KEY=")
                }
                ?.substringAfter("=")
                ?: ""

        buildConfigField(
            "String",
            "SPOONACULAR_API_KEY",
            "\"$spoonacularApiKey\""
        )

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("com.google.mlkit:translate:17.0.2")
}