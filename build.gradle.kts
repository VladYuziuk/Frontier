plugins {
    id("java-library")
    id("org.allaymc.gradle.plugin") version "0.1.2"
    id("com.gradleup.shadow") version "9.2.2"
}

group = "codes.vyuziuk.frontier"
description = "Frontier Core plugin"
version = "0.1.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

allay {
    api = "0.16.0"

    plugin {
        entrance = ".FrontierCore"
        authors += "Vlad Yuziuk"
    }
}

dependencies {
    compileOnly(group = "org.projectlombok", name = "lombok", version = "1.18.34")
    annotationProcessor(group = "org.projectlombok", name = "lombok", version = "1.18.34")

    implementation(group = "com.zaxxer", name = "HikariCP", version = "7.0.2")
    implementation(group = "com.mysql", name = "mysql-connector-j", version = "9.5.0")
}

tasks.shadowJar {
    archiveFileName = "${project.name}-${version}-shaded.jar"
}