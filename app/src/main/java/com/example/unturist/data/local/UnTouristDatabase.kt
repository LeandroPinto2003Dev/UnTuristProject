package com.example.unturist.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PlaceEntity::class, CrowdReportEntity::class, UserEntity::class],
    version = 5,
    exportSchema = false
)
abstract class UnTouristDatabase : RoomDatabase() {

    abstract fun placeDao(): PlaceDao
    abstract fun crowdReportDao(): CrowdReportDao
    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: UnTouristDatabase? = null

        fun getDatabase(context: Context): UnTouristDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    UnTouristDatabase::class.java,
                    "untourist_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
