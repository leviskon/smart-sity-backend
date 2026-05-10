
buildscript {

    repositories {
        maven("https://plugins.gradle.org/m2/")
        mavenLocal()
        mavenCentral()
    }

    dependencies {
        classpath("org.jfrog.buildinfo:build-info-extractor-gradle:5.2.3")
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:${buildsrc.Dependencies.kotlin.version}")
        classpath("org.jetbrains.kotlin:kotlin-allopen:${buildsrc.Dependencies.kotlin.version}")
        classpath("org.jetbrains.kotlin:kotlin-noarg:${buildsrc.Dependencies.kotlin.version}")
        classpath("org.springframework.boot:spring-boot-gradle-plugin:${buildsrc.Dependencies.springframework.boot.version}")
    }

}

apply(plugin = "idea")
apply(plugin = "eclipse")

tasks.withType(Wrapper::class.java) {
    distributionType = Wrapper.DistributionType.BIN
}

allprojects {
    group = "ru.smart"
    version = "v1.0.1"
}

subprojects {

    apply(plugin = "kotlin")
    apply(plugin = "kotlin-jpa")
    apply(plugin = "java")
    apply(plugin = "com.jfrog.artifactory")
    apply(plugin = "kotlin-noarg")
    apply(plugin = "kotlin-spring")

    parent!!.path.takeIf { it != rootProject.path }?.let { evaluationDependsOn(it)  }

    configurations {
        all {
            exclude(group = "org.springframework.boot", module = "spring-boot-starter-logging")
            exclude(group = "com.jetbrains", module = "intellij-core")
            //exclude(group = "org.jetbrains.intellij.deps", module = "trove4j")
        }
    }

    tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
        println("Configuring $name in project ${project.name}...")
        kotlinOptions {
            suppressWarnings = true
            jvmTarget = "11"
            apiVersion = "1.5"
            languageVersion = "1.5"
        }
    }

    repositories {
        mavenCentral()
        mavenLocal()
    }

    val implementation by configurations

    dependencies {
        implementation(kotlin("stdlib-jdk8"))
    }

}


