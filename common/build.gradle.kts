import buildsrc.Dependencies
import buildsrc.MobileDependencies
import buildsrc.implementations

plugins {
    id("java")
}

sourceSets["main"].java.srcDirs("src/main/java", "gen/main/java")

dependencies {
    implementation(Dependencies.kotlin.kotlin_stdlib_jdk17)
    implementation(Dependencies.kotlin.kotlin_reflect)
    implementation(Dependencies.jackson.jackson_module_kotlin)
    implementation(Dependencies.jackson.jackson_datatype_joda)
    implementation(Dependencies.reactor_kotlin.reactor_kotlin)
    implementation(Dependencies.springframework.boot.spring_boot_starter)
    implementations(Dependencies.grpcDeps)
    implementations(Dependencies.log4jDeps)
    implementation(project(MobileDependencies.permissions.permissions))
    implementation(project(MobileDependencies.common_proto))
    implementation(Dependencies.ok_http)
}

configure<JavaPluginConvention> {
    sourceCompatibility = JavaVersion.VERSION_11
}
