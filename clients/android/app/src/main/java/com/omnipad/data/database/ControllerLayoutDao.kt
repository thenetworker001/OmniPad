package com.omnipad.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ControllerLayoutDao {

    @Query("SELECT * FROM controller_layouts ORDER BY name ASC")
    fun getAllLayouts(): Flow<List<ControllerLayoutEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertLayout(layout: ControllerLayoutEntity)

    @Update
    suspend fun updateLayout(layout: ControllerLayoutEntity): Int

    @Query("DELETE FROM controller_layouts WHERE id = :layoutId")
    suspend fun deleteLayout(layoutId: String)
}