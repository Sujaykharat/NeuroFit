package com.sujay.fitness.di

import android.content.Context
import com.sujay.fitness.data.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideUserPreferences(@ApplicationContext context: Context): UserPreferences {
        return UserPreferences(context)
    }

    @Provides
    @Singleton
    fun provideWorkoutProgressManager(@ApplicationContext context: Context): WorkoutProgressManager {
        return WorkoutProgressManager(context)
    }

    @Provides
    @Singleton
    fun provideWorkoutHistoryManager(@ApplicationContext context: Context): WorkoutHistoryManager {
        return WorkoutHistoryManager(context)
    }

    @Provides
    @Singleton
    fun provideNutritionManager(userPrefs: UserPreferences): NutritionManager {
        return NutritionManager(userPrefs)
    }

    @Provides
    @Singleton
    fun provideNutritionProgressManager(userPrefs: UserPreferences): NutritionProgressManager {
        return NutritionProgressManager(userPrefs)
    }
}
