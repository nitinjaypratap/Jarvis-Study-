package com.jarvis.topper.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.jarvis.topper.data.local.dao.StudentDao
import com.jarvis.topper.data.local.entity.StudentEntity
import com.jarvis.topper.quantum.data.local.dao.MeasurementDao
import com.jarvis.topper.quantum.data.local.entity.MeasurementPointEntity
import com.jarvis.topper.quantum.data.local.entity.MeasurementSessionEntity

@Database(
    entities = [
        StudentEntity::class,
        MeasurementSessionEntity::class,
        MeasurementPointEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun studentDao(): StudentDao

    abstract fun measurementDao(): MeasurementDao

    companion object {
        private const val DATABASE_NAME = "jarvis_topper_db"

        /**
         * Explicit non-destructive migration preserving all existing `students` rows
         * and creating Quantum measurement storage tables with foreign keys and indices.
         */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `quantum_measurement_sessions` (
                        `sessionId` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `measurementType` TEXT NOT NULL,
                        `unitPreference` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`sessionId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_quantum_measurement_sessions_createdAtMillis` " +
                        "ON `quantum_measurement_sessions` (`createdAtMillis`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `quantum_measurement_points` (
                        `pointId` TEXT NOT NULL,
                        `sessionId` TEXT NOT NULL,
                        `orderIndex` INTEGER NOT NULL,
                        `xMeters` REAL NOT NULL,
                        `yMeters` REAL NOT NULL,
                        `zMeters` REAL NOT NULL,
                        `confidence` TEXT NOT NULL,
                        `source` TEXT NOT NULL,
                        `timestampNanos` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`pointId`),
                        FOREIGN KEY(`sessionId`) REFERENCES `quantum_measurement_sessions`(`sessionId`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_quantum_measurement_points_sessionId` " +
                        "ON `quantum_measurement_points` (`sessionId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_quantum_measurement_points_sessionId_orderIndex` " +
                        "ON `quantum_measurement_points` (`sessionId`, `orderIndex`)"
                )
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
