package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [AppRotationRule::class],
    version = 1,
    exportSchema = false,
)
abstract class RotateProDatabase : RoomDatabase() {
    abstract fun appRotationRuleDao(): AppRotationRuleDao

    companion object {
        @Volatile
        private var instance: RotateProDatabase? = null

        fun getInstance(context: Context): RotateProDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    RotateProDatabase::class.java,
                    "rotate_pro.db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
    }
}
