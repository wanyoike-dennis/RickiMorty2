plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.inventsolutions.rickimorty.core.testing"
    compileSdk {
        version = release(37)
    }
    defaultConfig {
        minSdk = 24
    }
}

dependencies {
    testImplementation(libs.junit)
}
