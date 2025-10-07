package com.example.securenotes.data.remote

import com.example.securenotes.BuildConfig
import io.ktor.client.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import timber.log.Timber
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

object ApiClient {
    
    // Use 10.0.2.2 for Android emulator to access host machine's localhost
    private const val BASE_URL = "https://10.0.2.2:4000"
    
    /**
     * Creates an OkHttpClient that trusts all certificates for development.
     * WARNING: This is ONLY used in debug builds and should NEVER be used in production!
     */
    private fun createUnsafeOkHttpClient(): OkHttpClient {
        return try {
            // Create a trust manager that accepts all certificates
            val trustAllCerts = arrayOf<TrustManager>(
                object : X509TrustManager {
                    override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}
                    override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {}
                    override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
                }
            )

            // Install the all-trusting trust manager
            val sslContext = SSLContext.getInstance("TLS")
            sslContext.init(null, trustAllCerts, SecureRandom())

            // Create an ssl socket factory with our all-trusting manager
            val sslSocketFactory = sslContext.socketFactory

            OkHttpClient.Builder()
                .sslSocketFactory(sslSocketFactory, trustAllCerts[0] as X509TrustManager)
                .hostnameVerifier { _, _ -> true } // Trust all hostnames
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build()
        } catch (e: Exception) {
            Timber.e(e, "Error creating unsafe OkHttpClient")
            throw RuntimeException("Failed to create OkHttpClient", e)
        }
    }

    /**
     * Creates a secure OkHttpClient for production use with standard certificate validation.
     */
    private fun createSecureOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }
    
    val client: HttpClient = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                isLenient = true
                ignoreUnknownKeys = true
            })
        }
        
        install(Logging) {
            logger = object : Logger {
                override fun log(message: String) {
                    Timber.d("Ktor: $message")
                }
            }
            level = if (BuildConfig.DEBUG) LogLevel.ALL else LogLevel.INFO
        }
        
        install(DefaultRequest) {
            url(BASE_URL)
            contentType(ContentType.Application.Json)
            
            // Add security headers
            headers {
                append("User-Agent", "SecureNotes-Android/1.0")
                append("Accept", "application/json")
            }
        }
        
        install(HttpTimeout) {
            requestTimeoutMillis = 30000
            connectTimeoutMillis = 15000
            socketTimeoutMillis = 30000
        }
        
        // Configure OkHttp engine
        engine {
            // Use unsafe client for debug builds to support self-signed certificates
            // Use secure client for release builds with proper certificate validation
            preconfigured = if (BuildConfig.DEBUG) {
                Timber.w("⚠️ Using UNSAFE SSL configuration for DEBUG build - self-signed certificates will be trusted!")
                createUnsafeOkHttpClient()
            } else {
                Timber.i("✓ Using secure SSL configuration for RELEASE build")
                createSecureOkHttpClient()
            }
        }
    }
}
