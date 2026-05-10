plugins {
    `java-gradle-plugin`
    `kotlin-dsl`
    `kotlin-dsl-precompiled-script-plugins`
}
repositories {
    maven("https://plugins.gradle.org/m2/")
    mavenLocal()
    mavenCentral()
}