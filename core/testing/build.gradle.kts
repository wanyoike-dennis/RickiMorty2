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
    api(libs.junit)
    api(libs.mockk)
    api(libs.turbine)
    api(libs.kotlinx.coroutines.test)
    api(libs.okhttp.mockwebserver)
}
