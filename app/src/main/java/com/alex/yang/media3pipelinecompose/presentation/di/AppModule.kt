package com.alex.yang.media3pipelinecompose.presentation.di

import android.content.Context
import com.alex.yang.media3pipelinecompose.core.utils.AndroidFileResolver
import com.alex.yang.media3pipelinecompose.core.utils.DownloadsExporter
import com.alex.yang.media3pipelinecompose.core.utils.FileFactory
import com.alex.yang.media3pipelinecompose.data.engine.Media3Engine
import com.alex.yang.media3pipelinecompose.data.engine.Media3EngineImpl
import com.alex.yang.media3pipelinecompose.data.engine.util.VideoMetadataReader
import com.alex.yang.media3pipelinecompose.data.engine.util.WatermarkEffectsFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Created by AlexYang on 2025/12/15.
 *
 *
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideAndroidFileResolver(
        @ApplicationContext context: Context
    ) = AndroidFileResolver(context)

    @Provides
    @Singleton
    fun provideFileFactory(
        @ApplicationContext context: Context
    ) = FileFactory(context)

    @Provides
    @Singleton
    fun provideDownloadsExporter(
        @ApplicationContext context: Context
    ) = DownloadsExporter(context)

    @Provides
    @Singleton
    fun provideVideoMetadataReader() = VideoMetadataReader()

    @Provides
    @Singleton
    fun provideWatermarkEffectsFactory(
        @ApplicationContext context: Context,
        videoMetadataReader: VideoMetadataReader
    ) = WatermarkEffectsFactory(context, videoMetadataReader)

    @Provides
    @Singleton
    fun provideMedia3Engine(
        @ApplicationContext context: Context,
        downloadsExporter: DownloadsExporter,
        watermarkEffectsFactory: WatermarkEffectsFactory
    ): Media3Engine = Media3EngineImpl(context, downloadsExporter, watermarkEffectsFactory)
}