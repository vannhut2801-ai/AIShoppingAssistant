package com.example.aishoppingassistant.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    // Network services are currently handled via Firebase/Firestore and Room local DB.
    // REST API integration (Retrofit) can be added here when a real backend is available.
}
