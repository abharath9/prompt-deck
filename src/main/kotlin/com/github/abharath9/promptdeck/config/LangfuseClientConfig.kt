package com.github.abharath9.promptdeck.config

import com.github.abharath9.promptdeck.settings.LangfuseSettings
import com.intellij.openapi.components.Service
import com.langfuse.client.LangfuseClient
import okhttp3.OkHttpClient
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.time.Duration
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

@Service
class LangfuseClientConfig {

    /**
     * Create a configured LangfuseClient using user-provided settings
     */
    fun createLangfuseClient(): LangfuseClient? {
        val settings = LangfuseSettings.getInstance()

        if (!settings.isValidConfiguration()) {
            return null
        }

        return createLangfuseClientWithCredentials(
            settings.langfuseUrl,
            settings.publicKey,
            settings.secretKey
        )
    }

    /**
     * Create a LangfuseClient with specific credentials (used for testing connections)
     */
    fun createLangfuseClientWithCredentials(url: String, publicKey: String, secretKey: String): LangfuseClient {
        val httpClient = createHttpClientWithSslHandling()

        return LangfuseClient.builder()
            .url(url)
            .credentials(publicKey, secretKey)
            .httpClient(httpClient)
            .build()
    }

    /**
     * Create OkHttpClient with SSL configuration for enterprise environments
     */
    private fun createHttpClientWithSslHandling(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(Duration.ofSeconds(30))
            .sslSocketFactory(createLenientSslContext().socketFactory, createTrustAllManager())
            .hostnameVerifier { _, _ -> true } // Accept all hostnames
            .build()
    }

    /**
     * Create SSL context that trusts all certificates (for development with enterprise services)
     */
    private fun createLenientSslContext(): SSLContext {
        val trustAllCerts = arrayOf<TrustManager>(createTrustAllManager())

        return SSLContext.getInstance("TLS").apply {
            init(null, trustAllCerts, SecureRandom())
        }
    }

    /**
     * Create trust manager that accepts all certificates
     */
    private fun createTrustAllManager(): X509TrustManager {
        return object : X509TrustManager {
            override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
            override fun checkClientTrusted(certs: Array<X509Certificate>, authType: String) {}
            override fun checkServerTrusted(certs: Array<X509Certificate>, authType: String) {}
        }
    }
}
