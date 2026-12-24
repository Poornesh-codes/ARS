package com.ars.activityrecognition.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SessionEntity::class, ActivityPredictionEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ArsDatabase : RoomDatabase() {
    abstract fun arsDao(): ArsDao

    companion object {
        @Volatile
        private var INSTANCE: ArsDatabase? = null

        fun getInstance(context: Context): ArsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ArsDatabase::class.java,
                    "ars_har.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
