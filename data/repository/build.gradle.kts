plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.inventsolutions.rickimorty.data.repository"
    compileSdk {
        version = release(37)
    }
    defaultConfig {
        minSdk = 24
    }
}

dependencies {
    implementation(project(":data:remote"))
    implementation(project(":data:local"))
    implementation(project(":data:mapper"))
    implementation(project(":domain:repository"))
    implementation(project(":domain:usecase"))
}
