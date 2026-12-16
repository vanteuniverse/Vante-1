package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlassCard
import kotlinx.coroutines.launch

data class UiChatMessage(val id: String, val role: String, val content: String, val modelUsed: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    currentModel: String,
    onModelChange: (String) -> Unit,
    onSendMessage: suspend (String) -> Pair<String, String>,
    modifier: Modifier = Modifier
) {
    var inputMessage by remember { mutableStateOf("") }
    var selectedModel by remember { mutableStateOf(currentModel) }
    var isGenerating by remember { mutableStateOf(false) }
    var failoverStatus by remember { mutableStateOf<String?>(null) }
    
    val messages = remember {
        mutableStateListOf(
            UiChatMessage(
                id = "1",
                role = "model",
                content = "Hello! I am **Vante AI Code**, your unified multi-model assistant powered by Gemini, ChatGPT, and Claude. How can I help you build or edit your project today?",
                modelUsed = "Gemini 4 (Hydrogen)"
            )
        )
    }

    val coroutineScope = rememberCoroutineScope()
    var showModelDropdown by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Model Selector & Failover Header
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 16.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Active AI Engine",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = selectedModel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Box {
                    Button(
                        onClick = { showModelDropdown = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = "Switch Model")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Switch")
                    }

                    DropdownMenu(
                        expanded = showModelDropdown,
                        onDismissRequest = { showModelDropdown = false }
                    ) {
                        listOf("Gemini 4 (Hydrogen)", "ChatGPT-4o", "Claude 3.5 Sonnet", "Gemini 3.5 Flash-Lite").forEach { model ->
                            DropdownMenuItem(
                                text = { Text(model) },
                                onClick = {
                                    selectedModel = model
                                    onModelChange(model)
                                    showModelDropdown = false
                                }
                            )
                        }
                    }
                }
            }
        }

        if (failoverStatus != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onTertiaryContainer)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = failoverStatus!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Chat Messages List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages) { msg ->
                val isUser = msg.role == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    GlassCard(
                        modifier = Modifier.widthIn(max = 320.dp),
                        cornerRadius = 16.dp,
                        borderColor = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isUser) "You" else msg.modelUsed,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = msg.content,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
            if (isGenerating) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        GlassCard(modifier = Modifier.padding(8.dp)) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Vante AI thinking & auto-failover active...", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Input Bar
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { /* Attach file or ZIP */ }) {
                    Icon(Icons.Default.AttachFile, contentDescription = "Attach File", tint = MaterialTheme.colorScheme.primary)
                }

                OutlinedTextField(
                    value = inputMessage,
                    onValueChange = { inputMessage = it },
                    placeholder = { Text("Ask Vante AI code or prompt...") },
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    )
                )

                IconButton(
                    onClick = {
                        if (inputMessage.isNotBlank() && !isGenerating) {
                            val prompt = inputMessage
                            inputMessage = ""
                            messages.add(
                                UiChatMessage(
                                    id = System.currentTimeMillis().toString(),
                                    role = "user",
                                    content = prompt,
                                    modelUsed = selectedModel
                                )
                            )
                            isGenerating = true
                            failoverStatus = null

                            coroutineScope.launch {
                                try {
                                    val (response, usedModel) = onSendMessage(prompt)
                                    messages.add(
                                        UiChatMessage(
                                            id = (System.currentTimeMillis() + 1).toString(),
                                            role = "model",
                                            content = response,
                                            modelUsed = usedModel
                                        )
                                    )
                                    if (usedModel != selectedModel) {
                                        failoverStatus = "Auto-failover triggered: Switched from $selectedModel to $usedModel due to rate limits or credits."
                                    }
                                } catch (e: Exception) {
                                    messages.add(
                                        UiChatMessage(
                                            id = (System.currentTimeMillis() + 1).toString(),
                                            role = "model",
                                            content = "Error: ${e.localizedMessage ?: "Unknown error"}",
                                            modelUsed = selectedModel
                                        )
                                    )
                                } finally {
                                    isGenerating = false
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(50))
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }
    }
}
