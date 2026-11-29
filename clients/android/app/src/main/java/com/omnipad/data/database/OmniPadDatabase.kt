package com.omnipad.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [ControllerLayoutEntity::class],
    version = 2,
    exportSchema = false
)
abstract class OmniPadDatabase : RoomDatabase() {

    abstract fun controllerLayoutDao(): ControllerLayoutDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    ALTER TABLE controller_layouts
                    ADD COLUMN controlsJson TEXT NOT NULL DEFAULT '[]'
                    """.trimIndent()
                )
            }
        }
    }
}