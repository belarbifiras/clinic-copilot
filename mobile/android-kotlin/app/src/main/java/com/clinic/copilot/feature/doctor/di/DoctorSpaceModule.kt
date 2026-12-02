package com.clinic.copilot.feature.doctor.di

import com.clinic.copilot.feature.doctor.data.DoctorSpaceApiService
import com.clinic.copilot.feature.doctor.data.DoctorSpaceRepositoryImpl
import com.clinic.copilot.feature.doctor.domain.DoctorSpaceRepository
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
abstract class DoctorSpaceModule {

    @Binds
    @Singleton
    abstract fun bindDoctorSpaceRepository(impl: DoctorSpaceRepositoryImpl): DoctorSpaceRepository

    companion object {
        @Provides
        @Singleton
        fun provideDoctorSpaceApiService(moshi: Moshi, client: OkHttpClient): DoctorSpaceApiService =
            Retrofit.Builder()
                .baseUrl("http://192.168.1.6:8085/")
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(DoctorSpaceApiService::class.java)
    }
}
