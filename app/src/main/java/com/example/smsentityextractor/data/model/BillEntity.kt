package com.example.smsentityextractor.data.model

data class BillEntity(
    val merchantDisplayName: String? = null,
    val amount: String? = null,
    val dueDate: String? = null,
    val paymentType: String? = null
)

data class ExtractedEntities(
    val billEntity: BillEntity,
    val confidence: Float = 0f,
    val originalText: String
)