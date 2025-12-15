package com.alex.yang.media3pipelinecompose.presentation.di

import com.alex.yang.media3pipelinecompose.data.engine.Media3Engine
import com.alex.yang.media3pipelinecompose.data.engine.Media3EngineImpl
import com.alex.yang.media3pipelinecompose.data.repository.MediaProcessingRepositoryImpl
import com.alex.yang.media3pipelinecompose.domain.repository.MediaProcessingRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Created by AlexYang on 2025/12/15.
 *
 *
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class Media3Binds {
    @Binds
    @Singleton
    abstract fun bindMediaProcessingRepository(impl: MediaProcessingRepositoryImpl): MediaProcessingRepository

//    @Binds
//    @Singleton
//    abstract fun bindMedia3Engine(impl: Media3EngineImpl): Media3Engine
}