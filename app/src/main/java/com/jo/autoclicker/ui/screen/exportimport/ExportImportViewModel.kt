package com.jo.autoclicker.ui.screen.exportimport

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jo.autoclicker.domain.repository.ProfileRepository
import com.jo.autoclicker.domain.usecase.ExportAllDataUseCase
import com.jo.autoclicker.domain.usecase.ExportProfileUseCase
import com.jo.autoclicker.domain.usecase.ImportDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ExportImportViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val exportProfileUseCase: ExportProfileUseCase,
    private val exportAllDataUseCase: ExportAllDataUseCase,
    private val importDataUseCase: ImportDataUseCase
) : ViewModel() {

    val profiles = profileRepository.getAllProfilesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    suspend fun exportProfile(profileId: Long): String? {
        return exportProfileUseCase(profileId)
    }

    suspend fun exportAllData(): String {
        return exportAllDataUseCase()
    }

    suspend fun importData(jsonString: String, replaceAll: Boolean): Boolean {
        return importDataUseCase(jsonString, replaceAll)
    }
}
