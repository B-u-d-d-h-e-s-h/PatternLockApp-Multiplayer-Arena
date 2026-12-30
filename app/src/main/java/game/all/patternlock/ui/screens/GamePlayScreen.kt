package game.all.patternlock.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import game.all.patternlock.logic.PatternUtils
import game.all.patternlock.model.Player
import game.all.patternlock.ui.components.LiveScoreBoard
import game.all.patternlock.ui.components.PatternCanvas
import game.all.patternlock.ui.components.PatternCanvasMode
import game.all.patternlock.ui.theme.CardBackground
import game.all.patternlock.ui.theme.CardBorder
import game.all.patternlock.ui.theme.DarkBackground
import game.all.patternlock.ui.theme.PatternLockTheme
import game.all.patternlock.ui.theme.PrimaryNeon
import game.all.patternlock.ui.theme.SecondaryNeon
import game.all.patternlock.viewmodel.GamePhase
import game.all.patternlock.viewmodel.GameUiState

@Composable
fun GamePlayScreen(
    uiState: GameUiState,
    onPreviewComplete: () -> Unit,
    onPatternDrawn: (List<Int>) -> Unit,
    onReplayPreview: () -> Unit,
    onReturnToSetup: () -> Unit,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activePlayer = uiState.activePlayer

    Surface(
        modifier = modifier.fillMaxSize(),
        color = DarkBackground
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ROUND ${uiState.roundNumber}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SecondaryNeon,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = PatternUtils.getLevelTitle(uiState.patternLength),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (uiState.canvasMode == PatternCanvasMode.USER_INPUT && uiState.isReplayAvailable) {
                            OutlinedButton(
                                onClick = onReplayPreview,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, PrimaryNeon),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryNeon),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text(
                                    text = "👁️ REPLAY",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        OutlinedButton(
                            onClick = onReturnToSetup,
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White.copy(alpha = 0.7f)),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(
                                text = "⚙️ MENU",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Player Turn Banner Card
                if (activePlayer != null) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = CardBackground,
                        border = androidx.compose.foundation.BorderStroke(1.dp, activePlayer.color.copy(alpha = 0.8f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(activePlayer.color, activePlayer.color.copy(alpha = 0.5f))
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "P${activePlayer.id}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.Black
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = uiState.statusBannerText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = if (uiState.canvasMode == PatternCanvasMode.PREVIEW) "Watch carefully as the pattern draws..."
                                    else if (uiState.canvasMode == PatternCanvasMode.USER_INPUT) "Connect the dots to earn 10 Points!"
                                    else "Processing outcome...",
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(0.1f))

                // Interactive 3x3 Pattern Lock Board
                PatternCanvas(
                    mode = uiState.canvasMode,
                    targetPattern = uiState.targetPattern,
                    themeColor = activePlayer?.color ?: PrimaryNeon,
                    previewSpeedMs = uiState.settings.previewSpeedMs,
                    onPreviewComplete = onPreviewComplete,
                    onPatternDrawn = onPatternDrawn,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.weight(0.1f))

                // Bottom Live Scoreboard (Up to 8 Players)
                LiveScoreBoard(
                    players = uiState.players,
                    activePlayerIndex = uiState.activePlayerIndex,
                    winningScore = uiState.settings.winningScore
                )
            }

            // Winner Celebration Screen overlay
            if (uiState.phase == GamePhase.GAME_OVER && uiState.winner != null) {
                GameOverDialog(
                    winner = uiState.winner,
                    players = uiState.players,
                    onPlayAgain = onPlayAgain,
                    onReturnToSetup = onReturnToSetup
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun GamePlayScreenPreview() {
    PatternLockTheme {
        GamePlayScreen(
            uiState = GameUiState(
                phase = GamePhase.PLAYER_INPUT,
                players = listOf(
                    Player(1, "Player 1"),
                    Player(2, "Player 2")
                ),
                targetPattern = listOf(0, 1, 4, 7, 8),
                canvasMode = PatternCanvasMode.USER_INPUT,
                statusBannerText = "Player 1's Turn — Draw Pattern!"
            ),
            onPreviewComplete = {},
            onPatternDrawn = {},
            onReplayPreview = {},
            onReturnToSetup = {},
            onPlayAgain = {}
        )
    }
}
