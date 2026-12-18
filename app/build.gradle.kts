// AGP 9 already compiles Kotlin on its own (no separate Kotlin plugin needed).
plugins {
    id("com.android.application")
}

android {
    namespace = "com.example.fittrack"
    // 36 é o maior que o AGP 9.0 suporta (o 37 exige AGP 9.1.1)
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.fittrack"
        minSdk = 26
        // 34 keeps the old layout behavior: with 35+ Android forces edge-to-edge
        // and the screen titles would sit under the status bar.
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.1")
    implementation("androidx.constraintlayout:constraintlayout:2.2.1")
    implementation("com.google.android.material:material:1.12.0")
}
