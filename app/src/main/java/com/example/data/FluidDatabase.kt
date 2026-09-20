package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CipherEntity::class,
        BeatEntity::class,
        JewelSlotEntity::class,
        BroadcastVoteEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FluidDatabase : RoomDatabase() {
    abstract fun fluidDao(): FluidDao

    companion object {
        @Volatile
        private var INSTANCE: FluidDatabase? = null

        fun getDatabase(context: Context): FluidDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FluidDatabase::class.java,
                    "fluid_motion_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
