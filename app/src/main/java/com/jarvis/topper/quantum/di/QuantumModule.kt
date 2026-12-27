package com.jarvis.topper.quantum.di

import com.jarvis.topper.data.local.AppDatabase
import com.jarvis.topper.quantum.data.local.dao.MeasurementDao
import com.jarvis.topper.quantum.data.repository.MeasurementRepository
import com.jarvis.topper.quantum.data.repository.RoomMeasurementRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt bindings for Quantum persistence foundation.
 * Keeps existing [com.jarvis.topper.di.AppModule] untouched.
 */
@Module
@InstallIn(SingletonComponent::class)
object QuantumModule {

    @Provides
    fun provideMeasurementDao(database: AppDatabase): MeasurementDao {
        return database.measurementDao()
    }

    @Provides
    @Singleton
    fun provideMeasurementRepository(
        measurementDao: MeasurementDao
    ): MeasurementRepository {
        return RoomMeasurementRepository(measurementDao)
    }
}
