import org.jetbrains.intellij.platform.gradle.TestFrameworkType

plugins {
    kotlin("jvm") version "2.0.20"
    id("org.jetbrains.intellij.platform") version "2.1.0"
}

group = "com.github.abharath9.promptdeck"
version = "1.0.0"

// Use Java 17 for better IntelliJ Platform compatibility
java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    implementation("com.fasterxml.jackson.core:jackson-core:2.15.2")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.15.2")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.15.2")
    implementation("com.langfuse:langfuse-java:0.0.6")
    implementation("org.apache.commons:commons-text:1.13.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // Test dependencies
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.mockito:mockito-core:5.5.0")
    testImplementation("org.mockito.kotlin:mockito-kotlin:5.1.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")

    intellijPlatform {
        intellijIdeaCommunity("2024.2")
        bundledPlugins("com.intellij.java")
        instrumentationTools()
        pluginVerifier()
        testFramework(TestFrameworkType.Platform)
    }
}

intellijPlatform {
    buildSearchableOptions = false
    instrumentCode = true

    pluginVerification {
        ides {
            recommended()
        }
    }
}

tasks {
    compileKotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    compileTestKotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    withType<JavaCompile> {
        sourceCompatibility = "17"
        targetCompatibility = "17"
    }

    patchPluginXml {
        sinceBuild.set("242")  // Fix: Match IntelliJ 2024.2 version
        untilBuild.set("253.*") // Support through 2025.3
    }

    // Configure runIde to avoid IndexOutOfBoundsException and Java version parsing issues
    runIde {
        maxHeapSize = "2g"

        // Force Java 17 to avoid Gradle plugin Java 25 parsing issues
        jvmArgs = listOf(
            "-Xmx2g",
            "-XX:ReservedCodeCacheSize=512m",
            "-Djava.version=17",
            "-Djava.specification.version=17",
            "-Djava.vm.version=17",
            "-Djava.runtime.version=17.0.0",
            "-Djava.class.version=61.0",
            // Disable the problematic Gradle plugin components
            "-Didea.gradle.jvm.support.matrix.disabled=true",
            "-Didea.gradle.compatibility.updater.disabled=true"
        )

        // Set comprehensive system properties to prevent Java version detection issues
        systemProperties = mapOf(
            "java.version" to "17",
            "java.specification.version" to "17",
            "java.vm.version" to "17",
            "java.runtime.version" to "17.0.0",
            "java.class.version" to "61.0",
            "idea.gradle.jvm.detection.enabled" to "false",
            "gradle.version.update.check.enabled" to "false",
            "idea.gradle.version.update.disabled" to "true",
            "idea.plugins.gradle.version.check.disabled" to "true",
            // Additional Gradle plugin component disabling
            "idea.gradle.jvm.support.matrix.disabled" to "true",
            "idea.gradle.compatibility.updater.disabled" to "true",
            "idea.gradle.startup.activity.disabled" to "true"
        )
    }

    // Custom task to copy distribution to releases directory
    register<Copy>("copyToReleases") {
        dependsOn("buildPlugin")
        from(layout.buildDirectory.dir("distributions"))
        into(layout.projectDirectory.dir("releases"))
        include("*.zip")

        doLast {
            println("Distribution file copied to releases/ directory")
        }
    }

    // Make buildPlugin automatically copy to releases
    named("buildPlugin") {
        finalizedBy("copyToReleases")
    }

    // Ensure build completes successfully
    buildPlugin {
        dependsOn(jar)
    }
}
