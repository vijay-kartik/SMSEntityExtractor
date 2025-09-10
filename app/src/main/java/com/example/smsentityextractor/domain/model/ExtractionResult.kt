package com.example.smsentityextractor.domain.model

import com.example.smsentityextractor.data.model.ExtractedEntities

sealed class ExtractionResult {
    data class Success(val entities: ExtractedEntities) : ExtractionResult()
    data class Error(val exception: Throwable) : ExtractionResult()
    object Loading : ExtractionResult()
    object Initial : ExtractionResult()
}