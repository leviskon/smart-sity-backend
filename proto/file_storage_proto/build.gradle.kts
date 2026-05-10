import com.google.protobuf.gradle.*
import buildsrc.Dependencies
import buildsrc.MobileDependencies
import buildsrc.implementations

plugins {
    id("com.google.protobuf") version "0.8.18"
}

sourceSets["main"].java.srcDirs("src/main/java", "gen/main/java")

dependencies {
    implementations(Dependencies.grpcDeps)
    implementation(Dependencies.javax_annotation)
    implementation(project(MobileDependencies.common_proto))
}

protobuf {

    generatedFilesBaseDir = "$projectDir/gen"

    protoc {
        artifact = "com.google.protobuf:protoc:3.7.1"
    }

    plugins {
        id("grpc") {
            artifact = "io.grpc:protoc-gen-grpc-java:1.41.0"
        }
    }

    generateProtoTasks {
        ofSourceSet("main").forEach { task ->
            task.plugins {
                // Apply the "grpc" plugin whose spec is defined above, without options.
                id("grpc") {
                    outputSubDir = "java"
                }
            }
        }
    }
}
