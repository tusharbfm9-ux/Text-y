package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NexusViewModel : ViewModel() {

    private val _envState = MutableStateFlow(EnvironmentState())
    val envState: StateFlow<EnvironmentState> = _envState.asStateFlow()

    private val _packages = MutableStateFlow(
        listOf(
            PackageItem("nodejs", "Node.js", "v20.11.0", "JavaScript runtime built on Chrome's V8 engine", "Runtime", true, false, 1f, "v20.11.0"),
            PackageItem("python", "Python", "v3.11.4", "High-level programming language for general-purpose programming", "Language", true, false, 1f, "Python 3.11.4"),
            PackageItem("ffmpeg", "FFmpeg", "v6.0-debian", "Complete, cross-platform solution to record, convert and stream audio and video", "Media", false, false, 0f, null),
            PackageItem("git", "Git", "v2.40.1", "Fast, scalable, distributed revision control system", "DevOps", true, false, 1f, "git version 2.40.1"),
            PackageItem("php", "PHP", "v8.2.7", "Popular general-purpose scripting language especially suited to web development", "Web", false, false, 0f, null),
            PackageItem("sqlite", "SQLite", "v3.42.0", "C-library that provides a lightweight disk-based database", "Database", true, false, 1f, "3.42.0")
        )
    )
    val packages: StateFlow<List<PackageItem>> = _packages.asStateFlow()

    private val _servers = MutableStateFlow(
        listOf(
            ServerItem("srv1", "Node Express Dev Server", 3000, true, "14m", listOf("[INFO] Server listening on port 3000", "[READY] Express app initialized successfully")),
            ServerItem("srv2", "Python HTTP Server", 8000, false, "0m", listOf("[STOPPED] Server inactive")),
            ServerItem("srv3", "PHP Built-in Server", 8080, false, "0m", listOf("[STOPPED] Server inactive"))
        )
    )
    val servers: StateFlow<List<ServerItem>> = _servers.asStateFlow()

    private val _files = MutableStateFlow(
        listOf(
            FileItem("workspace", "/home/nexus/workspace", true, "4 items", "Today, 08:20"),
            FileItem("scripts", "/home/nexus/scripts", true, "2 items", "Yesterday"),
            FileItem("app.js", "/home/nexus/workspace/app.js", false, "1.2 KB", "Today, 08:15"),
            FileItem("main.py", "/home/nexus/workspace/main.py", false, "840 B", "Yesterday")
        )
    )
    val files: StateFlow<List<FileItem>> = _files.asStateFlow()

    private val _codeOutput = MutableStateFlow("Welcome to Nexus Code Studio.\nClick 'Run Script' to execute current file in Debian sandbox.")
    val codeOutput: StateFlow<String> = _codeOutput.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _language = MutableStateFlow("English")
    val language: StateFlow<String> = _language.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun toggleTheme() {
        _isDarkTheme.update { !it }
    }

    fun setLanguage(lang: String) {
        _language.value = lang
        showToast("Language changed to $lang")
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
        viewModelScope.launch {
            delay(3000)
            if (_toastMessage.value == msg) {
                _toastMessage.value = null
            }
        }
    }

    fun startEnvironment() {
        if (_envState.value.status == EnvStatus.RUNNING) return
        _envState.update { it.copy(status = EnvStatus.STARTING) }
        showToast("Initializing Debian PRoot environment...")
        viewModelScope.launch {
            delay(1500)
            _envState.update { it.copy(status = EnvStatus.RUNNING, uptimeSeconds = 1) }
            showToast("Debian environment started successfully!")
            startUptimeCounter()
        }
    }

    fun stopEnvironment() {
        _envState.update { it.copy(status = EnvStatus.STOPPED, uptimeSeconds = 0) }
        showToast("Debian environment stopped.")
    }

    private fun startUptimeCounter() {
        viewModelScope.launch {
            while (_envState.value.status == EnvStatus.RUNNING) {
                delay(1000)
                _envState.update { it.copy(uptimeSeconds = it.uptimeSeconds + 1) }
            }
        }
    }

    fun installPackage(packageId: String) {
        _packages.update { list ->
            list.map { pkg ->
                if (pkg.id == packageId) pkg.copy(isInstalling = true, installProgress = 0f) else pkg
            }
        }
        showToast("Installing package...")

        viewModelScope.launch {
            for (i in 1..10) {
                delay(200)
                val progress = i / 10f
                _packages.update { list ->
                    list.map { pkg ->
                        if (pkg.id == packageId) pkg.copy(installProgress = progress) else pkg
                    }
                }
            }
            _packages.update { list ->
                list.map { pkg ->
                    if (pkg.id == packageId) {
                        pkg.copy(
                            isInstalling = false,
                            isInstalled = true,
                            installProgress = 1f,
                            verifiedVersion = "${pkg.name} verified & active"
                        )
                    } else pkg
                }
            }
            showToast("Package installed & verified successfully!")
        }
    }

    fun uninstallPackage(packageId: String) {
        _packages.update { list ->
            list.map { pkg ->
                if (pkg.id == packageId) {
                    pkg.copy(isInstalled = false, isInstalling = false, installProgress = 0f, verifiedVersion = null)
                } else pkg
            }
        }
        showToast("Package uninstalled successfully.")
    }

    fun toggleServer(serverId: String) {
        _servers.update { list ->
            list.map { srv ->
                if (srv.id == serverId) {
                    val newState = !srv.isRunning
                    val newLogs = if (newState) {
                        srv.logs + "[INFO] Service started on port ${srv.port}"
                    } else {
                        srv.logs + "[INFO] Service stopped."
                    }
                    srv.copy(isRunning = newState, uptime = if (newState) "1m" else "0m", logs = newLogs)
                } else srv
            }
        }
    }

    fun runCode(scriptName: String, code: String) {
        _codeOutput.value = "Executing '$scriptName' in Debian sandbox...\n"
        viewModelScope.launch {
            delay(800)
            val result = if (scriptName.endsWith(".js")) {
                "Node.js v20.11.0 Execution Output:\n> ${code.take(40)}...\n[OK] Script executed successfully with exit code 0."
            } else if (scriptName.endsWith(".py")) {
                "Python 3.11.4 Execution Output:\n> ${code.take(40)}...\n[OK] Script executed successfully with exit code 0."
            } else {
                "Sandbox Output:\nProcessed successfully."
            }
            _codeOutput.value = result
            showToast("Script execution completed!")
        }
    }

    fun addNewFile(name: String, isFolder: Boolean) {
        val newItem = FileItem(
            name = name,
            path = "/home/nexus/workspace/$name",
            isDirectory = isFolder,
            size = if (isFolder) "0 items" else "120 B",
            lastModified = "Just now"
        )
        _files.update { it + newItem }
        showToast("Created ${if (isFolder) "folder" else "file"}: $name")
    }
}
