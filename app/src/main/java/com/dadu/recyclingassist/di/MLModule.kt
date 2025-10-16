package com.dadu.recyclingassist.di

import android.content.Context
import com.dadu.recyclingassist.data.ml.RecyclingModelInterpreter
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MLModule {

    @Provides
    @Singleton
    fun provideRecyclingModelInterpreter(
        @ApplicationContext context: Context
    ): RecyclingModelInterpreter {
        return RecyclingModelInterpreter(context)
    }
}