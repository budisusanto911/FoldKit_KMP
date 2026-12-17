package dev.foldkit.buildlogic

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.jvm.tasks.Jar
import org.gradle.plugins.signing.SigningExtension

class FoldKitPublishingPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("maven-publish")
            pluginManager.apply("signing")

            group = (findProperty("GROUP") as String?) ?: "dev.foldkit"
            version = (findProperty("VERSION_NAME") as String?) ?: "0.1.0-alpha01"

            extensions.configure(PublishingExtension::class.java) { publishing ->
                publishing.publications.withType(MavenPublication::class.java).configureEach { publication ->
                    val pubName = publication.name
                    val javadocJarTask = tasks.register("${pubName}JavadocJar", Jar::class.java) { jar ->
                        jar.archiveClassifier.set("javadoc")
                        jar.archiveAppendix.set(pubName)
                    }
                    publication.artifact(javadocJarTask)

                    publication.pom { pom ->
                        pom.name.set("FoldKit (${project.name})")
                        pom.description.set(
                            "Headless Kotlin Multiplatform adaptive window, responsive layout, and foldable device capability library."
                        )
                        pom.url.set("https://github.com/budisusanto911/FoldKit_KMP")
                        pom.inceptionYear.set("2026")

                        pom.licenses { licenses ->
                            licenses.license { license ->
                                license.name.set("The Apache License, Version 2.0")
                                license.url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                                license.distribution.set("repo")
                            }
                        }

                        pom.developers { developers ->
                            developers.developer { dev ->
                                dev.id.set("budisusanto911")
                                dev.name.set("FoldKit Contributors")
                                dev.url.set("https://github.com/budisusanto911/FoldKit_KMP")
                            }
                        }

                        pom.scm { scm ->
                            scm.url.set("https://github.com/budisusanto911/FoldKit_KMP")
                            scm.connection.set("scm:git:git://github.com/budisusanto911/FoldKit_KMP.git")
                            scm.developerConnection.set("scm:git:ssh://git@github.com/budisusanto911/FoldKit_KMP.git")
                        }
                    }
                }
            }

            val signingKeyId = (findProperty("signing.keyId") as String?) ?: System.getenv("SIGNING_KEY_ID")
            val signingKey = (findProperty("signing.key") as String?) ?: System.getenv("SIGNING_KEY")
            val signingPassword = (findProperty("signing.password") as String?) ?: System.getenv("SIGNING_PASSWORD")

            if (!signingKey.isNullOrBlank() && !signingPassword.isNullOrBlank()) {
                extensions.configure(SigningExtension::class.java) { signing ->
                    if (!signingKeyId.isNullOrBlank()) {
                        signing.useInMemoryPgpKeys(signingKeyId, signingKey, signingPassword)
                    } else {
                        signing.useInMemoryPgpKeys(signingKey, signingPassword)
                    }
                    signing.sign(extensions.getByType(PublishingExtension::class.java).publications)
                }
            }
        }
    }
}
