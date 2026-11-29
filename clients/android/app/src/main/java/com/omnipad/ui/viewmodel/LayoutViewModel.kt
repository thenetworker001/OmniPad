package com.omnipad.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.omnipad.data.model.BuiltInLayouts
import com.omnipad.data.model.ControllerLayout
import com.omnipad.data.repository.LayoutRepository
import com.omnipad.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import kotlinx.coroutines.flow.map
import com.omnipad.data.model.ControlInstance

class LayoutViewModel(
    private val repository: LayoutRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _activeLayoutId = MutableStateFlow(
        BuiltInLayouts.DEFAULT_GAMEPAD.id
    )

    val activeLayoutId: StateFlow<String> = _activeLayoutId

    val layouts: StateFlow<List<ControllerLayout>> =
        repository.getAllLayouts()
            .map { customLayouts ->
                listOf(BuiltInLayouts.DEFAULT_GAMEPAD) + customLayouts
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = listOf(BuiltInLayouts.DEFAULT_GAMEPAD)
            )

    init {
        viewModelScope.launch {
            combine(
                settingsRepository.activeLayoutId,
                layouts
            ) { savedId, availableLayouts ->

                if (
                    savedId != null &&
                    availableLayouts.any { it.id == savedId }
                ) {
                    savedId
                } else {
                    BuiltInLayouts.DEFAULT_GAMEPAD.id
                }
            }.collect { validId ->

                if (_activeLayoutId.value != validId) {
                    _activeLayoutId.value = validId
                }

                // Persist the fallback if the saved ID is invalid.
                settingsRepository.saveActiveLayoutId(validId)
            }
        }
    }

    fun activateLayout(id: String) {
        if (layouts.value.any { it.id == id }) {
            _activeLayoutId.value = id

            viewModelScope.launch {
                settingsRepository.saveActiveLayoutId(id)
            }
        }
    }

    fun duplicateLayout(original: ControllerLayout) {
        val copy = original.copy(
            id = UUID.randomUUID().toString(),
            name = "${original.name} Copy",
            isBuiltIn = false
        )

        viewModelScope.launch {
            repository.insertLayout(copy)
        }
    }

    fun renameLayout(id: String, newName: String) {
        val layout = layouts.value.find { it.id == id } ?: return
        if (layout.isBuiltIn) return

        val trimmedName = newName.trim()
        if (trimmedName.isBlank()) return

        viewModelScope.launch {
            repository.updateLayout(
                layout.copy(name = trimmedName)
            )
        }
    }

    fun deleteLayout(id: String) {
        val layout = layouts.value.find { it.id == id } ?: return
        if (layout.isBuiltIn) return

        viewModelScope.launch {
            repository.deleteLayout(id)

            if (_activeLayoutId.value == id) {
                activateLayout(BuiltInLayouts.DEFAULT_GAMEPAD.id)
            }
        }
    }

    fun createLayout(
        name: String,
        controls: List<ControlInstance>,
        onSaved: () -> Unit
    ) {
        val trimmedName = name.trim()

        if (trimmedName.isBlank()) return

        val newLayout = ControllerLayout(
            id = UUID.randomUUID().toString(),
            name = trimmedName,
            description = "",
            isBuiltIn = false,
            controls = controls.toList()
        )

        viewModelScope.launch {
            repository.insertLayout(newLayout)
            onSaved()
        }
    }

    fun saveLayout(
        existingLayoutId: String?,
        name: String,
        controls: List<ControlInstance>,
        onSaved: () -> Unit
    ) {
        val trimmedName = name.trim()
        if (trimmedName.isBlank()) return

        viewModelScope.launch {
            if (existingLayoutId != null) {

                val existing = layouts.value.firstOrNull {
                    it.id == existingLayoutId
                } ?: return@launch

                if (existing.isBuiltIn) return@launch

                repository.updateLayout(
                    existing.copy(
                        name = trimmedName,
                        controls = controls.toList()
                    )
                )

            } else {

                val newLayout = ControllerLayout(
                    id = UUID.randomUUID().toString(),
                    name = trimmedName,
                    description = "",
                    isBuiltIn = false,
                    controls = controls.toList()
                )

                repository.insertLayout(newLayout)
            }

            onSaved()
        }
    }
}