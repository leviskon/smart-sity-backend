package ru.smart.filestorage

import org.springframework.boot.SpringApplication
import org.springframework.boot.autoconfigure.SpringBootApplication

@SpringBootApplication
class FileStorageMain

fun main(args: Array<String>) {
    SpringApplication.run(FileStorageMain::class.java, *args)
}
