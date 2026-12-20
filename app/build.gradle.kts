import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) {
        keystorePropsFile.inputStream().use { load(it) }
    }
}

android {
    namespace = "com.anatej.filemanager"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.anatej.filemanager"
        minSdk = 28
        targetSdk = 37
        versionCode = 5
        versionName = "1.3.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"


    }

    signingConfigs {
        if (keystoreProps.isNotEmpty()) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (keystoreProps.isNotEmpty()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    androidResources {
        localeFilters += "en"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += setOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                "/META-INF/LICENSE*",
                "/META-INF/NOTICE*",
                "/META-INF/DEPENDENCIES",
                "/META-INF/INDEX.LIST",
                "META-INF/*.kotlin_module",
            )
        }
    }

    splits {
        abi {
            isEnable = true
            reset()
            include("arm64-v8a", "armeabi-v7a", "x86_64")
            isUniversalApk = true
        }
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

// Commons Net 3.13.0 ships two permissive trust managers. FTPSTrustManager is
// unused. FTPSClient calls one static factory, supplied by our platform adapter.
// Use this artifact for compilation, tests and packaging alike.
val commonsNetUpstream = configurations.create("commonsNetUpstream") {
    isCanBeConsumed = false
    isTransitive = false
}
val commonsNetClasses = zipTree(commonsNetUpstream.elements.map { it.single().asFile })
val platformCommonsNet = tasks.register<Zip>("platformCommonsNet") {
    archiveFileName.set("commons-net-platform.jar")
    destinationDirectory.set(layout.buildDirectory.dir("platform-libs"))
    from(commonsNetClasses) {
        exclude(
            "org/apache/commons/net/ftp/FTPSTrustManager.class",
            "org/apache/commons/net/util/TrustManagerUtils.class",
            "org/apache/commons/net/util/TrustManagerUtils\$TrustManager.class",
        )
        // Keep upstream attribution in the APK despite generic META-INF exclusions.
        filesMatching(listOf("META-INF/LICENSE.txt", "META-INF/NOTICE.txt")) {
            path = "META-INF/commons-net/$name"
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.documentfile)
    implementation(libs.kotlinx.coroutines.android)

    // Archives: zip write plus zip/tar/gzip/bzip2/xz/7z/rar readers.
    implementation(libs.commons.compress)
    implementation(libs.xz)
    implementation(libs.junrar)

    // Remote storage: FTP/FTPS, SFTP, SMB and WebDAV.
    commonsNetUpstream(libs.commons.net)
    // The repackaged JAR does not carry the upstream POM's runtime dependency.
    implementation(libs.commons.io)
    implementation(files(platformCommonsNet))
    implementation(libs.sshj)
    implementation(libs.bcprov)
    implementation(libs.slf4j.nop)
    implementation(libs.jcifs.ng)
    implementation(libs.okhttp)

    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.json)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.espresso.core)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

// Keep the full native library set in the universal APK. Publish only one
// architecture-specific APK, even when more ABIs are available for testing.
androidComponents {
    onVariants { variant ->
        variant.outputs.forEach { output ->
            if (output.filters.any {
                    it.filterType == com.android.build.api.variant.FilterConfiguration.FilterType.ABI &&
                        it.identifier != "arm64-v8a"
                }) {
                output.enabled.set(false)
            }
        }
    }
}
