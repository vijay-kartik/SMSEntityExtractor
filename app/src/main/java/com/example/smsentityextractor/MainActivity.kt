package com.example.smsentityextractor

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.smsentityextractor.presentation.ui.screen.SMSEntityExtractorScreen
import com.example.smsentityextractor.ui.theme.SMSEntityExtractorTheme
import com.mcpserver.android.EmbeddedMcpServer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        EmbeddedMcpServer.start()
        val serverUrl = EmbeddedMcpServer.getServerUrl()
        Log.i("MainActivity", "server listening on: $serverUrl")
        // Show available tools info
        val tools = EmbeddedMcpServer.getAvailableTools()
        val toolsInfo = tools.joinToString("\n") {
            "• ${it.name}: ${it.description}"
        }
        Log.i("MainActivity", "available tools:$toolsInfo")

        setContent {
            SMSEntityExtractorTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SMSEntityExtractorScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}