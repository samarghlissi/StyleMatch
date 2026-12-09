package com.example.stylematch.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// Version 2 : calendrier de tenues
private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `planned` " +
                "(`date` TEXT NOT NULL, `itemIds` TEXT NOT NULL, PRIMARY KEY(`date`))"
        )
    }
}

// Version 3 : goûts appris (J'aime / Je n'aime pas)
private val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `preferences` " +
                "(`itemId` INTEGER NOT NULL, `score` INTEGER NOT NULL, PRIMARY KEY(`itemId`))"
        )
    }
}

@Database(
    entities = [ClothingItem::class, PlannedOutfit::class, ItemPreference::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): ClothingDao
    abstract fun planned(): PlannedDao
    abstract fun prefs(): PreferenceDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "stylematch.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { instance = it }
            }
    }
}
