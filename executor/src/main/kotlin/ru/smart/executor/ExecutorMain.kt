package ru.smart.executor

import org.springframework.boot.SpringApplication
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
class ExecutorMain

fun main(args: Array<String>) {
    SpringApplication.run(ExecutorMain::class.java, *args)
}
