import buildsrc.Dependencies
import buildsrc.MobileDependencies
import buildsrc.implementations

plugins {
    id("java")
    id("com.google.protobuf") version "0.8.18"
    id("application")
    id("org.springframework.boot")
}

application.mainClassName = "ru.smart.filestorage.FileStorageMainKt"
val jarBaseName = "filestorage"
version = "1.0.1"

sourceSets["main"].java.srcDirs("src/main/java", "gen/main/java")

dependencies {

    implementation(Dependencies.springframework.boot.spring_boot_starter)
    implementation(Dependencies.springframework.boot.spring_boot_starter_web)
    implementation(Dependencies.springframework.boot.spring_boot_starter_webflux)
    implementation(Dependencies.springframework.boot.spring_boot_starter_security)
    implementation(Dependencies.springframework.boot.spring_boot_starter_actuator)
    implementation(Dependencies.springframework.boot.spring_boot_starter_websocket)

    implementation(Dependencies.micrometer_prometheus)
    implementation(Dependencies.prometheus_simpleclient)
    implementation(Dependencies.prometheus_simpleclient_common)

    implementation(Dependencies.jjwt)
    implementation(Dependencies.joda.joda_time)
    implementation(Dependencies.validation_api)
    implementation(Dependencies.minio_java_sdk)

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
    implementation(project(MobileDependencies.common_proto))
    implementation(project(MobileDependencies.executor_proto))
    implementation(project(MobileDependencies.file_storage_proto))

    implementation(Dependencies.database.postgresql)
    implementation(Dependencies.database.liquibase_core)

    implementation(Dependencies.grpc_spring_boot_starter)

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