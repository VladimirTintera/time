plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.dokka) apply true
    alias(libs.plugins.nmcp.aggregation)
}

// The GitHub Pages site: API docs here, the web demo under demo/ (webApp:copyJsDistToSite). The publish workflow
// builds and deploys it after a release; nothing generated is committed.
dokka {
    dokkaPublications.html {
        outputDirectory.set(layout.buildDirectory.dir("site"))
        includes.from(project.layout.projectDirectory.file("README.md"))
    }
}

val localProperties = java.util.Properties().apply {
    val localPropertiesFile = rootProject.file("local.properties")
    if (localPropertiesFile.exists()) {
        localPropertiesFile.inputStream().use { load(it) }
    }
}

fun findPropertyOrLocal(name: String): String? {
    return project.findProperty(name) as? String
        ?: localProperties.getProperty(name)
        ?: System.getenv(name.uppercase().replace('.', '_'))
}

nmcpAggregation {
    centralPortal {
        username.set(findPropertyOrLocal("mavenCentralUsername"))
        password.set(findPropertyOrLocal("mavenCentralPassword"))
        publishingType.set("AUTOMATIC")
        publicationName.set("Release v${project.version}")
    }
}

dependencies {
    dokka(projects.locale)
    dokka(projects.time.core)
    dokka(projects.time.format)

    nmcpAggregation(projects.locale)
    nmcpAggregation(projects.time.core)
    nmcpAggregation(projects.time.format)
}

// Maven Central nekontroluje kontrolní součty podpisových souborů, takže je do
// nahrávaného archivu nepřidáváme - ušetří to ~2 soubory na každý publikovaný
// artefakt (viz docs/maven_central_publishing_limits_plan.md).
tasks.named<Zip>("nmcpZipAggregation") {
    exclude("**/*.asc.md5")
    exclude("**/*.asc.sha1")
    exclude("**/*.asc.sha256")
    exclude("**/*.asc.sha512")
}
