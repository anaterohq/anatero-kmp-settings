plugins {
    id("com.anatero.library")
    id("com.anatero.library-publish")
}

val multiplatformSettings = anatero.versions.multiplatform.settings.get()

kotlin {
    explicitApi()

    sourceSets {
        commonMain.dependencies {
            api("com.russhwolf:multiplatform-settings:$multiplatformSettings")
            api(anatero.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation("com.russhwolf:multiplatform-settings-test:$multiplatformSettings")
            implementation(anatero.kotlinx.coroutines.test)
        }
    }
}
