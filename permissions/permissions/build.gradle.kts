import buildsrc.Dependencies

apply(plugin = "kotlin-allopen")

dependencies {
    implementation(Dependencies.kotlin.kotlin_stdlib_jdk17)

    implementation(Dependencies.springframework.boot.spring_boot_starter)

    testImplementation(Dependencies.junit)
    testImplementation(Dependencies.mockito.mockito_kotlin)
}
