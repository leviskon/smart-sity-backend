import buildsrc.Dependencies
import buildsrc.MobileDependencies
import buildsrc.implementations

plugins {
    id("java")
}

dependencies {
    implementation(Dependencies.kotlin.kotlin_stdlib_jdk17)
    implementation(Dependencies.kotlin.kotlin_reflect)
    implementation(Dependencies.jackson.jackson_module_kotlin)
    implementation(Dependencies.jackson.jackson_datatype_joda)
    implementation(Dependencies.jackson.jackson_dataformat_xml)
    implementation(Dependencies.springframework.boot.spring_boot_starter)
    implementations(Dependencies.log4jDeps)
    implementation(project(MobileDependencies.common))
    implementation(Dependencies.springframework.spring_context)
    implementation(Dependencies.springframework.boot.spring_boot_mail)
    implementation(Dependencies.springframework.boot.spring_boot_starter_web)
    implementation(Dependencies.springframework.boot.spring_boot_starter_webflux)
}

configure<JavaPluginConvention> {
    sourceCompatibility = JavaVersion.VERSION_1_8
}
