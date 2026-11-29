package com.clinic.copilot.feature.auth.di

import com.clinic.copilot.feature.auth.data.AuthRepositoryImpl
import com.clinic.copilot.feature.auth.domain.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Fournit l'implémentation réelle du dépôt d'authentification. */
@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {

    @Binds
    @Singleton
    abstract fun lierAuthRepository(impl: AuthRepositoryImpl): AuthRepository
}
