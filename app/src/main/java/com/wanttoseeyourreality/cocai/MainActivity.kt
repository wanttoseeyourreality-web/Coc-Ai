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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.wanttoseeyourreality.cocai.vision.LootTextRecognizer
import com.wanttoseeyourreality.cocai.vision.RecognizedLoot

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
    val context = LocalContext.current
    var screenshotUri by remember { mutableStateOf<Uri?>(null) }
    var townHallLevel by remember { mutableIntStateOf(19) }
    var analysisRequested by remember { mutableStateOf(false) }
    var ocrRunning by remember { mutableStateOf(false) }
    var ocrError by remember { mutableStateOf<String?>(null) }
    var lootResult by remember { mutableStateOf<RecognizedLoot?>(null) }
    var ocrLines by remember { mutableStateOf<List<String>>(emptyList()) }

    val lootRecognizer = remember { LootTextRecognizer() }
    DisposableEffect(lootRecognizer) {
        onDispose { lootRecognizer.close() }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        screenshotUri = uri
        analysisRequested = false
        lootResult = null
        ocrLines = emptyList()
        ocrError = null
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
                Text("Screenshot-based strategy assistant",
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
                Text("2. Select Town Hall level", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                TownHallSelector(townHallLevel) {
                    townHallLevel = it
                    analysisRequested = false
                }
                Text(
                    "Automatic TH detection is not enabled yet. Select the level manually for now.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }

        Button(
            onClick = { analysisRequested = true },
            enabled = screenshotUri != null,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Review screenshot") }

        if (analysisRequested) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Town Hall $townHallLevel selected", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("The Town Hall detection model is not installed yet. The selected level is manual.")
                }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("3. Read available loot", fontWeight = FontWeight.SemiBold)
                Text(
                    "On-device text recognition reads visible resource labels and numbers. " +
                        "Check the result before relying on it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = 10.dp)
                )
                OutlinedButton(
                    onClick = {
                        val selectedImage = screenshotUri ?: return@OutlinedButton
                        ocrRunning = true
                        ocrError = null
                        lootResult = null
                        lootRecognizer.recognize(context, selectedImage) { result ->
                            ocrRunning = false
                            result.onSuccess {
                                lootResult = it
                                ocrLines = it.sourceLines
                            }.onFailure {
                                ocrError = it.localizedMessage ?: "Could not read this image."
                            }
                        }
                    },
                    enabled = screenshotUri != null && !ocrRunning,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (ocrRunning) "Reading screenshot…" else "Read loot from screenshot")
                }

                lootResult?.let { loot ->
                    Spacer(Modifier.height(10.dp))
                    LootValueRow("Gold", loot.gold)
                    LootValueRow("Elixir", loot.elixir)
                    LootValueRow("Dark Elixir", loot.darkElixir)
                    Text(
                        "OCR is a first-pass reader. Values may be missing or incorrect.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    if (ocrLines.isNotEmpty()) {
                        Text(
                            "Recognized text: " + ocrLines.joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
                ocrError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 8.dp))
                }
            }
        }

        Spacer(Modifier.weight(1f))
        Text("Manual-in-control companion • No automated gameplay",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun LootValueRow(label: String, value: Long?) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label)
        Text(value?.toString() ?: "Not detected", fontWeight = FontWeight.SemiBold)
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
