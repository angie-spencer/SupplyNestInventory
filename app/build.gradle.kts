plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.realm.kotlin)
    // Temporarily disabled until google-services.json is added
    // alias(libs.plugins.google.services)
    // alias(libs.plugins.firebase.crashlytics)
}

android {
    namespace = "com.example.supplynestinventory"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.supplynestinventory"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        
        // Load API key from local.properties
        val properties = org.jetbrains.kotlin.konan.properties.Properties()
        val localPropertiesFile = rootProject.file("local.properties")
        if (localPropertiesFile.exists()) {
            properties.load(localPropertiesFile.inputStream())
        }
        
        // Add API key to BuildConfig (empty string if not found)
        buildConfigField("String", "UPC_API_KEY", "\"${properties.getProperty("upc.api.key", "")}\"")
        buildConfigField("String", "UPC_BASE_URL", "\"https://api.upcitemdb.com/prod/trial/\"")
    }

    // Signing configuration for release builds
    signingConfigs {
        create("release") {
            // Load signing properties from local.properties
            val properties = org.jetbrains.kotlin.konan.properties.Properties()
            val localPropertiesFile = rootProject.file("local.properties")
            if (localPropertiesFile.exists()) {
                properties.load(localPropertiesFile.inputStream())
            }
            
            // Get signing properties (use environment variables as fallback for CI/CD)
            val keystorePath = properties.getProperty("release.keystore.path")
                ?: System.getenv("RELEASE_KEYSTORE_PATH")
            val keystorePassword = properties.getProperty("release.keystore.password")
                ?: System.getenv("RELEASE_KEYSTORE_PASSWORD")
            val keyAlias = properties.getProperty("release.key.alias")
                ?: System.getenv("RELEASE_KEY_ALIAS")
            val keyPassword = properties.getProperty("release.key.password")
                ?: System.getenv("RELEASE_KEY_PASSWORD")
            
            // Only configure signing if all properties are present
            if (keystorePath != null && keystorePassword != null && keyAlias != null && keyPassword != null) {
                storeFile = file(keystorePath)
                storePassword = keystorePassword
                this.keyAlias = keyAlias
                this.keyPassword = keyPassword
            } else {
                // Log warning but allow build to continue (useful for development)
                println("⚠️  Release signing not configured. Set signing properties in local.properties or environment variables.")
                println("   See APP_SIGNING.md for instructions.")
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField("Boolean", "ENABLE_LOGGING", "true")
            // Debug builds use the default debug signing key
        }
        release {
            // Use release signing configuration if available, otherwise fall back to debug key
            if (signingConfigs.findByName("release")?.storeFile?.exists() == true) {
                signingConfig = signingConfigs.getByName("release")
            } else {
                println("⚠️  Using debug signing key for release build. This APK cannot be published to Play Store!")
            }
            
            isMinifyEnabled = true
            isShrinkResources = true
            buildConfigField("Boolean", "ENABLE_LOGGING", "false")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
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
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf(
            "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi"
        )
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.navigation.compose)
    implementation("androidx.compose.material:material-icons-extended")
    
    // Realm Kotlin
    implementation("io.realm.kotlin:library-base:${libs.versions.realmKotlin.get()}")
    
    // CameraX
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    
    // ML Kit Barcode Scanning
    implementation(libs.mlkit.barcode.scanning)
    
    // Retrofit & OkHttp
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    
    // Lifecycle
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    
    // Firebase Crashlytics (temporarily disabled until google-services.json is added)
    // implementation(platform(libs.firebase.bom))
    // implementation(libs.firebase.crashlytics)
    // implementation(libs.firebase.analytics)
    
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}