package app.gamenative.wow.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.gamenative.wow.ui.components.FwButton
import app.gamenative.wow.ui.components.FwButtonKind
import app.gamenative.wow.ui.theme.Fw

private const val HOW = "Lets in-game voice chat hear you. The game only hears the microphone while it runs. A change applies the next time you start the game."

/** Settings, App: the microphone permission the game's voice chat bridge needs (upstream #109). */
@Composable
internal fun MicrophoneChoice(setHint: (String) -> Unit) {
    val context = LocalContext.current
    val activity = context as? Activity
    fun granted() = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    var allowed by remember { mutableStateOf(granted()) }
    var refused by remember { mutableStateOf(false) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) allowed = granted() }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        allowed = ok
        // After a second refusal Android stops showing the prompt, so only the app's settings page is left.
        refused = !ok && activity != null && !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.RECORD_AUDIO)
    }
    Text("Microphone", style = Fw.Text, modifier = Modifier.padding(top = 8.dp))
    when {
        allowed -> Text("Allowed. Turn it off in Android's app settings.", style = Fw.Secondary)
        refused -> FwButton(
            "Open app settings to allow it",
            {
                context.startActivity(
                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).setData(Uri.fromParts("package", context.packageName, null)),
                )
            },
            modifier = Modifier.hint(HOW, setHint),
            kind = FwButtonKind.Ghost,
        )
        else -> {
            Text("Off: for in-game voice chat", style = Fw.Secondary)
            FwButton(
                "Allow microphone",
                { request.launch(Manifest.permission.RECORD_AUDIO) },
                modifier = Modifier.hint(HOW, setHint),
                kind = FwButtonKind.Ghost,
            )
        }
    }
}
