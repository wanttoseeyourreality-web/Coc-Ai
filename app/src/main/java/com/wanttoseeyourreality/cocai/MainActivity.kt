package com.wanttoseeyourreality.cocai

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

private enum class DetectionMode { AUTOMATIC, MANUAL }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) { CompanionHome() }
            }
        }
    }
}

@Composable
private fun CompanionHome() {
    var screenshotUri by remember { mutableStateOf<Uri?>(null) }
    var townHallLevel by remember { mutableIntStateOf(19) }
    var detectionMode by remember { mutableStateOf(DetectionMode.AUTOMATIC) }
    var reviewRequested by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        screenshotUri = uri
        reviewRequested = false
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Security, contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp))
            Column(Modifier.padding(start = 12.dp)) {
                Text("CoC AI Companion", style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold)
                Text("Universal Town Hall 1–19 assistant",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("1. Choose a base screenshot", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                if (screenshotUri == null) {
                    Box(
                        Modifier.fillMaxWidth().height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Image, contentDescription = null)
                            Text("No screenshot selected")
                        }
                    }
                } else {
                    AsyncImage(
                        model = screenshotUri,
                        contentDescription = "Selected Clash of Clans screenshot",
                        modifier = Modifier.fillMaxWidth().height(220.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Fit
                    )
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = { imagePicker.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.Image, contentDescription = null)
                    Text(if (screenshotUri == null) " Select screenshot" else " Change screenshot")
                }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("2. Town Hall detection", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = detectionMode == DetectionMode.AUTOMATIC,
                        onClick = {
                            detectionMode = DetectionMode.AUTOMATIC
                            reviewRequested = false
                        },
                        label = { Text("Automatic") }
                    )
                    FilterChip(
                        selected = detectionMode == DetectionMode.MANUAL,
                        onClick = {
                            detectionMode = DetectionMode.MANUAL
                            reviewRequested = false
                        },
                        label = { Text("Manual override") }
                    )
                }

                if (detectionMode == DetectionMode.MANUAL) {
                    Spacer(Modifier.height(8.dp))
                    TownHallSelector(townHallLevel) {
                        townHallLevel = it
                        reviewRequested = false
                    }
                    Text(
                        "Choose any level from TH1 to TH19.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                } else {
                    Text(
                        "Automatic mode is selected. The screenshot detector model is not integrated yet; " +
                            "until it is available, use Manual override to set the correct Town Hall.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Button(
            onClick = { reviewRequested = true },
            enabled = screenshotUri != null,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Review screenshot") }

        if (reviewRequested) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        if (detectionMode == DetectionMode.AUTOMATIC)
                            "Automatic detection is not connected"
                        else "Screenshot ready for review",
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (detectionMode == DetectionMode.AUTOMATIC)
                            "Your image was selected successfully, but no TH level has been guessed. " +
                                "Switch to Manual override and select TH1–TH19. We will connect a validated " +
                                "on-device detector before enabling automatic results."
                        else
                            "Screenshot selected. Manual Town Hall: TH$townHallLevel. " +
                                "Detailed building recognition and base assessment are the next AI milestone."
                    )
                }
            }
        }

        Spacer(Modifier.weight(1f))
        Text("Local-first • Player-controlled • No automated gameplay",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TownHallSelector(selectedLevel: Int, onLevelSelected: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = "Town Hall $selectedLevel",
            onValueChange = {},
            readOnly = true,
            label = { Text("Manual Town Hall selection") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            (1..19).forEach { level ->
                DropdownMenuItem(
                    text = { Text("Town Hall $level") },
                    onClick = {
                        onLevelSelected(level)
                        expanded = false
                    }
                )
            }
        }
    }
}
