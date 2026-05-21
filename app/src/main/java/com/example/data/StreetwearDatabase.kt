package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        StreetwearProduct::class,
        CartItem::class,
        StyleProfile::class,
        ChatMessage::class,
        UserOutfit::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StreetwearDatabase : RoomDatabase() {
    abstract fun streetwearDao(): StreetwearDao

    companion object {
        @Volatile
        private var INSTANCE: StreetwearDatabase? = null

        fun getDatabase(context: Context): StreetwearDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StreetwearDatabase::class.java,
                    "dopedrop_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
