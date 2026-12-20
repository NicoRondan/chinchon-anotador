import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Aplicación Android del anotador de Chinchón (Jetpack Compose).
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// Firma de release: se lee de <raíz>/keystore.properties si existe
// (storeFile, storePassword, keyAlias, keyPassword). Si no existe, el build
// de release queda sin firmar y no falla nada.
val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.isFile) {
        keystorePropsFile.inputStream().use { load(it) }
    }
}
val hasReleaseKeystore = keystorePropsFile.isFile &&
    listOf("storeFile", "storePassword", "keyAlias", "keyPassword")
        .all { !keystoreProps.getProperty(it).isNullOrBlank() }

android {
    namespace = "app.chinchon.anotador"
    compileSdk = 36
    // Fijado a propósito: AGP 8.13 usa por defecto Build Tools 35.0.0; así alcanza con tener instalada la 36.0.0.
    buildToolsVersion = "36.0.0"

    defaultConfig {
        applicationId = "app.chinchon.anotador"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"
    }

    signingConfigs {
        if (hasReleaseKeystore) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            signingConfig = signingConfigs.findByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    // Tests JVM (Robolectric): flujos de UI + catálogo de capturas (ver docs/CAPTURAS.md).
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all { test ->
                // Carpeta de las capturas: -Pshots.dir=screenshots/baseline (relativa a la raíz del proyecto).
                val shotsDir = rootProject.file(
                    providers.gradleProperty("shots.dir").orElse("screenshots/current").get(),
                )
                test.systemProperty("shots.dir", shotsDir.absolutePath)
                // Roborazzi sólo escribe PNG en modo "record".
                test.systemProperty("roborazzi.test.record", "true")
                // Render por hardware (HardwareRenderer + PixelCopy): sombras y elevación reales.
                test.systemProperty("robolectric.pixelCopyRenderMode", "hardware")
                test.maxHeapSize = "3g"
                test.testLogging { events("failed") }
                // Las capturas son un efecto lateral fuera de build/: nunca dar el test por "up-to-date"
                // ni traerlo de la caché de build.
                test.outputs.upToDateWhen { false }
                test.outputs.cacheIf { false }
            }
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":core"))

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.text)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.material3)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)

    // Manifest con la Activity vacía que usan los tests de Compose (sólo debug).
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.androidx.test.espresso.core)
}
