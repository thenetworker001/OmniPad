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
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.distinctUntilChanged

class LayoutViewModel(
    private val repository: LayoutRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _activeLayoutId = MutableStateFlow(
        BuiltInLayouts.DEFAULT_GAMEPAD.id
    )

    val activeLayoutId: StateFlow<String> = _activeLayoutId

    private val _uiMessages = Channel<String>(Channel.BUFFERED)
    val uiMessages = _uiMessages.receiveAsFlow()

    private suspend fun runLayoutOperation(
        errorMessage: String,
        operation: suspend () -> Unit
    ): Boolean {
        return try {
            operation()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("LayoutViewModel", errorMessage, e)
            _uiMessages.send(errorMessage)
            false
        }
    }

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
            }
                .distinctUntilChanged()
                .collect { validId ->

                    if (_activeLayoutId.value != validId) {
                        _activeLayoutId.value = validId
                    }

                    // Persist the fallback if the saved ID is invalid.
                    settingsRepository.saveActiveLayoutId(validId)
                }
        }
    }

    private fun buildNewLayout(
        name: String,
        controls: List<ControlInstance>
    ): ControllerLayout {
        return ControllerLayout(
            id = UUID.randomUUID().toString(),
            name = name,
            description = "",
            isBuiltIn = false,
            controls = controls.toList()
        )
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
            isBuiltIn = false,
            controls = original.controls.map { control ->
                control.copy(
                    definition = control.definition.copy(
                        id = UUID.randomUUID().toString()
                    )
                )
            }
        )

        viewModelScope.launch {
            runLayoutOperation("Couldn't duplicate layout.") {
                repository.insertLayout(copy)
            }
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

        if (trimmedName.isBlank()) {
            _uiMessages.trySend("Layout name cannot be empty.")
            return
        }

        val newLayout = buildNewLayout(trimmedName, controls)

        viewModelScope.launch {
            val success = runLayoutOperation("Couldn't create layout.") {
                repository.insertLayout(newLayout)
            }

            if (success) {
                onSaved()
            }
        }
    }

    fun saveLayout(
        existingLayoutId: String?,
        name: String,
        controls: List<ControlInstance>,
        onSaved: () -> Unit
    ) {
        val trimmedName = name.trim()
        if (trimmedName.isBlank()) {
            _uiMessages.trySend("Layout name cannot be empty.")
            return
        }

        viewModelScope.launch {

            val existingLayout = if (existingLayoutId != null) {
                layouts.value.firstOrNull {
                    it.id == existingLayoutId
                } ?: run {
                    _uiMessages.send("Couldn't find the layout. It may have been deleted.")
                    return@launch
                }
            } else {
                null
            }

            if (existingLayout?.isBuiltIn == true) {
                _uiMessages.send("Built-in layouts cannot be edited.")
                return@launch
            }

            val success = runLayoutOperation("Couldn't save layout.") {

                if (existingLayout != null) {

                    val updatedRows = repository.updateLayout(
                        existingLayout.copy(
                            name = trimmedName,
                            controls = controls.toList()
                        )
                    )

                    check(updatedRows > 0) {
                        "Layout no longer exists in the database."
                    }

                } else {

                    val newLayout = buildNewLayout(trimmedName, controls)

                    repository.insertLayout(newLayout)
                }
            }

            if (success) {
                onSaved()
            }
        }
    }
}