// Firebase включается только с конфигурацией своего проекта.
buildscript {
    if (file("google-services.json").isFile) {
        repositories { google(); mavenCentral() }
        dependencies {
            classpath("com.google.gms:google-services:4.6.0")
            classpath("com.google.firebase:firebase-crashlytics-gradle:3.0.8")
        }
    }
}
plugins { alias(libs.plugins.android.application) }

val firebase = file("google-services.json").isFile
if (firebase) {
    apply(plugin = "com.google.gms.google-services")
    apply(plugin = "com.google.firebase.crashlytics")
}

val keys = file(System.getProperty("user.home") + "/.android/projjx-lab8")
val password = System.getenv("STORE_PASSWORD")
    ?: keys.resolve("password.txt").takeIf { it.isFile }?.readText()?.trim()
val optimize = !providers.gradleProperty("noR8").isPresent

android {
    namespace = "com.example.projjx"
    compileSdk = 37
    buildFeatures { buildConfig = true }
    defaultConfig {
        applicationId = "kz.tenge.lab8"
        minSdk = 32
        targetSdk = 37
        versionCode = 10201
        versionName = "1.2.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    signingConfigs {
        if (password != null) {
            create("upload") {
                storeFile = keys.resolve("upload.jks")
                storePassword = password
                keyAlias = "upload"
                keyPassword = password
            }
        }
    }
    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            buildConfigField("String", "API_URL", "\"https://latest.currency-api.pages.dev/v1/currencies/kzt.json\"")
        }
        create("staging") {
            initWith(getByName("debug"))
            applicationIdSuffix = ".staging"
            matchingFallbacks += "debug"
            buildConfigField("String", "API_URL", "\"https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1/currencies/kzt.min.json\"")
        }
        release {
            signingConfig = signingConfigs.findByName("upload")
            isMinifyEnabled = optimize
            isShrinkResources = optimize
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            buildConfigField("String", "API_URL", "\"https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1/currencies/kzt.json\"")
        }
    }
    sourceSets["main"].java.srcDir(if (firebase) "src/online/java" else "src/offline/java")
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    if (firebase) {
        implementation(platform("com.google.firebase:firebase-bom:35.3.0"))
        implementation("com.google.firebase:firebase-analytics")
        implementation("com.google.firebase:firebase-crashlytics")
    }
}
