package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CodeStudioScreen(
    codeOutput: String,
    onRunCode: (String, String) -> Unit
) {
    var fileName by remember { mutableStateOf("app.js") }
    var codeContent by remember {
        mutableStateOf(
            "// Nexus Environment Script\nconst http = require('http');\n\nconsole.log('Nexus Linux Sandbox initialized');\n"
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Code Studio",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Edit and execute Node.js, Python, and web scripts.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }

                Button(
                    onClick = { onRunCode(fileName, codeContent) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853))
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Run")
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = fileName == "app.js",
                    onClick = {
                        fileName = "app.js"
                        codeContent = "// Node.js script\nconsole.log('Hello from Node.js in Debian!');"
                    },
                    label = { Text("app.js (Node)") }
                )
                FilterChip(
                    selected = fileName == "main.py",
                    onClick = {
                        fileName = "main.py"
                        codeContent = "# Python script\nimport sys\nprint('Python version:', sys.version)"
                    },
                    label = { Text("main.py (Python)") }
                )
            }
        }

        item {
            OutlinedTextField(
                value = codeContent,
                onValueChange = { codeContent = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                textStyle = LocalTextStyle.current.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp
                ),
                shape = RoundedCornerShape(12.dp)
            )
        }

        item {
            Text(
                text = "Execution Output Console",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1E1E1E))
                    .padding(16.dp)
            ) {
                Text(
                    text = codeOutput,
                    color = Color(0xFF00E676),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 13.sp
                )
            }
        }
    }
}
