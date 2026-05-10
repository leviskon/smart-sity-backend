import buildsrc.MobileDependencies
import buildsrc.Dependencies

dependencies {
    implementation(Dependencies.kotlin.kotlin_stdlib_jdk17)

    implementation(project(MobileDependencies.permissions.permissions))

    implementation(Dependencies.springframework.boot.spring_boot_starter_web)
    implementation(Dependencies.springframework.boot.spring_boot_starter_security)
}
