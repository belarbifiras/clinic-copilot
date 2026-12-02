package com.clinic.copilot.core.network

import com.clinic.copilot.core.session.TokenProvider
import com.clinic.copilot.data.remote.ChatApiService
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Singleton

/**
 * Client réseau unique de l'application : un seul OkHttp, un seul Retrofit gateway,
 * plus le client dédié `/api/chat/` pour ChatApiService.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val GATEWAY_BASE_URL = "http://192.168.1.6:8085/"
    private const val CHAT_BASE_URL = "http://192.168.1.6:8085/api/chat/"

    @Provides
    @Singleton
    fun fournirMoshi(): Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    @Provides
    @Singleton
    fun fournirOkHttpClient(tokenProvider: TokenProvider): OkHttpClient {
        val journalisation = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        return OkHttpClient.Builder()
            .addInterceptor(AuthorizationInterceptor(tokenProvider))
            .addInterceptor(journalisation)
            .build()
    }

    @Provides
    @Singleton
    fun fournirRetrofit(moshi: Moshi, client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(CHAT_BASE_URL)
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    @Provides
    @Singleton
    fun fournirChatApiService(retrofit: Retrofit): ChatApiService =
        retrofit.create(ChatApiService::class.java)

    @Provides
    @Singleton
    fun fournirClinicApiService(moshi: Moshi, client: OkHttpClient): ClinicApiService = Retrofit.Builder()
        .baseUrl(GATEWAY_BASE_URL)
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(ClinicApiService::class.java)
}

internal class AuthorizationInterceptor(
    private val tokenProvider: TokenProvider,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = tokenProvider.obtenirToken()
        val request = chain.request()
        // Ne pas injecter d'ancien Bearer sur l'endpoint de login Keycloak
        val isTokenEndpoint = request.url.encodedPath.contains("/protocol/openid-connect/token")
        val requete = if (token.isNullOrBlank() || isTokenEndpoint) {
            request
        } else {
            request.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        return chain.proceed(requete)
    }
}
