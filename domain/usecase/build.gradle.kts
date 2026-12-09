plugins {
    alias(libs.plugins.android.library)
}

android {
    namespace = "com.inventsolutions.rickimorty.domain.usecase"
    compileSdk { version = release(37) }
    defaultConfig { minSdk = 24 }
}

dependencies {
    implementation(project(":domain:model"))
    implementation(project(":domain:repository"))
    implementation(libs.androidx.paging.runtime)
}