package ru.smart.mailer

import org.springframework.context.annotation.Lazy
import org.springframework.mail.SimpleMailMessage
import org.springframework.stereotype.Service
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.mail.javamail.JavaMailSenderImpl
import org.springframework.mail.javamail.MimeMessageHelper
import ru.smart.mailer.exceptions.MailClientException

@Lazy
@Service
class MailClient(
    private val emailSender: JavaMailSender
) {

    fun sendTextToEmail(
        mailUsername: String,
        mailPassword: String,
        userEmail: String,
        contentText: String,
        messageSubject: String
    ) {
        try {
            val message = SimpleMailMessage()
            message.setFrom(mailUsername)
            message.setTo(userEmail)
            message.setSubject(messageSubject)
            message.setText(contentText)

            if (emailSender is JavaMailSenderImpl) {
                emailSender.username = mailUsername
                emailSender.password = mailPassword
            }
            emailSender.send(message)
        } catch (ex: Exception) {
            throw MailClientException("Failed to send text email to $userEmail", ex)
        }
    }

    fun sendHtmlToEmail(
        mailUsername: String,
        mailPassword: String,
        userEmail: String,
        contentHtml: String,
        messageSubject: String
    ) {
        try {
            val mimeMessage = emailSender.createMimeMessage()
            mimeMessage.subject = messageSubject
            val message = MimeMessageHelper(mimeMessage, "utf-8")
            message.setFrom(mailUsername)
            message.setTo(userEmail)
            message.setText(contentHtml, true)

            if (emailSender is JavaMailSenderImpl) {
                emailSender.username = mailUsername
                emailSender.password = mailPassword
            }
            emailSender.send(mimeMessage)
        } catch (ex: Exception) {
            throw MailClientException("Failed to send HTML email to $userEmail", ex)
        }
    }
}

