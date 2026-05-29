plugins {
    java
    id("org.springframework.boot") version "4.0.6"
}

apply(plugin = "io.spring.dependency-management")

group = "com.apipera"
version = "0.0.1-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.wiremock:wiremock-standalone:3.13.2")
}

tasks.withType<Test> {
    useJUnitPlatform()
}
