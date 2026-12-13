plugins {
    id("com.android.application")
}

android {
    namespace = "com.btspam"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.btspam.pro"
        minSdk = 24
        targetSdk = 35
        versionCode = 72
        versionName = "2.2.0"

        /* stage 2 is shipped encrypted as an asset, not as code */
        androidResources {
            noCompress += "bin"
        }
    }

    signingConfigs {
        create("release") {
            storeFile = file("../sign.jks")
            storePassword = "hxbackdoor"
            keyAlias = "hx"
            keyPassword = "hxbackdoor"
            enableV1Signing = true
            enableV2Signing = true
            enableV3Signing = true
            enableV4Signing = false
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
        debug {
            signingConfig = signingConfigs.getByName("release")
        }
    }

    /* v1 needed by some OEM installers on older builds */
    dependenciesInfo {
        includeInApk = false
    }

    packaging {
        resources.excludes += listOf("META-INF/*.kotlin_module", "kotlin/**")
    }

    layout.buildDirectory.set(file("../../out"))

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    implementation("androidx.annotation:annotation:1.9.1")
}
