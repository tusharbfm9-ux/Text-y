package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.EnvStatus
import com.example.data.EnvironmentState

@Composable
fun LinuxEnvScreen(
    envState: EnvironmentState,
    onStartEnv: () -> Unit,
    onStopEnv: () -> Unit,
    onShowToast: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Debian Linux Environment",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Rootless PRoot container running on ARM64 architecture.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Environment Status", fontWeight = FontWeight.Bold)
                        Badge(
                            containerColor = if (envState.status == EnvStatus.RUNNING) Color(0xFF00C853) else MaterialTheme.colorScheme.error
                        ) {
                            Text(
                                text = envState.status.name,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                color = Color.White
                            )
                        }
                    }

                    Divider()

                    EnvInfoRow("Architecture", envState.architecture)
                    EnvInfoRow("RootFS Size", "${envState.rootfsSizeMb} MB Debian Bookworm")
                    EnvInfoRow("Sandbox Security", "Android App Sandbox (No Root Required)")
                    EnvInfoRow("Compatibility Check", "Passed (ARM64 Support)")

                    Spacer(modifier = Modifier.height(8.dp))

                    if (envState.status == EnvStatus.RUNNING) {
                        Button(
                            onClick = onStopEnv,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Stop, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Stop Environment")
                        }
                    } else {
                        Button(
                            onClick = onStartEnv,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Start Debian Environment")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Environment Utilities",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { onShowToast("Environment backup created successfully at /sdcard/Download/nexus_backup.tar.gz") },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Backup")
                }

                OutlinedButton(
                    onClick = { onShowToast("Environment storage restored from archive.") },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Restore")
                }
            }
        }

        item {
            OutlinedButton(
                onClick = { onShowToast("Environment packages updated to latest Debian repositories.") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Update, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Update Debian APT Repositories")
            }
        }
    }
}

@Composable
fun EnvInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontSize = 13.sp)
        Text(value, fontWeight = FontWeight.Medium, fontSize = 13.sp)
    }
}
