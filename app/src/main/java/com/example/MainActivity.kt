package com.example

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.data.repository.AiManager
import com.example.ui.screens.*
import com.example.ui.theme.VanteTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TAG = "MainActivity"

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        val app = if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        } else {
            FirebaseApp.getInstance()
        }
        if (app != null) {
            val firebaseAppCheck = FirebaseAppCheck.getInstance(app)
            val sp: SharedPreferences = context.getSharedPreferences("app_check_debug", Context.MODE_PRIVATE)
            var debugToken = sp.getString("debug_token", null)
            if (debugToken == null) {
                debugToken = java.util.UUID.randomUUID().toString()
                sp.edit().putString("debug_token", debugToken).commit()
            }
            Log.d(TAG, "Configuring App Check with token: $debugToken")
            firebaseAppCheck.installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize App Check", e)
    }
}

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Chat : Screen("chat", "AI Chat", Icons.Default.Chat)
    object Workspace : Screen("workspace", "Workspace", Icons.Default.Code)
    object Agents : Screen("agents", "AI Agents", Icons.Default.SmartToy)
    object AiHub : Screen("ai_hub", "AI Hub", Icons.Default.Psychology)
    object Settings : Screen("settings", "Theme", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {
    private val aiManager = AiManager()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            var isDarkMode by remember { mutableStateOf(true) }
            var backgroundUri by remember { mutableStateOf<Uri?>(null) }
            var currentModel by remember { mutableStateOf("Gemini 4 (Hydrogen)") }
            var openAiKey by remember { mutableStateOf("") }
            var claudeKey by remember { mutableStateOf("") }
            var currentScreen by remember { mutableStateOf<Screen>(Screen.Chat) }

            VanteTheme(darkTheme = isDarkMode) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (backgroundUri != null) {
                        AsyncImage(
                            model = backgroundUri,
                            contentDescription = "Background Wallpaper",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            alpha = 0.5f
                        )
                    }

                    Scaffold(
                        containerColor = if (backgroundUri != null) androidx.compose.ui.graphics.Color.Transparent else MaterialTheme.colorScheme.background,
                        bottomBar = {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                            ) {
                                val screens = listOf(Screen.Chat, Screen.Workspace, Screen.Agents, Screen.AiHub, Screen.Settings)
                                screens.forEach { screen ->
                                    NavigationBarItem(
                                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                                        label = { Text(screen.title) },
                                        selected = currentScreen == screen,
                                        onClick = { currentScreen = screen }
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        val modifier = Modifier.padding(innerPadding)
                        when (currentScreen) {
                            is Screen.Chat -> ChatScreen(
                                currentModel = currentModel,
                                onModelChange = { currentModel = it },
                                onSendMessage = { prompt ->
                                    withContext(Dispatchers.IO) {
                                        aiManager.generateWithFailover(
                                            prompt = prompt,
                                            preferredModel = currentModel,
                                            openAiKey = openAiKey,
                                            claudeKey = claudeKey
                                        )
                                    }
                                },
                                modifier = modifier
                            )
                            is Screen.Workspace -> WorkspaceScreen(modifier = modifier)
                            is Screen.Agents -> AiAgentsScreen(
                                onRunAgentPrompt = { prompt ->
                                    withContext(Dispatchers.IO) {
                                        aiManager.generateWithFailover(
                                            prompt = prompt,
                                            preferredModel = currentModel,
                                            openAiKey = openAiKey,
                                            claudeKey = claudeKey
                                        )
                                    }
                                },
                                modifier = modifier
                            )
                            is Screen.AiHub -> AiHubScreen(modifier = modifier)
                            is Screen.Settings -> ThemeSettingsScreen(
                                isDarkMode = isDarkMode,
                                onDarkModeChanged = { isDarkMode = it },
                                backgroundUri = backgroundUri,
                                onBackgroundChanged = { backgroundUri = it },
                                openAiKey = openAiKey,
                                onOpenAiKeyChanged = { openAiKey = it },
                                claudeKey = claudeKey,
                                onClaudeKeyChanged = { claudeKey = it },
                                modifier = modifier
                            )
                        }
                    }
                }
            }
        }
    }
}
