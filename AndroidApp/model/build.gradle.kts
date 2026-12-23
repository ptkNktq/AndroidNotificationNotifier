plugins {
    id("common.library")
    alias(libs.plugins.com.google.devtools.ksp)
    alias(libs.plugins.org.jetbrains.kotlin.serialization)
}

android {
    namespace = "me.nya_n.notificationnotifier.model"
}

dependencies {
    api(libs.kotlinx.serialization.json)

    // androidx
    // room
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)

    // その他
    api(libs.com.google.code.gson)
}
