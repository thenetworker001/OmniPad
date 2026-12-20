package com.omnipad.data.repository

import com.omnipad.data.database.ControllerLayoutDao
import com.omnipad.data.database.ControllerLayoutEntity
import com.omnipad.data.model.ControllerLayout
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import android.util.Log
import com.omnipad.data.validation.LayoutValidator

class LayoutRepository(
    private val dao: ControllerLayoutDao
) {

    private val json = Json

    fun getAllLayouts(): Flow<List<ControllerLayout>> {
        return dao.getAllLayouts().map { entities ->
            entities.mapNotNull { entity ->
                try {
                    entity.toControllerLayout()
                } catch (e: kotlinx.serialization.SerializationException) {
                    Log.e(
                        "LayoutRepository",
                        "Skipping layout ${entity.id}: invalid controls JSON.",
                        e
                    )
                    null
                } catch (e: IllegalArgumentException) {
                    Log.e(
                        "LayoutRepository",
                        "Skipping layout ${entity.id}: invalid control values.",
                        e
                    )
                    null
                }
            }
        }
    }

    suspend fun insertLayout(layout: ControllerLayout) {
        require(!layout.isBuiltIn) {
            "Built-in layouts cannot be stored as custom layouts."
        }

        validateLayout(layout)

        dao.insertLayout(layout.toEntity())
    }

    suspend fun updateLayout(layout: ControllerLayout): Int {
        require(!layout.isBuiltIn) {
            "Built-in layouts cannot be updated."
        }

        validateLayout(layout)

        return dao.updateLayout(layout.toEntity())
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

    private fun validateLayout(layout: ControllerLayout) {
        val result = LayoutValidator.validate(layout)

        require(result.isValid) {
            result.errors.joinToString("\n")
        }
    }
}