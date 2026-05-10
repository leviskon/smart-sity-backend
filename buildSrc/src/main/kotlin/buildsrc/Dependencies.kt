@file:Suppress("ClassName")
package buildsrc
import org.gradle.api.artifacts.Dependency
import org.gradle.api.artifacts.dsl.DependencyHandler

object Dependencies {

    object kotlin {
        const val version = "1.6.21"
        const val kotlin_stdlib_jdk17 = "org.jetbrains.kotlin:kotlin-stdlib:$version"
        const val kotlin_test_junit = "org.jetbrains.kotlin:kotlin-test-junit:$version"
        const val kotlin_reflect = "org.jetbrains.kotlin:kotlin-reflect:$version"
    }

    const val junit = "junit:junit:4.12"

    object log4j {
        const val version = "2.12.1"

        const val log4j_core = "org.apache.logging.log4j:log4j-core:$version"
        const val log4j_api = "org.apache.logging.log4j:log4j-api:$version"
        const val log4j_jul = "org.apache.logging.log4j:log4j-jul:$version"
    }

    object ffmpeg {
        const val version = "1.5.9"

        const val ffmpeg_bytedeco = "org.bytedeco:javacv:$version"
        const val ffmpeg_bytedeco_platform = "org.bytedeco:ffmpeg-platform:6.0-$version"
        const val ffmpeg_bytedeco_openblas = "org.bytedeco:javacv-platform:$version"
    }

    object springframework {
        private const val version = "5.3.23"

        object boot {
            const val version = "2.7.17"
            const val spring_boot_starter = "org.springframework.boot:spring-boot-starter:$version"
            const val spring_boot_starter_web = "org.springframework.boot:spring-boot-starter-web:$version"
            const val spring_boot_starter_security = "org.springframework.boot:spring-boot-starter-security:$version"
            const val spring_boot_starter_actuator = "org.springframework.boot:spring-boot-starter-actuator:$version"
            const val spring_boot_starter_webflux = "org.springframework.boot:spring-boot-starter-webflux:$version"
            const val spring_boot_starter_data_jpa = "org.springframework.boot:spring-boot-starter-data-jpa:$version"
            const val spring_boot_starter_test = "org.springframework.boot:spring-boot-starter-test:$version"
            const val spring_boot_mail = "org.springframework.boot:spring-boot-starter-mail:$version"
            const val spring_boot_starter_websocket = "org.springframework.boot:spring-boot-starter-websocket:$version"
            const val spring_boot_starter_validation = "org.springframework.boot:spring-boot-starter-validation:${version}"
        }

        object integration {
            const val spring_integration_core = "org.springframework.integration:spring-integration-core:$version"
            const val spring_integration_ip = "org.springframework.integration:spring-integration-ip:$version"
            const val spring_integration_websocket = "org.springframework.integration:spring-integration-websocket:$version"
        }

        object cloud {
            private const val version = "2.2.6.RELEASE"
            const val spring_cloud_starter_sleuth = "org.springframework.cloud:spring-cloud-starter-sleuth:$version"
        }

        object security {
            const val spring_security_test = "org.springframework.security:spring-security-test:$version"
            const val spring_security_core = "org.springframework.security:spring-security-core:$version"
        }

        const val spring_context = "org.springframework:spring-context:$version"
        const val spring_test = "org.springframework:spring-test:$version"
        const val spring_aop = "org.springframework:spring-aop:$version"
        const val spring_aspects = "org.springframework:spring-aspects:$version"

        const val spring_websocket = "org.springframework:spring-websocket:$version"
        const val spring_messaging = "org.springframework:spring-messaging:$version"

    }

    object grpc {
        private const val version = "1.41.0"
       // const val grpc_api = "io.grpc:grpc-api:$version"
        //const val grpc_core = "io.grpc:grpc-core:$version"
        const val grpc_netty = "io.grpc:grpc-netty:$version"
        const val grpc_netty_shaded = "io.grpc:grpc-netty-shaded:$version"
        const val grpc_protobuf = "io.grpc:grpc-protobuf:$version"
        const val grpc_stub = "io.grpc:grpc-stub:$version"
        const val grpc_testing = "io.grpc:grpc-testing:$version"
        const val grpc_context = "io.grpc:grpc-context:$version"
        const val grpc_protoc_gen = "io.grpc:protoc-gen-grpc-java:$version"
    }

    val grpcDeps = setOf(
       // grpc.grpc_api,
        //grpc.grpc_core,
        grpc.grpc_netty,
        grpc.grpc_netty_shaded,
        grpc.grpc_protobuf,
        grpc.grpc_stub
    )

    const val protobuf_java = "com.google.protobuf:protobuf-java:3.7.1"
    const val protobuf_protoc = "com.google.protobuf:protoc:3.7.1"

    object brave {
        private const val version = "5.12.7"
        const val brave = "io.zipkin.brave:brave:$version"
        const val brave_instrumentation_grpc = "io.zipkin.brave:brave-instrumentation-grpc:$version"
        const val brave_context_log4j2 = "io.zipkin.brave:brave-context-log4j2:$version"

    }

    object mockito {
        private const val version = "1.5.0"
        const val mockito_kotlin = "com.nhaarman:mockito-kotlin:$version"
        const val mockito_core = "org.mockito:mockito-core:$version"
    }

    const val grpc_spring_boot_starter = "io.github.lognet:grpc-spring-boot-starter:4.5.2"

    val trace = setOf(
        springframework.cloud.spring_cloud_starter_sleuth,
        brave.brave,
        brave.brave_instrumentation_grpc,
        grpc_spring_boot_starter
    )

    val springIntegration = setOf(
        springframework.integration.spring_integration_core,
        springframework.integration.spring_integration_ip
    )

    val springDeps = setOf(
        springframework.boot.spring_boot_starter,
        springframework.boot.spring_boot_starter_web,
        springframework.boot.spring_boot_starter_security
    )

    val log4jDeps = setOf(
        log4j.log4j_core,
        log4j.log4j_api,
        log4j.log4j_jul
    )

    val commonDeps = setOf(
        kotlin.kotlin_stdlib_jdk17,
        kotlin.kotlin_reflect
    )

    object springdoc {
        private const val version = "1.7.0"
        const val springdoc_openapi_ui = "org.springdoc:springdoc-openapi-ui:$version"
        const val springdoc_openapi_kotlin = "org.springdoc:springdoc-openapi-kotlin:$version"
        const val springdoc_openapi_data  = "org.springdoc:springdoc-openapi-data-rest:$version"
    }

    const val jjwt = "io.jsonwebtoken:jjwt:0.9.1"
    const val javax_annotation = "javax.annotation:javax.annotation-api:1.3.2"
    object jackson {
        private const val version = "2.14.1"
        const val jackson_module_kotlin = "com.fasterxml.jackson.module:jackson-module-kotlin:$version"
        const val jackson_modules_java8 = "com.fasterxml.jackson.module:jackson-modules-java8:$version"
        const val jackson_dataformat_yaml = "com.fasterxml.jackson.dataformat:jackson-dataformat-yaml:$version"
        const val jackson_dataformat_xml = "com.fasterxml.jackson.dataformat:jackson-dataformat-xml:$version"
        const val jackson_datatype_joda = "com.fasterxml.jackson.datatype:jackson-datatype-joda:$version"
    }

    object raven {
        const val version = "8.0.3"
        const val raven_log4j2 = "com.getsentry.raven:raven-log4j2:$version"
    }

    object apache {

        object commons {
            const val commons_csv = "org.apache.commons:commons-csv:1.5"
            const val commons_io = "org.apache.commons:commons-io:1.3.2"
        }
    }

    object database {
        const val liquibase_core = "org.liquibase:liquibase-core:4.2.2"
        const val postgresql = "org.postgresql:postgresql:42.2.5"
    }

    object joda {
        private const val version = "2.10.6"
        const val joda_time = "joda-time:joda-time:$version"
    }

    const val validation_api = "javax.validation:validation-api:2.0.1.Final"
    const val hibernate_validator = "org.hibernate.validator:hibernate-validator:6.1.5.Final"

    object reactor_kotlin {
        private const val version = "1.0.1.RELEASE"
        const val reactor_kotlin = "io.projectreactor.kotlin:reactor-kotlin-extensions:$version"
    }

    object firebase {
        private const val version = "9.2.0"
        const val firebase_admin = "com.google.firebase:firebase-admin:$version"
    }

    const val ok_http_mock_server = "com.squareup.okhttp3:mockwebserver:4.9.1"
    const val ok_http = "com.squareup.okhttp3:okhttp:4.9.0"
    const val json_simple = "com.googlecode.json-simple:json-simple:1.1"

    const val micrometer_prometheus = "io.micrometer:micrometer-registry-prometheus:1.11.5"
    const val prometheus_simpleclient = "io.prometheus:simpleclient:0.16.0"
    const val prometheus_simpleclient_common = "io.prometheus:simpleclient_common:0.16.0"

    const val aws_java_sdk = "com.amazonaws:aws-java-sdk-s3:1.12.506"
    const val minio_java_sdk = "io.minio:minio:8.4.5"

    const val netty_boringssl = "io.netty:netty-tcnative-boringssl-static:2.0.41.Final"

    object hibernateTypes {
        const val version = "2.21.1"
        const val hibernate_types_52 =
            "com.vladmihalcea:hibernate-types-52:$version"
    }
}

fun DependencyHandler.implementations(dependencies: Collection<String>): List<Dependency> =
    dependencies.mapNotNull { add("implementation", it) }

fun DependencyHandler.apis(dependencies: Collection<String>): List<Dependency> =
    dependencies.mapNotNull { add("api", it) }
