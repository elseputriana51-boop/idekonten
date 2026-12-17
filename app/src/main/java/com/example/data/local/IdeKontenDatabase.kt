package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [ContentIdeaEntity::class, CreatorPresetEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(RoomConverters::class)
abstract class IdeKontenDatabase : RoomDatabase() {
    abstract fun contentIdeaDao(): ContentIdeaDao
    abstract fun creatorPresetDao(): CreatorPresetDao

    companion object {
        @Volatile
        private var INSTANCE: IdeKontenDatabase? = null

        fun getInstance(context: Context): IdeKontenDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    IdeKontenDatabase::class.java,
                    "ide_konten_local.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
