package com.omnipad.data.repository

import com.omnipad.data.database.ControllerLayoutDao
import com.omnipad.data.database.ControllerLayoutEntity
import com.omnipad.data.model.ControllerLayout
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class LayoutRepository(
    private val dao: ControllerLayoutDao
) {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    fun getAllLayouts(): Flow<List<ControllerLayout>> {
        return dao.getAllLayouts().map { entities ->
            entities.map { it.toControllerLayout() }
        }
    }

    suspend fun insertLayout(layout: ControllerLayout) {
        require(!layout.isBuiltIn) {
            "Built-in layouts cannot be stored as custom layouts."
        }

        dao.insertLayout(layout.toEntity())
    }

    suspend fun updateLayout(layout: ControllerLayout) {
        require(!layout.isBuiltIn) {
            "Built-in layouts cannot be updated."
        }

        dao.updateLayout(layout.toEntity())
    }

    suspend fun deleteLayout(layoutId: String) {
        dao.deleteLayout(layoutId)
    }

    private fun ControllerLayout.toEntity(): ControllerLayoutEntity {
        return ControllerLayoutEntity(
            id = id,
            name = name,
            description = description,
            controlsJson = json.encodeToString(controls)
        )
    }
}