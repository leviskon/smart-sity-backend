package ru.smart.common

import java.util.regex.Pattern
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

class SmartUtil {

    companion object {

        val UNKNOWN = "Unknown"

        /**
         *
         * @param enteredEmail
         * @return
         */
        fun isValidEmail(enteredEmail: String?): Boolean {
            var enteredEmail = enteredEmail ?: return false
            enteredEmail = enteredEmail.replace(" ".toRegex(), "")
            val pattern = Pattern.compile("^(.+)@([^@]+[^.])$")
            val matcher = pattern.matcher(enteredEmail)
            return !enteredEmail.isEmpty() && matcher.matches()
        }

        fun encodeKeyToHEX(key: String, keyData: String): String {
            val sha256_HMAC = Mac.getInstance("HmacSHA256")
            val secretKey = SecretKeySpec(key.toByteArray(charset("UTF-8")), "HmacSHA256")
            sha256_HMAC.init(secretKey)
            val keyByte = sha256_HMAC.doFinal(keyData.toByteArray(charset("UTF-8")))
            return keyByte.map { String.format("%02X", (it.toInt() and 0xFF)) }.joinToString(separator = "").toLowerCase()
        }

    }
}