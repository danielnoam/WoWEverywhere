package app.gamenative.wow.ui

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import app.gamenative.PluviaApp
import app.gamenative.wow.install.InstallUiState
import app.gamenative.wow.ui.components.FwButton
import app.gamenative.wow.ui.components.FwButtonKind
import app.gamenative.wow.ui.components.FwDialog
import app.gamenative.wow.ui.theme.Fw

/** Game files, Clear game data: starts the world data over when it's damaged, without deleting the folder by hand. Ported from upstream 84f0cbf. */
@Composable
internal fun ClearGameDataSection(launcher: LauncherController, state: InstallUiState) {
    var confirming by remember { mutableStateOf(false) }
    val downloading = state.fullRequest != null || state is InstallUiState.Running || state is InstallUiState.Paused
    val gameOpen = PluviaApp.xEnvironment != null

    FwSection("Clear game data") {
        Text(
            "If the game still misbehaves after a repair, delete its world data and start over. It downloads again while you play, about 67 GB, starting the next time you press Play. Your settings, addons and login stay.",
            style = Fw.Secondary,
        )
        when {
            launcher.isClearingData -> Text("Clearing game data…", style = Fw.Text)
            gameOpen -> Text("Close the game to clear its data.", style = Fw.Secondary)
            downloading -> Text("Finish or cancel the download to clear game data.", style = Fw.Secondary)
        }
        FwButton(
            "Clear game data",
            { confirming = true },
            kind = FwButtonKind.Ghost,
            enabled = !launcher.busy && !downloading && !gameOpen,
        )
    }

    if (confirming) {
        FwDialog(
            title = "Clear game data?",
            message = "This deletes the world data in ${launcher.gamePath}, for every WoW version in that folder. Your settings, addons and login stay. The game downloads the data again while you play, so the first sessions will load slowly.",
            confirm = "Clear data",
            onConfirm = {
                confirming = false
                launcher.clearGameData()
            },
            onDismiss = { confirming = false },
        )
    }
}
