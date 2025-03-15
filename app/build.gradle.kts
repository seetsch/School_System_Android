    // Top-level build file where you can add configuration options common to all sub-projects/modules.
    plugins {
        id("com.android.application") // Apply the Android Gradle plugin
        id("org.jetbrains.kotlin.android")
        alias(libs.plugins.google.gms.google.services) // Apply the Kotlin Android plugin
    }

    android {
        namespace = "com.hasnain.studentsmanager"
        compileSdk = 35

        defaultConfig {
            applicationId = "com.hasnain.studentsmanager"
            minSdk = 24
            targetSdk = 34
            versionCode = 1
            versionName = "1.0"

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
            sourceCompatibility = JavaVersion.VERSION_1_8
            targetCompatibility = JavaVersion.VERSION_1_8
        }
        kotlinOptions {
            jvmTarget = "1.8"
        }
        buildFeatures {
            viewBinding = true
        }
    }

    dependencies {
        implementation("androidx.core:core-ktx:1.15.0")
        implementation("androidx.appcompat:appcompat:1.6.1")
        implementation("com.google.android.material:material:1.11.0")
        implementation("androidx.constraintlayout:constraintlayout:2.1.4")
        implementation("androidx.activity:activity-ktx:1.8.2")
        implementation(libs.firebase.database)
        implementation(libs.firebase.auth)
        implementation ("com.google.firebase:firebase-database:20.3.0")
        implementation(libs.androidx.activity)
        testImplementation("junit:junit:4.13.2")
        androidTestImplementation("androidx.test.ext:junit:1.1.5")
        androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")

        implementation ("androidx.work:work-runtime-ktx:2.8.0")

        implementation ("androidx.core:core-ktx:1.10.1")

        implementation ("com.airbnb.android:lottie:3.4.0")

    }