package com.ncview.cncplasmapro

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PlasmaProScreen { uri ->
                contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
            }
        }
    }
}

data class NcReport(
    val minX: Double?, val maxX: Double?, val minY: Double?, val maxY: Double?,
    val minZ: Double?, val maxZ: Double?, val moves: Int
) {
    val width get() = if (minX != null && maxX != null) maxX - minX else null
    val height get() = if (minY != null && maxY != null) maxY - minY else null
}

private fun parseNc(text: String): NcReport {
    val xs = mutableListOf<Double>()
    val ys = mutableListOf<Double>()
    val zs = mutableListOf<Double>()
    val coord = Regex("([XYZ])\\s*(-?(?:\\d+(?:\\.\\d*)?|\\.\\d+))", RegexOption.IGNORE_CASE)
    val motion = Regex("\\b(G0?0|G0?1|G0?2|G0?3)\\b", RegexOption.IGNORE_CASE)
    var moves = 0
    text.lineSequence().forEach { line ->
        val clean = line.substringBefore(';').substringBefore('(')
        if (motion.containsMatchIn(clean)) moves++
        coord.findAll(clean).forEach { m ->
            val v = m.groupValues[2].toDoubleOrNull() ?: return@forEach
            when (m.groupValues[1].uppercase(Locale.US)) {
                "X" -> xs.add(v); "Y" -> ys.add(v); "Z" -> zs.add(v)
            }
        }
    }
    return NcReport(xs.minOrNull(), xs.maxOrNull(), ys.minOrNull(), ys.maxOrNull(),
        zs.minOrNull(), zs.maxOrNull(), moves)
}

@Composable
private fun PlasmaProScreen(readFile: (Uri) -> String) {
    var ncText by remember { mutableStateOf("") }
    var fileName by remember { mutableStateOf("No file selected / कोई फाइल नहीं") }
    var error by remember { mutableStateOf("") }
    val report = remember(ncText) { parseNc(ncText) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) runCatching {
            ncText = readFile(uri)
            fileName = uri.lastPathSegment ?: "NC file"
            error = ""
        }.onFailure { error = "File could not be opened / फाइल नहीं खुली: ${it.message}" }
    }
    MaterialTheme {
        Surface(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("CNC PLASMA PRO", style = MaterialTheme.typography.headlineMedium)
                Text("NC File Maker & Viewer • Hindi + English")
                Button(onClick = { picker.launch(arrayOf("*/*")) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Open NC File / NC फाइल खोलें")
                }
                Text(fileName, style = MaterialTheme.typography.bodySmall)
                if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Measurements (MM) / माप (मिलीमीटर)", style = MaterialTheme.typography.titleMedium)
                        Metric("X range / चौड़ाई", report.width)
                        Metric("Y range / ऊंचाई", report.height)
                        Metric("X min – max", report.minX, report.maxX)
                        Metric("Y min – max", report.minY, report.maxY)
                        Metric("Z min – max", report.minZ, report.maxZ)
                        Text("Motion blocks / मूवमेंट ब्लॉक: ${report.moves}")
                        Text("Note: This first version reports programmed coordinate extents. Arc extrema, offsets and machine-specific settings are not yet included.",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text("NC Code Preview / NC कोड", style = MaterialTheme.typography.titleMedium)
                Card(Modifier.fillMaxWidth()) {
                    Text(if (ncText.isBlank()) "Open an .nc / .tap / .txt file to preview its code."
                    else ncText.take(12000), Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                }
                Text("Version 0.1 • Basic NC viewer", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun Metric(label: String, value: Double?) {
    Text("$label: ${value?.let { String.format(Locale.US, "%.3f mm", it) } ?: "—"}")
}
@Composable
private fun Metric(label: String, min: Double?, max: Double?) {
    val value = if (min != null && max != null)
        "${String.format(Locale.US, "%.3f", min)} – ${String.format(Locale.US, "%.3f", max)} mm" else "—"
    Text("$label: $value")
}
