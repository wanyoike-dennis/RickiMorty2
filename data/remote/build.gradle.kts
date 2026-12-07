plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.inventsolutions.rickimorty.data.remote"
    compileSdk {
        version = release(37)
    }
    defaultConfig {
        minSdk = 24
    }
}

dependencies {
    implementation(project(":core:network"))
    implementation(project(":domain:model"))
    implementation(project(":domain:repository"))
}
