package com.example.data

data class EnvironmentState(
    val status: EnvStatus = EnvStatus.STOPPED,
    val uptimeSeconds: Long = 0,
    val architecture: String = "aarch64 (ARM64)",
    val rootfsSizeMb: Int = 185,
    val memoryUsageMb: Int = 42,
    val isCompatible: Boolean = true
)

enum class EnvStatus {
    STOPPED, STARTING, RUNNING, RESTARTING
}

data class PackageItem(
    val id: String,
    val name: String,
    val version: String,
    val description: String,
    val category: String,
    val isInstalled: Boolean = false,
    val isInstalling: Boolean = false,
    val installProgress: Float = 0f,
    val verifiedVersion: String? = null
)

data class ServerItem(
    val id: String,
    val name: String,
    val port: Int,
    val isRunning: Boolean = false,
    val uptime: String = "0m",
    val logs: List<String> = emptyList()
)

data class FileItem(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val size: String,
    val lastModified: String
)

data class ProjectItem(
    val id: String,
    val name: String,
    val type: String,
    val path: String,
    val lastEdited: String
)
