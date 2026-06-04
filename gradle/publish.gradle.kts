import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.plugins.signing.SigningExtension
import java.net.URI

apply(plugin = "maven-publish")
apply(plugin = "signing")

val projectName = project.name

configure<PublishingExtension> {
    publications.withType<MavenPublication> {
        // Automatically prefix artifact IDs for submodules inside :time
        if (project.path.startsWith(":time:")) {
            artifactId = artifactId.replace(projectName, "time-$projectName")
        }
        
        pom {
            name.set(project.name)
            description.set("KMPTime library module - ${project.name}")
            url.set("https://github.com/VladimirTintera/time")
            licenses {
                license {
                    name.set("The Apache License, Version 2.0")
                    url.set("http://www.apache.org/licenses/LICENSE-2.0.txt")
                }
            }
            developers {
                developer {
                    id.set("vtintera")
                    name.set("Vladimír Tintera")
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
            name = "mavenCentral"
            val isRelease = !project.version.toString().endsWith("SNAPSHOT")
            val repoUrl = if (isRelease) {
                "https://s01.oss.sonatype.org/service/local/staging/deploy/maven2/"
            } else {
                "https://s01.oss.sonatype.org/content/repositories/snapshots/"
            }
            url = URI(repoUrl)
            credentials {
                username = project.findProperty("mavenCentralUsername") as? String ?: System.getenv("MAVEN_CENTRAL_USERNAME")
                password = project.findProperty("mavenCentralPassword") as? String ?: System.getenv("MAVEN_CENTRAL_PASSWORD")
            }
        }
    }
}

configure<SigningExtension> {
    val signingKey = project.findProperty("signing.key") as? String ?: System.getenv("SIGNING_KEY")
    val hasSigningKey = !signingKey.isNullOrEmpty()
    if (hasSigningKey) {
        useInMemoryPgpKeys(
            project.findProperty("signing.keyId") as? String ?: System.getenv("SIGNING_KEY_ID"),
            signingKey,
            project.findProperty("signing.password") as? String ?: System.getenv("SIGNING_PASSWORD")
        )
        sign(extensions.getByType<PublishingExtension>().publications)
    }
}
