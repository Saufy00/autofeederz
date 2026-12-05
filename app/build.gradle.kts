plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.detekt)
    alias(libs.plugins.ktlint)
}

android {
    namespace = "com.vierro.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.vierro.app"
        minSdk = 29
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    val keystorePath = System.getenv("KEYSTORE_FILE").orEmpty()
    val allowDebugStagingSigning =
        providers.gradleProperty("allowDebugStagingSigning").orNull?.toBoolean() == true
    signingConfigs {
        if (keystorePath.isNotBlank()) {
            val storePwd = System.getenv("KEYSTORE_PASSWORD").orEmpty()
            val alias = System.getenv("KEY_ALIAS").orEmpty()
            val keyPwd = System.getenv("KEY_PASSWORD").orEmpty()
            require(storePwd.isNotBlank() && alias.isNotBlank() && keyPwd.isNotBlank()) {
                "KEYSTORE_FILE requires KEYSTORE_PASSWORD, KEY_ALIAS, and KEY_PASSWORD."
            }
            create("staging") {
                storeFile = rootProject.file(keystorePath)
                storePassword = storePwd
                keyAlias = alias
                keyPassword = keyPwd
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
        create("stagingRelease") {
            initWith(getByName("release"))
            matchingFallbacks += listOf("release")
            val stagingSigning = signingConfigs.findByName("staging")
            signingConfig =
                when {
                    stagingSigning != null -> stagingSigning
                    allowDebugStagingSigning -> signingConfigs.getByName("debug")
                    else -> null
                }
        }
    }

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
}

ktlint {
    android.set(true)
    ignoreFailures.set(false)
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
}

configurations.configureEach {
    resolutionStrategy.force(
        "ch.qos.logback:logback-classic:1.5.38",
        "ch.qos.logback:logback-core:1.5.38",
    )
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.window.size)

    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
