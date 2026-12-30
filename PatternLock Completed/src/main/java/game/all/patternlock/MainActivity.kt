package game.all.patternlock

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import game.all.patternlock.ui.screens.GamePlayScreen
import game.all.patternlock.ui.screens.PlayerSetupScreen
import game.all.patternlock.ui.theme.DarkBackground
import game.all.patternlock.ui.theme.PatternLockTheme
import game.all.patternlock.viewmodel.GamePhase
import game.all.patternlock.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {

    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PatternLockTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DarkBackground
                ) {
                    PatternLockApp(viewModel = gameViewModel)
                }
            }
        }
    }
}

@Composable
fun PatternLockApp(viewModel: GameViewModel) {
    val uiState by viewModel.uiState.collectAsState()

    when (uiState.phase) {
        GamePhase.SETUP -> {
            PlayerSetupScreen(
                settings = uiState.settings,
                players = uiState.players,
                onPlayerCountChange = { count -> viewModel.updatePlayerCount(count) },
                onPlayerNameChange = { index, name -> viewModel.updatePlayerName(index, name) },
                onWinningScoreChange = { score -> viewModel.updateWinningScore(score) },
                onPreviewSpeedChange = { speed -> viewModel.updatePreviewSpeed(speed) },
                onStartGame = { viewModel.startGame() }
            )
        }
        else -> {
            GamePlayScreen(
                uiState = uiState,
                onPreviewComplete = { viewModel.onPreviewComplete() },
                onPatternDrawn = { drawn -> viewModel.submitDrawnPattern(drawn) },
                onReplayPreview = { viewModel.replayPreviewPattern() },
                onReturnToSetup = { viewModel.returnToSetup() },
                onPlayAgain = { viewModel.startGame() }
            )
        }
    }
}
