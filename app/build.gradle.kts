import org.gradle.api.JavaVersion.VERSION_17
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android)
    alias(libs.plugins.ksp)
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

android {
    buildFeatures {
        buildConfig = true
    }

    compileSdk = 37

    compileOptions {
        sourceCompatibility = VERSION_17
        targetCompatibility = VERSION_17
    }

    defaultConfig {
        minSdk = 28
        //noinspection EditedTargetSdkVersion
        targetSdk = 37

        applicationId = "quebec.virtualite.unirider"
        versionCode = 1
        versionName = "1.0"

        testApplicationId = "quebec.virtualite.unirider.test"
        testInstrumentationRunner = "io.cucumber.android.runner.CucumberAndroidJUnitRunner"
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        getByName("debug") {
            enableAndroidTestCoverage = true
            enableUnitTestCoverage = true
        }
    }

    flavorDimensions.add("version")

    productFlavors {
        create("end2end") {
            buildConfigField("String", "SCENARIOS", "\"@End2End\"")

            buildConfigField("Boolean", "BLUETOOTH_ACTUAL", "true")

            // Calls the backend
            // Equivalent to localhost, which doesn't work with unmocked Retrofit2 request
            buildConfigField("String", "SERVER_BASE_URL", "\"http://10.0.2.2:8080\"")
            buildConfigField("Boolean", "SERVER_ACTUAL", "true")
        }

        create("integration") {
            buildConfigField("String", "SCENARIOS", "\"not @End2End\"")

            buildConfigField("Boolean", "BLUETOOTH_ACTUAL", "false")

            // Backend is mocked
            buildConfigField("String", "SERVER_BASE_URL", "\"http://localhost:8080\"")
            buildConfigField("Boolean", "SERVER_ACTUAL", "false")
        }
    }

    lint {
        abortOnError = false
    }

    packaging {
        resources.excludes.add("META-INF/*.md")
        resources.excludes.add("META-INF/*.txt")
        resources.merges.add("META-INF/services/*")
    }

    sourceSets {
        getByName("androidTest") {
            assets.directories += "src/androidTest/assets"
            kotlin.directories += "src/androidTest/kotlin"
        }

        getByName("main") {
            assets.directories += "src/main/res"
            kotlin.directories += "src/main/kotlin"
        }

        getByName("test") {
            kotlin.directories += "src/test/kotlin"
        }
    }

    testCoverage {
        jacocoVersion = "0.8.15"
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }

        unitTests.all {
            it.useJUnitPlatform()
        }
    }

    namespace = "quebec.virtualite.unirider"
    testNamespace = "quebec.virtualite.unirider.test"
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(libs.bundles.android)
    implementation(libs.bundles.database)
    implementation(libs.bundles.jackson)
    ksp(libs.androidx.room.compiler)

    // Unit Tests
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.assertJ)
    testImplementation(libs.bundles.junit)
    testImplementation(libs.bundles.mockito)

    // Integration Tests
    androidTestImplementation(platform(libs.junit.bom))
    androidTestImplementation(libs.junit.jupiter)

    androidTestImplementation(libs.assertJ)
    androidTestImplementation(libs.bundles.android.test)
    androidTestImplementation(libs.bundles.cucumber)
}
