plugins {
    id("java")
    id("maven-publish")
}

group = "io.github.areebgillani"
version = "2.0.0"
val vertxVersion = "5.1.10"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

publishing {
    publications {
        create<MavenPublication>("maven") {
            groupId = project.group.toString()
            artifactId = rootProject.name
            version = project.version.toString()
            from(components["java"])
        }
    }
}
tasks.publishToMavenLocal {
    dependsOn(tasks.build)
    onlyIf {
        true
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.reflections:reflections:0.10.2")
    compileOnly("io.vertx:vertx-web:$vertxVersion")
    implementation("io.vertx:vertx-config:$vertxVersion")
    implementation("io.vertx:vertx-hazelcast:$vertxVersion")
    implementation("io.vertx:vertx-micrometer-metrics:$vertxVersion")
    implementation("io.vertx:vertx-core-logging:$vertxVersion")
    implementation("io.vertx:vertx-launcher-legacy-cli:$vertxVersion")
    implementation("io.micrometer:micrometer-registry-prometheus:1.11.5")
}
