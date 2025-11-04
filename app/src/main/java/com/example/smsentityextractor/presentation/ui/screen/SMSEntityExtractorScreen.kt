package com.example.smsentityextractor.presentation.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.smsentityextractor.domain.model.ExtractionResult
import com.example.smsentityextractor.presentation.ui.components.EntityResultCard
import com.example.smsentityextractor.presentation.viewmodel.SMSEntityExtractorViewModel

@Composable
fun SMSEntityExtractorScreen(
    viewModel: SMSEntityExtractorViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "SMS Entity Extractor",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        
        Text(
            text = "Enter SMS text to extract bill-related information",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        
        OutlinedTextField(
            value = uiState.senderName,
            onValueChange = viewModel::onSenderNameChanged,
            label = { Text("Sender Name*") },
            placeholder = { Text("Enter the sender's name") },
            modifier = Modifier
                .fillMaxWidth(),
            singleLine = true,
            supportingText = {
                Text("Required")
            }
        )

        OutlinedTextField(
            value = uiState.smsText,
            onValueChange = viewModel::onSmsTextChanged,
            label = { Text("SMS Text") },
            placeholder = { Text("Enter your SMS message here...") },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            maxLines = 5,
            supportingText = {
                Text("Paste the SMS text containing bill information")
            }
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = viewModel::extractEntities,
                enabled = uiState.smsText.isNotBlank() && uiState.senderName.isNotBlank() && uiState.extractionResult !is ExtractionResult.Loading,
                modifier = Modifier.weight(1f)
            ) {
                Text("Extract Entities")
            }
            
            OutlinedButton(
                onClick = viewModel::clearResults,
                modifier = Modifier.weight(1f)
            ) {
                Text("Clear")
            }
        }
        
        when (val result = uiState.extractionResult) {
            is ExtractionResult.Loading -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Extracting entities...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            
            is ExtractionResult.Success -> {
                EntityResultCard(extractedEntities = result.entities)
            }
            
            is ExtractionResult.Error -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "Error",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = result.exception.message ?: "Unknown error occurred",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
            
            ExtractionResult.Initial -> {
                // Show nothing initially
            }
        }

        if(uiState.fullEntityString.isNotEmpty()) {
            Text(uiState.fullEntityString)
        }
    }
}