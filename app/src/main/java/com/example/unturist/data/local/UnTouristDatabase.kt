package com.example.unturist.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PlaceEntity::class],
    version = 1,
    exportSchema = false
)
abstract class  UnTouristDatabase : RoomDatabase() {
    companion object {
        @Volatile
        private  var INSTANCE: UnTouristDatabase? = null

        fun getDatabase(context: Context) : UnTouristDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    UnTouristDatabase::class.java,
                    "untourist_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}