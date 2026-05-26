package com.sujay.fitness.di

import com.sujay.fitness.profile.FirestoreUserProfileRepository
import com.sujay.fitness.profile.UserProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class UserProfileModule {
  @Binds
  @Singleton
  abstract fun bindUserProfileRepository(impl: FirestoreUserProfileRepository): UserProfileRepository
}

