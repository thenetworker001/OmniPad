package com.omnipad.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.omnipad.data.repository.LayoutRepository
import com.omnipad.data.repository.SettingsRepository

class LayoutViewModelFactory(
    private val repository: LayoutRepository,
    private val settingsRepository: SettingsRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(LayoutViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LayoutViewModel(
                repository,
                settingsRepository
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}