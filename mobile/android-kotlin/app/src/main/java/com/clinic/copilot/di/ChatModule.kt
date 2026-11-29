package com.clinic.copilot.di

import com.clinic.copilot.data.ChatRepository
import com.clinic.copilot.data.ChatRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Fournit l'implémentation réelle du dépôt de messagerie (`chat-service` via la gateway).
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class ChatModule {

    @Binds
    @Singleton
    abstract fun lierChatRepository(impl: ChatRepositoryImpl): ChatRepository
}
