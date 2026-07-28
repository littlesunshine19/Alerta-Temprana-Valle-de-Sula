package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.AlertLogEntity
import com.example.data.model.ContactEntity
import com.example.data.model.StationEntity

@Database(
    entities = [StationEntity::class, ContactEntity::class, AlertLogEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FloodDatabase : RoomDatabase() {
    abstract fun floodDao(): FloodDao

    companion object {
        @Volatile
        private var INSTANCE: FloodDatabase? = null

        fun getDatabase(context: Context): FloodDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FloodDatabase::class.java,
                    "flood_honduras_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
