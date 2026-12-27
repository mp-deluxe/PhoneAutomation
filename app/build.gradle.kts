plugins {
    // Kotlin-Unterstützung ist ab AGP 9 eingebaut.
    id("com.android.application")
}

android {
    namespace = "de.mpdeluxe.phoneautomation"
    compileSdk = 36

    defaultConfig {
        applicationId = "de.mpdeluxe.phoneautomation"
        minSdk = 33
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}
