plugins {
//    id("java")
    kotlin("jvm") version "2.1.10"
    id("org.jetbrains.intellij.platform") version "2.3.0"
}

kotlin {
    jvmToolchain(17)
}

group = "edu.sharif.sqrlab"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

intellijPlatform {
    // Disable Java bytecode instrumentation (Javac2), which expects a JDK layout
    // with a 'Packages' directory that Microsoft OpenJDK does not provide.
    instrumentCode.set(false)
    // Disable buildSearchableOptions - runs PyCharm's JBR and can fail with
    // ClassNotFoundException (MultiRoutingFileSystemProvider) during VM init.
    buildSearchableOptions.set(false)
}

dependencies {
    intellijPlatform {
        local("C:/Program Files/JetBrains/PyCharm Community Edition 2024.3.4")
        bundledPlugin("PythonCore")
    }
}