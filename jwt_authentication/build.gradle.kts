import buildsrc.Dependencies
import buildsrc.MobileDependencies
import buildsrc.implementations

dependencies {
    implementation(Dependencies.kotlin.kotlin_stdlib_jdk17)

    implementation(Dependencies.springframework.boot.spring_boot_starter)
    implementation(Dependencies.springframework.boot.spring_boot_starter_web)
    implementation(Dependencies.springframework.boot.spring_boot_starter_security)

    implementation(Dependencies.jjwt)
    implementation(project(MobileDependencies.permissions.permissions))
    implementation(project(MobileDependencies.common))
    implementations(Dependencies.grpcDeps)
    implementations(Dependencies.log4jDeps)
}

