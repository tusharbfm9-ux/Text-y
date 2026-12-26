package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.viewmodel.GeminiChatViewModel
import com.example.viewmodel.NexusViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    object LinuxEnv : Screen("linux", "Linux Env", Icons.Default.Terminal)
    object Packages : Screen("packages", "Packages", Icons.Default.Extension)
    object Chat : Screen("chat", "AI Chat", Icons.Default.SmartToy)
    object Video : Screen("video", "Video Studio", Icons.Default.Movie)
    object Files : Screen("files", "Files", Icons.Default.Folder)
    object Servers : Screen("servers", "Servers", Icons.Default.Storage)
    object Code : Screen("code", "Code Studio", Icons.Default.Code)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: NexusViewModel, chatViewModel: GeminiChatViewModel) {
    var currentRoute by remember { mutableStateOf<String>("dashboard") }

    val envState by viewModel.envState.collectAsState()
    val packages by viewModel.packages.collectAsState()
    val servers by viewModel.servers.collectAsState()
    val files by viewModel.files.collectAsState()
    val codeOutput by viewModel.codeOutput.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val currentLang by viewModel.language.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            snackbarHostState.showSnackbar(it)
        }
    }

    val screens = listOf(
        Screen.Dashboard,
        Screen.LinuxEnv,
        Screen.Packages,
        Screen.Chat,
        Screen.Video,
        Screen.Files,
        Screen.Servers,
        Screen.Code,
        Screen.Settings
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = "Nexus Environment") },
                actions = {
                    IconButton(onClick = { viewModel.toggleTheme() }) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Theme"
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                screens.take(5).forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title, fontSize = 10.sp) },
                        selected = currentRoute == screen.route,
                        onClick = { currentRoute = screen.route }
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (currentRoute) {
                "dashboard" -> DashboardScreen(
                    envState = envState,
                    onStartEnv = { viewModel.startEnvironment() },
                    onStopEnv = { viewModel.stopEnvironment() },
                    onNavigate = { currentRoute = it }
                )
                "linux" -> LinuxEnvScreen(
                    envState = envState,
                    onStartEnv = { viewModel.startEnvironment() },
                    onStopEnv = { viewModel.stopEnvironment() },
                    onShowToast = { viewModel.showToast(it) }
                )
                "packages" -> PackageStoreScreen(
                    packages = packages,
                    onInstall = { viewModel.installPackage(it) },
                    onUninstall = { viewModel.uninstallPackage(it) }
                )
                "chat" -> GeminiChatScreen(
                    viewModel = chatViewModel,
                    onNavigate = { currentRoute = it }
                )
                "video" -> VideoStudioScreen(viewModel = viewModel)
                "files" -> FileManagerScreen(
                    files = files,
                    onCreateFile = { name, isFolder -> viewModel.addNewFile(name, isFolder) }
                )
                "servers" -> ServerManagerScreen(
                    servers = servers,
                    onToggleServer = { viewModel.toggleServer(it) }
                )
                "code" -> CodeStudioScreen(
                    codeOutput = codeOutput,
                    onRunCode = { name, code -> viewModel.runCode(name, code) }
                )
                "settings" -> SettingsScreen(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { viewModel.toggleTheme() },
                    currentLanguage = currentLang,
                    onSelectLanguage = { viewModel.setLanguage(it) }
                )
            }
        }
    }
}
