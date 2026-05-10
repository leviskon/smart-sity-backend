import buildsrc.Dependencies
import buildsrc.MobileDependencies
import buildsrc.implementations

dependencies {

    implementation(Dependencies.kotlin.kotlin_stdlib_jdk17)
    implementation(Dependencies.kotlin.kotlin_reflect)
    implementation(Dependencies.brave.brave_context_log4j2)
    implementation(Dependencies.brave.brave_instrumentation_grpc)
    implementation(Dependencies.springframework.spring_context)
    implementation(Dependencies.springframework.boot.spring_boot_starter)
    implementation(Dependencies.springframework.boot.spring_boot_starter_web)
    implementation(Dependencies.springframework.boot.spring_boot_starter_security)
    implementations(Dependencies.grpcDeps)
    implementation(Dependencies.joda.joda_time)
    implementation(Dependencies.validation_api)
    implementations(Dependencies.log4jDeps)
    api(Dependencies.springdoc.springdoc_openapi_ui)
    api(Dependencies.springdoc.springdoc_openapi_kotlin)
    api(Dependencies.springdoc.springdoc_openapi_data)
    //api(Dependencies.jjwt)
    implementation(project(MobileDependencies.common))
    implementation(project(MobileDependencies.jwt_authentication))
    implementation(project(MobileDependencies.common_proto))

}
