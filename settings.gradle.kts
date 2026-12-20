import java.util.Properties

pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "chinchon-android"

// Lógica pura del juego (Kotlin/JVM, sin dependencias de Android): compila y se testea en cualquier máquina.
include(":core")

// El módulo Android sólo se incluye si hay un SDK de Android disponible
// (local.properties -> sdk.dir, o las variables ANDROID_HOME / ANDROID_SDK_ROOT)
// y la carpeta app/ existe. Así `./gradlew :core:test` funciona también en
// máquinas / CI sin SDK instalado.
fun findAndroidSdk(): File? {
    val candidates = mutableListOf<String>()
    val localProps = File(rootDir, "local.properties")
    if (localProps.isFile) {
        val props = Properties()
        localProps.inputStream().use { props.load(it) }
        props.getProperty("sdk.dir")?.let { candidates += it }
    }
    System.getenv("ANDROID_HOME")?.let { candidates += it }
    System.getenv("ANDROID_SDK_ROOT")?.let { candidates += it }
    return candidates.filter { it.isNotBlank() }.map { File(it) }.firstOrNull { it.isDirectory }
}

val androidSdk = findAndroidSdk()
if (androidSdk != null && File(rootDir, "app/build.gradle.kts").isFile) {
    include(":app")
} else {
    logger.lifecycle(
        "chinchon-android: no se incluye el módulo :app " +
            "(falta el SDK de Android — definí sdk.dir en local.properties o ANDROID_HOME — o falta app/build.gradle.kts). " +
            "Sólo está disponible :core."
    )
}
