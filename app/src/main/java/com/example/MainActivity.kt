package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.AppScreen
import com.example.game.GameViewModel
import com.example.ui.CreditsOverlay
import com.example.ui.ExitConfirmOverlay
import com.example.ui.GameCanvasView
import com.example.ui.InGameHudAndDialogue
import com.example.ui.InventoryOverlay
import com.example.ui.MainMenuOverlay
import com.example.ui.OptionsPanelOverlay
import com.example.ui.PauseMenuOverlay
import com.example.ui.TouchControlsOverlay
import com.example.ui.theme.IronbarkTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemBars()

        setContent {
            IronbarkTheme {
                IronbarkApp(
                    viewModel = viewModel,
                    onExitApp = { finish() }
                )
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun hideSystemBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }
}

@Composable
private fun IronbarkApp(
    viewModel: GameViewModel,
    onExitApp: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.onAppPaused()
                Lifecycle.Event.ON_RESUME -> viewModel.onAppResumed()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(enabled = true) {
        viewModel.handleBackPressed()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { event ->
                val isDown = event.type == KeyEventType.KeyDown
                val isUp = event.type == KeyEventType.KeyUp
                when (event.key) {
                    Key.W, Key.DirectionUp -> {
                        if (isDown) viewModel.setMoveInput(0f, -1f)
                        else if (isUp) viewModel.setMoveInput(0f, 0f)
                        true
                    }
                    Key.S, Key.DirectionDown -> {
                        if (isDown) viewModel.setMoveInput(0f, 1f)
                        else if (isUp) viewModel.setMoveInput(0f, 0f)
                        true
                    }
                    Key.A, Key.DirectionLeft -> {
                        if (isDown) viewModel.setMoveInput(-1f, 0f)
                        else if (isUp) viewModel.setMoveInput(0f, 0f)
                        true
                    }
                    Key.D, Key.DirectionRight -> {
                        if (isDown) viewModel.setMoveInput(1f, 0f)
                        else if (isUp) viewModel.setMoveInput(0f, 0f)
                        true
                    }
                    Key.E, Key.Spacebar, Key.Enter -> {
                        if (isDown && uiState.screen == AppScreen.PLAYING) {
                            viewModel.onActionPressed()
                            true
                        } else false
                    }
                    Key.F -> {
                        if (isDown) { viewModel.toggleFlashlight(); true } else false
                    }
                    Key.ShiftLeft, Key.ShiftRight -> {
                        if (isDown) { viewModel.toggleStealth(); true } else false
                    }
                    Key.P -> {
                        if (isDown) { viewModel.handleBackPressed(); true } else false
                    }
                    else -> false
                }
            }
    ) {
        // Always-rendered 480x270 pixel-perfect canvas (Tower 11 or animated menu backdrop)
        GameCanvasView(
            uiState = uiState,
            viewModel = viewModel
        )

        when (uiState.screen) {
            AppScreen.MAIN_MENU -> {
                MainMenuOverlay(
                    hasSavedGame = uiState.hasSavedGame,
                    onPlay = { viewModel.startNewGame() },
                    onContinue = { viewModel.continueGame() },
                    onOptions = { viewModel.openOptions(true) },
                    onCredits = { viewModel.openCredits(true) },
                    onExit = { viewModel.openExitConfirm(true) }
                )
            }
            AppScreen.PLAYING, AppScreen.PAUSED -> {
                TouchControlsOverlay(
                    uiState = uiState,
                    onMoveInput = { x, y -> viewModel.setMoveInput(x, y) },
                    onActionPressed = { viewModel.onActionPressed() },
                    onFlashlightToggle = { viewModel.toggleFlashlight() },
                    onStealthToggle = { viewModel.toggleStealth() }
                )
                InGameHudAndDialogue(
                    uiState = uiState,
                    onPauseClick = { viewModel.pauseGame() },
                    onInventoryClick = { viewModel.toggleInventoryPanel() },
                    onAdvanceDialogue = { viewModel.advanceDialogue() },
                    onChoiceSelected = { id -> viewModel.onChoiceSelected(id) }
                )
            }
        }

        if (uiState.screen == AppScreen.PAUSED && !uiState.showOptions) {
            PauseMenuOverlay(
                onResume = { viewModel.resumeGame() },
                onOptions = { viewModel.openOptions(true) },
                onRestart = { viewModel.restartCabin() },
                onMainMenu = { viewModel.returnToMainMenu() }
            )
        }

        if (uiState.showInventoryPanel) {
            InventoryOverlay(
                items = uiState.inventory,
                onToggleFlashlight = { viewModel.toggleFlashlight() },
                onClose = { viewModel.toggleInventoryPanel() }
            )
        }

        if (uiState.showOptions) {
            OptionsPanelOverlay(
                settings = uiState.settings,
                onUpdate = { transform -> viewModel.updateSettings(transform) },
                onClose = { viewModel.openOptions(false) }
            )
        }

        if (uiState.showCredits) {
            CreditsOverlay(onClose = { viewModel.openCredits(false) })
        }

        if (uiState.showExitConfirm) {
            ExitConfirmOverlay(
                onConfirmExit = onExitApp,
                onCancel = { viewModel.openExitConfirm(false) }
            )
        }
    }
}
