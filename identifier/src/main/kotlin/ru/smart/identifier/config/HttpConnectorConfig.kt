package ru.smart.identifier.config

import org.apache.catalina.connector.Connector
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory
import org.springframework.boot.web.server.WebServerFactoryCustomizer
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class HttpConnectorConfig(
    @Value("\${server.port}") private val httpsPort: Int,
    @Value("\${appsettings.server.additional-https-port}") private val additionalHttpsPort: Int,
    @Value("\${appsettings.ssl.key-store}") private val keyStore: String,
    @Value("\${appsettings.ssl.key-store-password}") private val keyStorePassword: String,
    @Value("\${appsettings.ssl.key-alias}") private val keyAlias: String,
    @Value("\${appsettings.ssl.key-store-type}") private val keyStoreType: String,
) {
    @Bean
    fun configureTomcat(): WebServerFactoryCustomizer<TomcatServletWebServerFactory> {
        return WebServerFactoryCustomizer { factory ->


            //val additionalHttpConnector = Connector(TomcatServletWebServerFactory.DEFAULT_PROTOCOL).apply {
            //    scheme = "http"
            //    port = additionalHttpPort
            //    secure = false
            //}

            val additionalHttpsConnector = Connector(TomcatServletWebServerFactory.DEFAULT_PROTOCOL).apply {
                scheme = "https"
                port = additionalHttpsPort
                secure = true
                setAttribute("SSLEnabled", true)
                setAttribute("sslProtocol", "TLS")
                setAttribute("keystoreFile", resolveKeyStorePath(keyStore))
                setAttribute("keystorePass", keyStorePassword)
                setAttribute("keystoreType", keyStoreType)
                setAttribute("keyAlias", keyAlias)
            }
//            val sslHostConfig = SSLHostConfig().apply {
//                certificateKeystoreFile = resolveKeyStorePath(keyStore)
//                certificateKeystorePassword = keyStorePassword
//                certificateKeystoreType = keyStoreType
//                certificateKeyAlias = keyAlias
//            }
//
//            additionalHttpsConnector.addSslHostConfig(sslHostConfig)
            factory.addAdditionalTomcatConnectors(additionalHttpsConnector)
        }
    }

    private fun resolveKeyStorePath(path: String): String {
        return if (path.startsWith("classpath:")) {
            val resource = javaClass.classLoader.getResource(path.removePrefix("classpath:"))
            requireNotNull(resource) { "Keystore not found in classpath: $path" }
            resource.path
        } else path
    }
}
