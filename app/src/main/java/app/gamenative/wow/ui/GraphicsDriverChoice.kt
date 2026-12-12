package app.gamenative.wow.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.gamenative.wow.GraphicsDrivers
import app.gamenative.wow.ui.components.FwButton
import app.gamenative.wow.ui.components.FwButtonKind
import app.gamenative.wow.ui.components.FwRow
import app.gamenative.wow.ui.theme.Fw
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val HOW =
    "The Vulkan driver the game runs on, for every profile. Automatic picks the one that works best on this device. " +
        "If the game won't start or looks wrong after a change, go back to Automatic. Changes apply the next time you press Play."

/** Settings, App: the device profile's graphics driver, another built-in one, or an added adrenotools zip (from upstream). */
@Composable
internal fun GraphicsDriverChoice(launcher: LauncherController, setHint: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var drivers by remember { mutableStateOf(GraphicsDrivers.list(context)) }
    var current by remember { mutableStateOf(GraphicsDrivers.chosen(context)) }
    var message by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val (result, name) = withContext(Dispatchers.IO) {
                runCatching { context.contentResolver.openInputStream(uri) }.getOrNull()
                    ?.let { GraphicsDrivers.import(context, it) } ?: (GraphicsDrivers.ImportResult.FAILED to null)
            }
            message = when (result) {
                GraphicsDrivers.ImportResult.OK -> null
                GraphicsDrivers.ImportResult.NOT_A_DRIVER -> "That file isn't a driver: it needs to be an adrenotools driver zip with a meta.json inside."
                GraphicsDrivers.ImportResult.NAME_TAKEN -> "A built-in driver is already called ${name.orEmpty()}. Change the name in the zip's meta.json and add it again."
                GraphicsDrivers.ImportResult.TOO_LARGE -> "That zip is too large to be a driver."
                GraphicsDrivers.ImportResult.FAILED -> "Couldn't read that file. Try copying it to your device first."
            }
            drivers = GraphicsDrivers.list(context)
            if (result == GraphicsDrivers.ImportResult.OK && name != null) {
                GraphicsDrivers.choose(context, name)
                current = name
            }
        }
    }
    Text("Graphics driver", style = Fw.Text, modifier = Modifier.padding(top = 8.dp))
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FwRow(
            selected = current == null,
            onClick = {
                GraphicsDrivers.choose(context, null)
                current = null
            },
            modifier = Modifier.hint(HOW, setHint),
        ) {
            Text("Automatic, for this device", style = Fw.Text, modifier = Modifier.weight(1f))
            Text(launcher.gpu.driver, style = Fw.Data.copy(color = Fw.Ash))
            if (current == null) Text("Selected", style = Fw.Data.copy(color = Fw.Brass))
        }
        drivers.forEach { d ->
            FwRow(
                selected = d.name == current,
                onClick = {
                    GraphicsDrivers.choose(context, d.name)
                    current = d.name
                },
                modifier = Modifier.hint(HOW, setHint),
            ) {
                Text(if (d.name == GraphicsDrivers.SYSTEM) "This device's own driver" else d.name, style = Fw.Text, modifier = Modifier.weight(1f))
                if (d.version.isNotEmpty()) Text(d.version, style = Fw.Data.copy(color = Fw.Ash))
                if (d.name == current) Text("Selected", style = Fw.Data.copy(color = Fw.Brass))
            }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        FwButton(
            "Add a driver (.zip)",
            { picker.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) },
            modifier = Modifier.hint("Adds an adrenotools driver zip, such as a newer Turnip build. It's unpacked into the app's own storage.", setHint),
            kind = FwButtonKind.Ghost,
        )
        drivers.firstOrNull { it.added && it.name == current }?.let { picked ->
            FwButton("Remove", {
                scope.launch {
                    withContext(Dispatchers.IO) { GraphicsDrivers.remove(context, picked.name) }
                    drivers = GraphicsDrivers.list(context)
                    current = GraphicsDrivers.chosen(context)
                }
            }, kind = FwButtonKind.Ghost)
        }
    }
    message?.let { Text(it, style = Fw.Secondary.copy(color = Fw.Warn)) }
}
