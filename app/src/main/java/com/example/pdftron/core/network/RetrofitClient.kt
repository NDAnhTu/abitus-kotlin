package com.example.pdftron.core.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Singleton Retrofit Client providing configured Retrofit instances and API service generators.
 */
object RetrofitClient {

    private const val TIMEOUT_SECONDS = 30L

    private var customBaseUrl: String? = null

    val currentBaseUrl: String
        get() = customBaseUrl ?: "${ApiConfig.BASE_HOST}${ApiConfig.API_VERSION}"

    private val headerInterceptor = okhttp3.Interceptor { chain ->
        val originalRequest = chain.request()
        val requestWithHeaders = originalRequest.newBuilder()
            .header("X-Wisebook-Authorization", "")
            .header("User-Agent", "flutter")
            .header("Referer", "https://ebook-beta2.abitus.co.jp/html/")
            .build()
        chain.proceed(requestWithHeaders)
    }

    private val loggingInterceptor: HttpLoggingInterceptor by lazy {
        HttpLoggingInterceptor { message ->
            // Print network log directly to Terminal & Logcat
            println("[Retrofit/HTTP] $message")
        }.apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(headerInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(currentBaseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * Set a custom Base URL if needed at runtime
     */
    fun setBaseUrl(url: String) {
        customBaseUrl = if (url.endsWith("/")) url else "$url/"
    }

    /**
     * Create an API Service interface instance
     */
    fun <T> create(serviceClass: Class<T>): T {
        return retrofit.create(serviceClass)
    }

    /**
     * Inline reified helper to create API service: RetrofitClient.createService<AuthApiService>()
     */
    inline fun <reified T> createService(): T {
        return create(T::class.java)
    }
}
