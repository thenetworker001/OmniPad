package com.omnipad.data.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.omnipad.data.model.ControlInstance
import com.omnipad.data.model.ControllerLayout
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

private val layoutJson = Json {
    ignoreUnknownKeys = true
}

@Entity(tableName = "controller_layouts")
data class ControllerLayoutEntity(

    @PrimaryKey
    val id: String,

    val name: String,

    val description: String,

    @ColumnInfo(defaultValue = "'[]'")
    val controlsJson: String = "[]"

) {
    fun toControllerLayout(): ControllerLayout {
        return ControllerLayout(
            id = id,
            name = name,
            description = description,
            isBuiltIn = false,
            controls = layoutJson.decodeFromString<List<ControlInstance>>(
                controlsJson
            )
        )
    }
}