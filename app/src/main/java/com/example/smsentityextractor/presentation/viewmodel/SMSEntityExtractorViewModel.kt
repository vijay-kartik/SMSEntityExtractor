package com.example.smsentityextractor.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smsentityextractor.data.repository.MLKitEntityExtractionRepository
import com.example.smsentityextractor.domain.model.ExtractionResult
import com.example.smsentityextractor.domain.repository.EntityExtractionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SMSEntityExtractorViewModel(
    private val repository: EntityExtractionRepository = MLKitEntityExtractionRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SMSEntityExtractorUiState())
    val uiState: StateFlow<SMSEntityExtractorUiState> = _uiState.asStateFlow()

    fun onSmsTextChanged(text: String) {
        _uiState.value = _uiState.value.copy(
            smsText = text,
            extractionResult = ExtractionResult.Initial
        )
    }

    fun onSenderNameChanged(name: String) {
        _uiState.value = _uiState.value.copy(
            senderName = name,
            extractionResult = ExtractionResult.Initial
        )
    }

    fun extractEntities() {
        val currentText = _uiState.value.smsText.trim()
        val currentSender = _uiState.value.senderName.trim()

        if (currentText.isEmpty() || currentSender.isEmpty()) {
            _uiState.value = _uiState.value.copy(
                extractionResult = ExtractionResult.Error(
                    IllegalArgumentException("Please fill in both SMS text and sender name.")
                )
            )
            return
        }

        _uiState.value = _uiState.value.copy(extractionResult = ExtractionResult.Loading)

        viewModelScope.launch {
            val result = repository.extractEntities(currentText)
            _uiState.value = _uiState.value.copy(extractionResult = result)

            val fullStringResult = repository.extractFullEntityString(currentText)
            _uiState.value = _uiState.value.copy(fullEntityString = fullStringResult)
        }
    }

    fun clearResults() {
        _uiState.value = _uiState.value.copy(
            smsText = "",
            senderName = "",
            extractionResult = ExtractionResult.Initial
        )
    }
}

data class SMSEntityExtractorUiState(
    val smsText: String = "",
    val senderName: String = "",
    val extractionResult: ExtractionResult = ExtractionResult.Initial,
    val fullEntityString: String = ""
)