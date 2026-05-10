package ru.smart.mailer.exceptions

class MailClientException(message: String, cause: Throwable? = null) : RuntimeException(message, cause)