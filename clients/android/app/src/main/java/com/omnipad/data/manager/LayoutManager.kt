package com.omnipad.data.manager

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import com.omnipad.data.model.BuiltInLayouts
import com.omnipad.data.model.ControllerLayout
import java.util.UUID

object LayoutManager {

    // All available layouts
    private val _layouts = mutableStateListOf(
        BuiltInLayouts.DEFAULT_GAMEPAD
    )

    val layouts: List<ControllerLayout>
        get() = _layouts

    // Currently selected layout
    private val _activeLayoutId = mutableStateOf(
        BuiltInLayouts.DEFAULT_GAMEPAD.id
    )

    val activeLayoutId: String
        get() = _activeLayoutId.value

    val activeLayout: ControllerLayout
        get() = _layouts.find {
            it.id == _activeLayoutId.value
        } ?: BuiltInLayouts.DEFAULT_GAMEPAD

    // Select a layout
    fun activateLayout(id: String) {
        if (_layouts.any { it.id == id }) {
            _activeLayoutId.value = id
        }
    }

    // Duplicate an existing layout
    fun duplicateLayout(original: ControllerLayout) {

        val copy = original.copy(
            id = UUID.randomUUID().toString(),
            name = "${original.name} Copy",
            isBuiltIn = false
        )

        _layouts.add(copy)
    }

    // Delete a custom layout
    fun deleteLayout(id: String) {

        val layout = _layouts.find { it.id == id } ?: return

        if (layout.isBuiltIn) return

        _layouts.remove(layout)

        // Fall back to Default Gamepad if the active layout was deleted
        if (_activeLayoutId.value == id) {
            _activeLayoutId.value =
                BuiltInLayouts.DEFAULT_GAMEPAD.id
        }
    }

    // rename a layout
    fun renameLayout(id: String, newName: String) {
        val index = _layouts.indexOfFirst { it.id == id }

        if (index == -1) return

        val layout = _layouts[index]

        if (layout.isBuiltIn) return

        val trimmedName = newName.trim()

        if (trimmedName.isBlank()) return

        _layouts[index] = layout.copy(name = trimmedName)
    }
}