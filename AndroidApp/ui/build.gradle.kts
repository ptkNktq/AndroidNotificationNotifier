plugins {
    id("common.library.compose")
    alias(libs.plugins.screenshot)
    alias(libs.plugins.org.jetbrains.kotlin.serialization)
}

android {
    namespace = "me.nya_n.notificationnotifier.ui"
    experimentalProperties["android.experimental.enableScreenshotTest"] = true
}

dependencies {
    implementation(project(":domain"))

    implementation(libs.kotlinx.serialization.json)

    // androidx
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.splashscreen)
    // compose
    val composeBom = platform(libs.androidx.compose.bom)
    implementation(composeBom)
    androidTestImplementation(composeBom)
    debugImplementation(libs.androidx.compose.ui.tooling)
    screenshotTestImplementation(libs.androidx.compose.ui.tooling)
    screenshotTestImplementation(libs.screenshot.validation.api)
    implementation(libs.bundles.androidx.compose)

    // その他
    implementation(libs.io.insert.koin)
    implementation(libs.io.insert.koin.compose)
    implementation(libs.about.libraries.compose.core)
    implementation(libs.about.libraries.compose.m3)
}
