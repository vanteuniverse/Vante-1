package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlassCard
import kotlinx.coroutines.launch

@Composable
fun AiAgentsScreen(
    onRunAgentPrompt: suspend (String) -> Pair<String, String>,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var selectedAgent by remember { mutableStateOf("Bug Fixer Agent") }
    var inputCode by remember { mutableStateOf("") }
    var agentOutput by remember { mutableStateOf("") }
    var isRunning by remember { mutableStateOf(false) }

    val agents = listOf(
        Triple("Bug Fixer Agent", "Automatically detects and patches runtime errors, null pointer exceptions, and syntax bugs in large codebases.", Icons.Default.BugReport),
        Triple("Architecture Expert", "Refactors monolithic code into clean MVVM/Clean Architecture modules with robust dependency injection.", Icons.Default.Architecture),
        Triple("Test Generator Agent", "Writes comprehensive unit tests, Robolectric UI tests, and integration test suites for your app.", Icons.Default.PlaylistAddCheck),
        Triple("Code Optimizer", "Performs memory leak analysis, coroutine optimization, and performance tuning for big code.", Icons.Default.Speed),
        Triple("Security Auditor", "Scans for API key leaks, hardcoded credentials, and insecure network configurations.", Icons.Default.Security)
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 16.dp
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Vante Specialized AI Coding Agents",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Select a specialized AI expert agent to analyze your code, fix bugs, generate tests, and refactor big projects effortlessly.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        agents.forEach { (name, desc, icon) ->
            val isSelected = selectedAgent == name
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { selectedAgent = name },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Text(if (isSelected) "Selected" else "Select")
                        }
                    }
                    Text(text = desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 16.dp
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Run $selectedAgent",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = inputCode,
                    onValueChange = { inputCode = it },
                    placeholder = { Text("Paste your code or describe the coding task here...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    maxLines = 10
                )

                Button(
                    onClick = {
                        if (inputCode.isNotBlank() && !isRunning) {
                            isRunning = true
                            coroutineScope.launch {
                                try {
                                    val prompt = "Act as $selectedAgent for this code/task:\n\n$inputCode"
                                    val (result, model) = onRunAgentPrompt(prompt)
                                    agentOutput = "[$model]:\n\n$result"
                                } catch (e: Exception) {
                                    agentOutput = "Error: ${e.localizedMessage}"
                                } finally {
                                    isRunning = false
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isRunning) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("AI Agent Processing...")
                    } else {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Execute $selectedAgent")
                    }
                }

                if (agentOutput.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Agent Output", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = agentOutput,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}
