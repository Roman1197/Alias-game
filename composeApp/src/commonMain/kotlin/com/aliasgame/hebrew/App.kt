package com.aliasgame.hebrew

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

/**
 * @param backHandler lets each platform hook its system back button into the game.
 */
@Composable
fun App(backHandler: @Composable (enabled: Boolean, onBack: () -> Unit) -> Unit = { _, _ -> }) {
    val game = remember { GameState() }
    var confirmExit by remember { mutableStateOf(false) }

    AppTheme {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            backHandler(game.screen != Screen.Setup) {
                if (game.screen == Screen.Playing && !game.paused && !game.timeUp) {
                    game.togglePause()
                } else {
                    confirmExit = true
                }
            }

            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .safeDrawingPadding()
            ) {
                when (game.screen) {
                    Screen.Setup -> SetupScreen(onStart = game::start, initial = game.settings)
                    Screen.Turn -> TurnScreen(game, onEndGame = { confirmExit = true })
                    Screen.Playing -> PlayingScreen(game)
                    Screen.Review -> ReviewScreen(game)
                    Screen.Winner -> WinnerScreen(game)
                }
            }

            if (confirmExit) {
                AlertDialog(
                    onDismissRequest = { confirmExit = false },
                    title = { Text("לסיים את המשחק?") },
                    text = { Text("הניקוד הנוכחי יימחק ותחזרו למסך ההגדרות.") },
                    confirmButton = {
                        TextButton(onClick = {
                            confirmExit = false
                            game.backToSetup()
                        }) { Text("סיום משחק") }
                    },
                    dismissButton = {
                        TextButton(onClick = { confirmExit = false }) { Text("המשך לשחק") }
                    },
                )
            }
        }
    }
}
