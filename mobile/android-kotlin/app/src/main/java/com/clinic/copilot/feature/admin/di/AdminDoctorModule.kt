package com.clinic.copilot.feature.admin.di

import com.clinic.copilot.feature.admin.data.AdminDoctorApiService
import com.clinic.copilot.feature.admin.data.AdminDoctorRepositoryImpl
import com.clinic.copilot.feature.admin.domain.AdminDoctorRepository
import com.squareup.moshi.Moshi
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AdminDoctorModule {
    @Binds
    @Singleton
    abstract fun bindAdminDoctorRepository(impl: AdminDoctorRepositoryImpl): AdminDoctorRepository

    companion object {
        @Provides
        @Singleton
        fun provideAdminDoctorApiService(moshi: Moshi, client: OkHttpClient): AdminDoctorApiService =
            Retrofit.Builder()
                .baseUrl("http://192.168.1.6:8085/")
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(AdminDoctorApiService::class.java)
    }
}
