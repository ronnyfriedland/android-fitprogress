plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
fun gitOutput(vararg args: String): String? = try {
    providers.exec {
        commandLine("git", *args)
    }.standardOutput.asText.get().trim().ifEmpty { null }
} catch (e: Exception) {
    logger.warn("git ${args.joinToString(" ")} fehlgeschlagen: ${e.message}")
    null
}

val gitVersionName = gitOutput("describe", "--tags", "--always", "--dirty") ?: "0.0.0-dev"
val gitVersionCode = gitOutput("rev-list", "--count", "HEAD")?.toIntOrNull() ?: 1

android {
    namespace = "de.ronnyfriedland"
    compileSdk = 35
    defaultConfig {
        applicationId = "de.ronnyfriedland"
        minSdk = 35
        targetSdk = 35
        versionCode = gitVersionCode
        versionName = gitVersionName
    }
    // Keep Java and Kotlin bytecode targets aligned (also when Android Studio runs on JDK 21).
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    debugImplementation("androidx.compose.ui:ui-tooling")
}
