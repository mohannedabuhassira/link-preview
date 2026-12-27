plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.maven.publish)
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

kotlin {
    explicitApi()
    coreLibrariesVersion = "2.2.21"
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
        apiVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_2)
        languageVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_2)
    }
}

dependencies {
    api(libs.okhttp)
    implementation(libs.jsoup)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.kotlin.test.junit5)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.test {
    useJUnitPlatform()
    // MockK attaches its agent at runtime, which the JDK otherwise warns about.
    jvmArgs("-XX:+EnableDynamicAgentLoading")
}

// Group and version come from GROUP and VERSION_NAME in gradle.properties.
mavenPublishing {
    publishToMavenCentral()
    signAllPublications()
    coordinates(artifactId = "link-preview")
    pom {
        name.set("link-preview")
        description.set("Reads a link's metadata from the page's <head> alone.")
        inceptionYear.set("2026")
        url.set("https://github.com/mohannedabuhassira/link-preview")
        licenses {
            license {
                name.set("The Apache License, Version 2.0")
                url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("mohannedabuhassira")
                name.set("mohannedabuhassira")
                url.set("https://github.com/mohannedabuhassira")
            }
        }
        scm {
            url.set("https://github.com/mohannedabuhassira/link-preview")
            connection.set("scm:git:git://github.com/mohannedabuhassira/link-preview.git")
            developerConnection.set("scm:git:ssh://git@github.com/mohannedabuhassira/link-preview.git")
        }
    }
}
