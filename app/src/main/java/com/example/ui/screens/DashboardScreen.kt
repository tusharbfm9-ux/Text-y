package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EnvStatus
import com.example.data.EnvironmentState

@Composable
fun DashboardScreen(
    envState: EnvironmentState,
    onStartEnv: () -> Unit,
    onStopEnv: () -> Unit,
    onNavigate: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Hero Environment Status Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.secondaryContainer
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(
                                    imageIconsForEnv(envState.status),
                                    contentDescription = null,
                                    tint = if (envState.status == EnvStatus.RUNNING) Color(0xFF00C853) else MaterialTheme.colorScheme.error
                                )
                                Text(
                                    text = "Debian Linux (ARM64)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Badge(
                                containerColor = if (envState.status == EnvStatus.RUNNING) Color(0xFF00C853) else MaterialTheme.colorScheme.error
                            ) {
                                Text(
                                    text = envState.status.name,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = if (envState.status == EnvStatus.RUNNING)
                                "Environment active • Uptime: ${envState.uptimeSeconds}s • RAM: ${envState.memoryUsageMb} MB"
                            else
                                "Environment is currently stopped. Rootless PRoot sandbox ready.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (envState.status == EnvStatus.RUNNING) {
                                Button(
                                    onClick = onStopEnv,
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Stop")
                                }
                            } else {
                                Button(
                                    onClick = onStartEnv,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Start")
                                }
                            }

                            OutlinedButton(
                                onClick = { onNavigate("linux") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Manager")
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Quick Workstation Access",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    title = "Package Store",
                    subtitle = "Node.js, Python...",
                    icon = Icons.Default.Extension,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("packages") }
                )
                QuickActionCard(
                    title = "Server Manager",
                    subtitle = "HTTP & Dev Servers",
                    icon = Icons.Default.Storage,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("servers") }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    title = "File Manager",
                    subtitle = "Debian Storage",
                    icon = Icons.Default.Folder,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("files") }
                )
                QuickActionCard(
                    title = "Code Studio",
                    subtitle = "Script Editor",
                    icon = Icons.Default.Code,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate("code") }
                )
            }
        }
    }
}

@Composable
fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(text = subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
fun imageIconsForEnv(status: EnvStatus) = when (status) {
    EnvStatus.RUNNING -> Icons.Default.CheckCircle
    EnvStatus.STARTING -> Icons.Default.Sync
    else -> Icons.Default.Warning
}
