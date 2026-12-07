plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.inventsolutions.rickimorty.core.database"
    compileSdk {
        version = release(37)
    }
    defaultConfig {
        minSdk = 24
    }
}
