import buildsrc.Dependencies
import buildsrc.MobileDependencies
import buildsrc.implementations

plugins {
    id("java")
    id("com.google.protobuf") version "0.8.18"
    id("application")
    id("org.springframework.boot")
}

application.mainClassName = "ru.smart.executor.ExecutorMainKt"
val jarBaseName = "executor"
version = "1.0.1"

sourceSets["main"].java.srcDirs("src/main/java", "gen/main/java")

dependencies {

    implementation(Dependencies.springframework.boot.spring_boot_starter)
    implementation(Dependencies.springframework.boot.spring_boot_starter_web)
    implementation(Dependencies.springframework.boot.spring_boot_starter_webflux)
    implementation(Dependencies.springframework.boot.spring_boot_starter_security)
    implementation(Dependencies.springframework.boot.spring_boot_starter_actuator)
    implementation(Dependencies.springframework.boot.spring_boot_starter_websocket)
    implementation(Dependencies.springframework.boot.spring_boot_starter_validation)
    implementation(Dependencies.micrometer_prometheus)
    implementation(Dependencies.prometheus_simpleclient)
    implementation(Dependencies.prometheus_simpleclient_common)

    implementation(Dependencies.jjwt)
    implementation(Dependencies.joda.joda_time)
//    implementation(Dependencies.validation_api)
//    implementation(Dependencies.hibernate_validator)

    implementations(Dependencies.log4jDeps)

    implementation(Dependencies.jackson.jackson_module_kotlin)
    implementation(Dependencies.jackson.jackson_modules_java8)
    implementation(Dependencies.jackson.jackson_dataformat_yaml)

    implementation(Dependencies.raven.raven_log4j2)
    implementation(Dependencies.apache.commons.commons_io)

    implementations(Dependencies.grpcDeps)
    api(Dependencies.springframework.boot.spring_boot_starter_data_jpa)

    implementation(project(MobileDependencies.common))
    implementation(project(MobileDependencies.common_api))
    implementation(project(MobileDependencies.common_domain))
    implementation(project(MobileDependencies.jwt_authentication))
    implementation(project(MobileDependencies.permissions.permissions))
    implementation(project(MobileDependencies.permissions.permissions_api))
    implementation(project(MobileDependencies.mailer))
    implementation(project(MobileDependencies.common_proto))
    implementation(project(MobileDependencies.executor_proto))
    implementation(project(MobileDependencies.file_storage_proto))
    implementation(project(MobileDependencies.identifier))

    implementation(Dependencies.database.postgresql)
    implementation(Dependencies.database.liquibase_core)

    implementation(Dependencies.grpc_spring_boot_starter)

    implementation(Dependencies.netty_boringssl)

    implementation(Dependencies.hibernateTypes.hibernate_types_52)

    implementation(Dependencies.ffmpeg.ffmpeg_bytedeco)
    implementation(Dependencies.ffmpeg.ffmpeg_bytedeco_platform)
    implementation(Dependencies.ffmpeg.ffmpeg_bytedeco_openblas)

    testImplementation(Dependencies.junit)
    testImplementation(Dependencies.mockito.mockito_core)
    testImplementation(Dependencies.mockito.mockito_kotlin)
    testImplementation(Dependencies.kotlin.kotlin_test_junit)
    testImplementation(Dependencies.springframework.spring_test)
    testImplementation(Dependencies.springframework.boot.spring_boot_starter_test)
    testImplementation(Dependencies.ok_http_mock_server)

}
tasks.withType<Jar> {
    archiveBaseName.set(jarBaseName)
}
tasks.bootDistZip {
    isEnabled = false
}
tasks.bootDistTar {
    isEnabled = false
}
tasks.distZip {
    isEnabled = false
}
tasks.distZip {
    isEnabled = false
}
task("fatJar", type = Jar::class) {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    manifest {
        attributes["Implementation-Title"] = "Gradle Jar File"
        attributes["Main-Class"] = application.mainClassName
    }
    from(configurations.runtimeClasspath.get().map { if (it.isDirectory) it else zipTree(it) })
    with(tasks.jar.get() as CopySpec)
}

tasks.withType<Test> {
    useJUnitPlatform()
}
