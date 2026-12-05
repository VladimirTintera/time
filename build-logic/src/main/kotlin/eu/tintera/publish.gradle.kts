package eu.tintera

import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.plugins.signing.SigningExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import java.util.Properties

plugins {
    id("maven-publish")
    signing
    id("com.gradleup.nmcp")
}

// Moduly v :time publikujeme s prefixem "time-" (time-core, time-format-jvm, ...), jinak by skupina eu.tintera.time
// obsahovala artefakty jako core-jvm. Prefix se přidá jen jednou, i když se pro publikaci zavolá víckrát.
fun MavenPublication.prefixTimeArtifactId() {
    if (project.path.startsWith(":time:") && !artifactId.startsWith("time-")) {
        artifactId = "time-$artifactId"
    }
}

// Kotlin plugin nastaví artifactId cílových publikací (core-jvm, format-js, ...) až po vytvoření publikace, takže by
// přepsal prefix z publications.withType níže. Akce z mavenPublication {} pouští až po svém nastavení.
pluginManager.withPlugin("org.jetbrains.kotlin.multiplatform") {
    extensions.configure<KotlinMultiplatformExtension> {
        targets.configureEach {
            mavenPublication { prefixTimeArtifactId() }
        }
    }
}

// Load properties from local.properties if it exists
val localProperties = Properties()
val localPropertiesFile = project.rootProject.file("local.properties")
if (localPropertiesFile.exists()) {
    localPropertiesFile.inputStream().use { localProperties.load(it) }
}

fun findPropertyOrLocal(name: String): String? {
    return project.findProperty(name) as? String
        ?: localProperties.getProperty(name)
        ?: System.getenv(name.uppercase().replace('.', '_'))
}

configure<PublishingExtension> {
    publications.withType<MavenPublication> {
        // Maven Central vyžaduje přítomnost javadoc JARu, ale nekontroluje jeho obsah.
        // Publikujeme proto prázdný JAR - plná Dokka dokumentace se generuje do docs/
        // a hostuje na GitHub Pages. Balení Dokka HTML sem by znamenalo desítky kopií
        // celé dokumentace v jednom release (viz docs/maven_central_publishing_limits_plan.md).
        val javadocJar = tasks.register("${name}JavadocJar", Jar::class.java) {
            description = "Empty javadoc JAR required by Maven Central for publication '$name'."
            archiveClassifier.set("javadoc")
            archiveBaseName.set("${project.name}-${name}")
        }
        artifact(javadocJar)

        // Kořenová publikace (time-core) a Android (time-core-android); ostatní cíle viz mavenPublication výše.
        prefixTimeArtifactId()

        pom {
            name.set(project.name)
            description.set("KMPTime library module - ${project.name}")
            url.set("https://github.com/VladimirTintera/time")
            licenses {
                license {
                    name.set("The Apache License, Version 2.0")
                    url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                }
            }
            developers {
                developer {
                    id.set("vtintera")
                    name.set("Vladimír Tintěra")
                    email.set("vladimir.tintera@gmail.com")
                }
            }
            scm {
                connection.set("scm:git:git://github.com/VladimirTintera/time.git")
                developerConnection.set("scm:git:ssh://github.com/VladimirTintera/time.git")
                url.set("https://github.com/VladimirTintera/time")
            }
        }
    }

    repositories {
        maven {
            name = "localRepo"
            // File.toURI() escapuje cestu korektně i na Windows (backslashe, písmeno disku).
            url = rootProject.layout.buildDirectory.dir("local-repo").get().asFile.toURI()
        }
    }
}

configure<SigningExtension> {
    val signingKey = findPropertyOrLocal("signing.key")
    val hasSigningKey = !signingKey.isNullOrEmpty()

    if (hasSigningKey) {
        val keyId = findPropertyOrLocal("signing.keyId")
        val password = findPropertyOrLocal("signing.password")
        if (!keyId.isNullOrEmpty()) {
            useInMemoryPgpKeys(keyId, signingKey, password)
        } else {
            useInMemoryPgpKeys(signingKey, password)
        }
        // Podepíše všechny publikace, které v projektu existují
        sign(extensions.getByType<PublishingExtension>().publications)
    }

    // Podepisování bude striktně VYŽADOVÁNO pouze na CI,
    // kde klíč existuje a zároveň se spouští úkol spojený s Maven Central.
    // Pro lokální buildy bez klíče to zůstane volitelné (isRequired = false).
    isRequired = hasSigningKey && gradle.startParameter.taskNames.any {
        it.contains("mavenCentral", ignoreCase = true)
    }
}