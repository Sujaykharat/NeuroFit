package com.sujay.fitness.di

import com.sujay.fitness.network.AiProgressAnalysisService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideAiProgressAnalysisService(): AiProgressAnalysisService {
        return AiProgressAnalysisService()
    }
}
