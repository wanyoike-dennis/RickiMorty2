plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}
android {
    namespace = "com.inventsolutions.rickimorty.data.repository"
    compileSdk { version = release(37) }
    defaultConfig { minSdk = 24 }
}
dependencies {
    implementation(project(":core:database"))
    implementation(project(":data:remote"))
    implementation(project(":data:local"))
    implementation(project(":data:mapper"))
    implementation(project(":domain:model"))
    implementation(project(":domain:repository"))
    implementation(project(":domain:usecase"))
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.paging.runtime)
    implementation(libs.room.ktx)
    implementation(libs.retrofit)
    implementation(libs.kotlinx.serialization.json)
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
}
