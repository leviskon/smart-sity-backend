package ru.smart.identifier

import org.springframework.boot.SpringApplication
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class IdentifierMain

fun main(args: Array<String>) {
    SpringApplication.run(IdentifierMain::class.java, *args)
}
