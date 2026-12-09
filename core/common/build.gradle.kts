plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.inventsolutions.rickimorty.core.common"
    compileSdk {
        version = release(37)
    }
    defaultConfig {
        minSdk = 24
    }
}
