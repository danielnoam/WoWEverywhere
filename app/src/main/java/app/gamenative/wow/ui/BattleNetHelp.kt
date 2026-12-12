package app.gamenative.wow.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.gamenative.wow.product.GameAccounts
import app.gamenative.wow.product.GameLanguage
import app.gamenative.wow.product.GameLanguages
import app.gamenative.wow.ui.components.FwTextField
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import app.gamenative.wow.ui.components.FwButton
import app.gamenative.wow.ui.components.FwButtonKind
import app.gamenative.wow.ui.components.FwChip
import app.gamenative.wow.ui.components.FwDialog
import app.gamenative.wow.ui.components.Links
import app.gamenative.wow.ui.theme.Fw

/** Settings, Battle.net: which WoW account to play when one login holds several, picked or typed (from upstream). */
@Composable
internal fun GameAccountChoice(launcher: LauncherController, setHint: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val configWtf = launcher.files.product?.let { File(File(launcher.gamePath, it.flavorDir), "WTF/Config.wtf") }
    var current by remember { mutableStateOf(GameAccounts.chosen) }
    var typed by remember { mutableStateOf("") }
    val known by produceState(emptyList<String>(), configWtf) {
        value = withContext(Dispatchers.IO) { runCatching { GameAccounts.namesIn(configWtf!!.readLines()) }.getOrDefault(emptyList()) }
    }
    fun pick(name: String?) {
        GameAccounts.save(context, name)
        current = name
        if (name == null && configWtf != null) {
            // The app's last pick is still marked there, so the game would keep logging into it.
            scope.launch(Dispatchers.IO) {
                runCatching { if (configWtf.isFile) configWtf.writeText(GameAccounts.withoutAccountList(configWtf.readLines()).joinToString("\n") + "\n") }
            }
        }
    }
    val hint = "If your Battle.net login has more than one WoW account, such as WoW1 and WoW2, choose the one to play. " +
        "The Battle.net app lists them in its account menu. If yours has its own name and isn't listed, type it. A change applies the next time you start the game."
    Text("Game account", style = Fw.Text, modifier = Modifier.padding(top = 8.dp))
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FwChip("The game's choice", current == null, { pick(null) }, modifier = Modifier.hint(hint, setHint))
        GameAccounts.suggestions(known, current).forEach { name ->
            FwChip(name, current.equals(name, ignoreCase = true), { pick(name) }, modifier = Modifier.hint(hint, setHint))
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        FwTextField(typed, { typed = it }, "Account name", modifier = Modifier.weight(1f).hint(hint, setHint))
        val name = GameAccounts.clean(typed)
        FwButton("Use", {
            pick(name)
            typed = ""
        }, enabled = name != null)
    }
}

/**
 * Settings, Battle.net: the language of the game's text and voices (from upstream). A pick the install doesn't have
 * yet offers a download, a repair in that language; the game starts in it once that's done.
 */
@Composable
internal fun LanguageChoice(launcher: LauncherController, setHint: (String) -> Unit) {
    val context = LocalContext.current
    val installed = remember(launcher.gamePath, launcher.files.product, launcher.isUpdating) { launcher.installedLanguage() }
    var current by remember(installed) { mutableStateOf(GameLanguages.chosen ?: GameLanguage.fromCode(installed)) }
    val needsDownload = current != null && !current!!.code.equals(installed, ignoreCase = true)
    val hint = "The language of the game's text and voices. A language the game doesn't have yet needs a download first, then the game starts in it."
    Text("Game language", style = Fw.Text, modifier = Modifier.padding(top = 8.dp))
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        GameLanguage.entries.forEach { l ->
            FwChip(l.label, l == current, {
                if (!launcher.isUpdating) {
                    GameLanguages.save(context, l)
                    current = l
                }
            }, modifier = Modifier.hint(hint, setHint))
        }
    }
    if (launcher.isUpdating) {
        Text(launcher.updateStatusText, style = Fw.Secondary)
    } else if (needsDownload) {
        FwButton("Download ${current!!.label}", { launcher.downloadLanguage() }, enabled = !launcher.busy)
    }
}

/**
 * Settings, Battle.net: Blizzard locks direct game logins from a network the account hasn't used (BLZ51914400,
 * often after a CAPTCHA), and one sign-in on the web lifts it. BLZ51914500 is a password that didn't match (from upstream).
 */
@Composable
internal fun BlockedLoginHelp(setHint: (String) -> Unit) {
    val context = LocalContext.current
    var open by remember { mutableStateOf(false) }
    FwButton(
        "Fix a blocked login",
        { open = true },
        modifier = Modifier.hint(
            "If the game says \"You have been disconnected\" with BLZ51914400 or BLZ51914500 right after you log in, Blizzard is blocking the sign-in.",
            setHint,
        ),
        kind = FwButtonKind.Ghost,
    )
    if (open) {
        FwDialog(
            title = "Blocked login",
            message = "Blizzard blocks game logins from a network it hasn't seen your account use, such as mobile data or a new Wi-Fi, " +
                "or a login that arrives over Wi-Fi and mobile data at once.",
            confirm = "Open battle.net",
            onConfirm = {
                open = false
                Links.open(context, Links.BATTLE_NET)
            },
            onDismiss = { open = false },
            dismiss = "Close",
        ) {
            listOf(
                "1. Turn off any phone setting that uses Wi-Fi and mobile data together, such as Optimize network for speed in Settings, System, Network.",
                "2. Choose Open battle.net and sign in there, on the same connection.",
                "3. Come back to the app and start the game again.",
                "4. Still getting BLZ51914500? Your password didn't match. Enter it again with Change login.",
            ).forEach { Text(it, style = Fw.Text) }
        }
    }
}
