plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.inventsolutions.rickimorty.data.local"
    compileSdk { version = release(37) }
    defaultConfig { minSdk = 24 }
}

dependencies {
    implementation(project(":core:database"))
    implementation(project(":domain:model"))
    implementation(project(":domain:repository"))
    implementation(libs.androidx.paging.runtime)
}