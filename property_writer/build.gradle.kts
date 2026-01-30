plugins {
    java
    id("org.springframework.boot") version "4.0.2"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "es.jhfn.escqrs"
version = "0.0.1-SNAPSHOT"
description = "property_writer"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

dependencies {

    implementation("org.springframework.boot:spring-boot-starter-web:4.0.2")
    implementation("org.springframework.boot:spring-boot-starter-actuator:4.0.2")
    implementation("org.springframework.boot:spring-boot-starter-jooq:4.0.2")
    implementation("org.postgresql:postgresql:42.7.9")
    implementation("org.springframework.amqp:spring-rabbitmq-client:4.0.2")

    testImplementation("org.springframework.boot:spring-boot-starter-test:4.0.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:6.0.2")
}

tasks.withType<Test> {
    useJUnitPlatform()
}
