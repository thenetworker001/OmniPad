package com.omnipad.data.database

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    @Volatile
    private var INSTANCE: OmniPadDatabase? = null

    fun getDatabase(context: Context): OmniPadDatabase {

        return INSTANCE ?: synchronized(this) {

            val instance = Room.databaseBuilder(
                context.applicationContext,
                OmniPadDatabase::class.java,
                "omnipad_database"
            )
                .addMigrations(OmniPadDatabase.MIGRATION_1_2)
                .build()

            INSTANCE = instance

            instance
        }
    }
}