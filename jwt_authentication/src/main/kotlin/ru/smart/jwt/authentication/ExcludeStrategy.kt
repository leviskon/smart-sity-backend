package ru.smart.jwt.authentication

data class ExcludeStrategy(
    val urlPatterns: Set<String>,
    val specialAuthUrl: String?
) {
    companion object {
        val Default = ExcludeStrategy(urlPatterns = setOf(UrlPatterns.SWAGGER), specialAuthUrl = null)
    }

    object UrlPatterns {
        const val SWAGGER = "/swagger**"
    }
}
