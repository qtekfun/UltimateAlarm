import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.licensee)
}

/**
 * The app version lives in one place, `appVersion` in gradle.properties (SemVer). The version code
 * is derived from it, so it never depends on dates or the machine:
 * (MAJOR*10000 + MINOR*100 + PATCH) * 100 + 99. The 99 keeps it above the release candidates of old.
 */
val appVersion = providers.gradleProperty("appVersion").get()

fun versionCodeOf(version: String): Int {
    val match = Regex("""(\d+)\.(\d+)\.(\d+)""").matchEntire(version)
        ?: error("appVersion must be MAJOR.MINOR.PATCH: $version")
    val (major, minor, patch) = match.destructured.toList().map { it.toInt() }
    require(minor < 100 && patch < 100)
    return (major * 10_000 + minor * 100 + patch) * 100 + 99
}

android {
    namespace = "com.alforjadigital.ultimatealarm"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.alforjadigital.ultimatealarm"
        minSdk = 31
        targetSdk = 37
        versionCode = versionCodeOf(appVersion)
        versionName = appVersion
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Reproducible builds (F-Droid): no Google-encrypted dependency blob in the APK.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    buildTypes {
        debug {
            // Lets a debug build live next to a release build (different signing key).
            applicationIdSuffix = ".debug"
        }
        release {
            // Never signed by Gradle: the release workflow signs in a job of its own.
            // The git commit is not part of the APK: a build from a source tarball must match.
            vcsInfo.include = false
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    lint {
        abortOnError = true
        checkReleaseBuilds = true
        warningsAsErrors = false
    }

    androidResources {
        generateLocaleConfig = true
    }

    packaging {
        resources {
            // Debug probes of kotlinx.coroutines, only read by the debugger agent.
            excludes += "DebugProbesKt.bin"
            // Bouncy Castle message tables: unused, R8 strips the code but not these resources.
            excludes += "org/bouncycastle/**"
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

// Only free licenses may ship in the APK (F-Droid). Anything else fails the build.
licensee {
    allow("Apache-2.0")
    allow("MIT")
    allow("BSD-3-Clause")
    // Bouncy Castle: MIT-style licence without an SPDX id in its POM; only Argon2id is used (backup encryption).
    allowUrl("https://www.bouncycastle.org/licence.html")
}

dependencies {
    constraints {
        implementation("com.google.guava:guava:33.7.2-android") {
            because("other libraries ask for one with a known vulnerability (GHSA-xxph-c9ww-hj94)")
        }
    }

    implementation(project(":core:designsystem"))
    implementation(project(":core:scheduling"))
    implementation(project(":core:data"))
    implementation(project(":feature:alarms"))
    implementation(project(":feature:ringing"))
    implementation(project(":feature:holidays"))
    implementation(project(":feature:sounds"))
    implementation(project(":feature:clock"))
    implementation(project(":feature:backup"))
    implementation(project(":feature:onboarding"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose)
    implementation(libs.androidx.work.runtime)
    implementation(libs.kotlinx.coroutines.android)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.test.core.ktx)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
