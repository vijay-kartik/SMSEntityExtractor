package com.example.smsentityextractor.domain.repository

import com.example.smsentityextractor.domain.model.ExtractionResult

interface EntityExtractionRepository {
    suspend fun extractEntities(text: String): ExtractionResult
    suspend fun extractFullEntityString(text: String): String
}