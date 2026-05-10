package ru.smart.identifier.entities.response.auth

data class AuthDashboardApiResponse (
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val expiresSeconds : Int,
    val userUUID: String,
    val dashboardUUID: String
)
