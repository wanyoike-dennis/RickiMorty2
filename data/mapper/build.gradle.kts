plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.inventsolutions.rickimorty.data.mapper"
    compileSdk { version = release(37) }
    defaultConfig { minSdk = 24 }
}

dependencies {
    implementation(project(":domain:model"))
    implementation(project(":core:database"))
    implementation(project(":data:remote"))
    testImplementation(libs.junit)
}