plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("org.sonarqube") version "3.3"
}

android {
    namespace = "com.example.myimgtopdfscanner"
    compileSdk = 35

    packaging {
        resources.excludes.add("META-INF/LICENSE.md")
        resources.excludes.add("META-INF/LICENSE-notice.md")
        resources.excludes.add("META-INF/DEPENDENCIES")
    }


    defaultConfig {
        applicationId = "com.example.myimgtopdfscanner"
        minSdk = 30
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug{
            enableUnitTestCoverage = true
            enableAndroidTestCoverage = true
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }

    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }

    sonarqube {
        properties {
            property("sonar.projectName", "Sonar MyImgToPdfScanner")
            property("sonar.projectKey", "Sonar-MyImgToPdfScanner")
            property("sonar.host.url", "http://localhost:9090")
            property("sonar.tests", "src/test/java,src/androidTest/java")
            property("sonar.test.inclusions", "**/*Test*/**")
            property("sonar.sourceEncoding", "UTF-8")
            property("sonar.sources", "src/main/java")
            property("sonar.token", "sqp_665920ef6a65fe08431a8a818d9cae8226d892fe")
            property("sonar.exclusions", "**/*Test*/**,**/*test*/**,"+
            "*.json," +
            "***/build/**, **/.gradle/**, **/dump_sys/**," +
            "**/.gradle/**," +
            "**/R.class")
        }
    }

    testOptions {
        packaging {
            jniLibs {
                useLegacyPackaging = true
            }
        }
    }

}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.lifecycle.viewmodel.android)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.picasso)
    implementation(libs.ucrop)

    androidTestImplementation(libs.sonarqube.gradle.plugin)
    androidTestImplementation(libs.androidx.junit.ktx)
    androidTestImplementation(libs.androidx.espresso.intents)
    androidTestImplementation(libs.androidx.espresso.contrib)
    androidTestImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.junit.jupiter)
    androidTestImplementation(libs.mockk.android)
    androidTestImplementation(libs.androidx.core.testing)

}

