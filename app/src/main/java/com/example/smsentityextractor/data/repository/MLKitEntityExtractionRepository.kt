package com.example.smsentityextractor.data.repository

import com.example.smsentityextractor.data.model.BillEntity
import com.example.smsentityextractor.data.model.ExtractedEntities
import com.example.smsentityextractor.domain.model.ExtractionResult
import com.example.smsentityextractor.domain.repository.EntityExtractionRepository
import com.google.mlkit.nl.entityextraction.DateTimeEntity
import com.google.mlkit.nl.entityextraction.EntityAnnotation
import com.google.mlkit.nl.entityextraction.EntityExtraction
import com.google.mlkit.nl.entityextraction.EntityExtractionParams
import com.google.mlkit.nl.entityextraction.EntityExtractorOptions
import com.google.mlkit.nl.entityextraction.MoneyEntity
import com.google.mlkit.nl.entityextraction.TrackingNumberEntity
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class MLKitEntityExtractionRepository : EntityExtractionRepository {
    
    private val extractor = EntityExtraction.getClient(
        EntityExtractorOptions.Builder(EntityExtractorOptions.ENGLISH)
            .build()
    )

    override suspend fun extractEntities(text: String): ExtractionResult {
        return try {
            ensureModelDownloaded()
            val annotations = performEntityExtraction(text)
            val billEntity = mapAnnotationsToBillEntity(annotations, text)
            ExtractionResult.Success(billEntity)
        } catch (exception: Exception) {
            ExtractionResult.Error(exception)
        }
    }

    override suspend fun extractFullEntityString(text: String): String {
        return try {
            ensureModelDownloaded()
            val annotations = performEntityExtraction(text)
            val billEntity = annotations.map { it.toString() }
            billEntity.joinToString("\n")
        } catch (exception: Exception) {
            "Error extracting entities: ${exception.message}"
        }
    }

    private suspend fun ensureModelDownloaded() = 
        suspendCancellableCoroutine { continuation ->
            extractor.downloadModelIfNeeded()
                .addOnSuccessListener {
                    continuation.resume(Unit)
                }
                .addOnFailureListener { exception ->
                    continuation.resume(Unit) // Continue even if download fails
                }
        }

    private suspend fun performEntityExtraction(text: String): List<EntityAnnotation> = 
        suspendCancellableCoroutine { continuation ->
            val params = EntityExtractionParams.Builder(text).build()
            
            extractor.annotate(params)
                .addOnSuccessListener { annotations ->
                    continuation.resume(annotations)
                }
                .addOnFailureListener { exception ->
                    continuation.resume(emptyList())
                }

            continuation.invokeOnCancellation {
                // Handle cancellation if needed
            }
        }

    private fun mapAnnotationsToBillEntity(annotations: List<EntityAnnotation>, originalText: String): ExtractedEntities {
        var merchantName: String? = null
        var amount: String? = null
        var dueDate: String? = null
        var paymentType: String? = null

        annotations.forEach { annotation ->
            annotation.entities.forEach { entity ->
                when (entity) {
                    is MoneyEntity -> {
                        amount = buildString {
                            if (entity.integerPart > 0) append(entity.integerPart)
                            if (entity.fractionalPart > 0) {
                                if (entity.integerPart > 0) append(".")
                                append(String.format("%02d", entity.fractionalPart))
                            }
                            if (entity.unnormalizedCurrency.isNotEmpty()) {
                                append(" ${entity.unnormalizedCurrency}")
                            }
                        }
                    }
                    is DateTimeEntity -> {
                        dueDate = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
                            .format(java.util.Date(entity.timestampMillis))
                    }

                    is TrackingNumberEntity -> {
                        merchantName = buildString {
                            append("Tracking number:${entity.parcelTrackingNumber}")
                        }
                    }

                    else -> {
                        if (paymentType == null) {
                            paymentType = buildString {
                                append("Other entities: $entity")
                            }
                        } else {
                            paymentType += ", $entity"
                        }
                    }
                }
            }
        }

        // Enhanced pattern matching for bill-specific entities
        merchantName = merchantName ?: extractMerchantFromText(originalText)
        amount = amount ?: extractAmountFromText(originalText)
        dueDate = dueDate ?: extractDueDateFromText(originalText)
        paymentType = extractPaymentTypeFromText(originalText)

        val billEntity = BillEntity(
            merchantDisplayName = merchantName,
            amount = amount,
            dueDate = dueDate,
            paymentType = paymentType
        )

        return ExtractedEntities(
            billEntity = billEntity,
            confidence = calculateConfidence(billEntity),
            originalText = originalText
        )
    }

    private fun extractMerchantFromText(text: String): String? {
        val merchantPatterns = listOf(
            Regex("(?i)from\\s+([A-Za-z\\s]+)(?=\\s|$|[.,])"),
            Regex("(?i)bill\\s+from\\s+([A-Za-z\\s]+)(?=\\s|$|[.,])"),
            Regex("(?i)([A-Za-z\\s]+)\\s+bill", RegexOption.IGNORE_CASE)
        )

        merchantPatterns.forEach { pattern ->
            pattern.find(text)?.let { match ->
                val merchant = match.groupValues.getOrNull(1)?.trim()
                if (!merchant.isNullOrBlank() && merchant.length > 2) {
                    return merchant
                }
            }
        }
        return null
    }

    private fun extractAmountFromText(text: String): String? {
        val amountPatterns = listOf(
            Regex("₹\\s*([0-9,]+(?:\\.[0-9]{2})?)"),
            Regex("Rs\\.?\\s*([0-9,]+(?:\\.[0-9]{2})?)"),
            Regex("amount\\s*:?\\s*₹?\\s*([0-9,]+(?:\\.[0-9]{2})?)"),
            Regex("\\$\\s*([0-9,]+(?:\\.[0-9]{2})?)")
        )

        amountPatterns.forEach { pattern ->
            pattern.find(text)?.let { match ->
                return match.groupValues.getOrNull(1)?.replace(",", "")
            }
        }
        return null
    }

    private fun extractDueDateFromText(text: String): String? {
        val datePatterns = listOf(
            Regex("due\\s+(?:on\\s+|by\\s+)?([0-9]{1,2}[/-][0-9]{1,2}[/-][0-9]{2,4})", RegexOption.IGNORE_CASE),
            Regex("pay\\s+by\\s+([0-9]{1,2}[/-][0-9]{1,2}[/-][0-9]{2,4})", RegexOption.IGNORE_CASE),
            Regex("([0-9]{1,2}\\s+(?:Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)\\s+[0-9]{2,4})", RegexOption.IGNORE_CASE)
        )

        datePatterns.forEach { pattern ->
            pattern.find(text)?.let { match ->
                return match.groupValues.getOrNull(1)
            }
        }
        return null
    }

    private fun extractPaymentTypeFromText(text: String): String? {
        val paymentPatterns = mapOf(
            "credit card" to Regex("(?i)credit\\s+card|visa|mastercard|amex"),
            "debit card" to Regex("(?i)debit\\s+card"),
            "bank transfer" to Regex("(?i)bank\\s+transfer|wire\\s+transfer|ach"),
            "upi" to Regex("(?i)upi|paytm|gpay|phonepe|bhim"),
            "cash" to Regex("(?i)cash"),
            "check" to Regex("(?i)check|cheque")
        )

        paymentPatterns.forEach { (type, pattern) ->
            if (pattern.containsMatchIn(text)) {
                return type
            }
        }
        return null
    }

    private fun calculateConfidence(billEntity: BillEntity): Float {
        var score = 0f
        var totalFields = 4f

        if (!billEntity.merchantDisplayName.isNullOrBlank()) score += 1f
        if (!billEntity.amount.isNullOrBlank()) score += 1f
        if (!billEntity.dueDate.isNullOrBlank()) score += 1f
        if (!billEntity.paymentType.isNullOrBlank()) score += 1f

        return (score / totalFields) * 100f
    }
}