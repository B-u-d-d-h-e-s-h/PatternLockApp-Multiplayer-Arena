package game.all.patternlock.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import game.all.patternlock.model.GameSettings
import game.all.patternlock.model.Player
import game.all.patternlock.ui.theme.CardBackground
import game.all.patternlock.ui.theme.CardBorder
import game.all.patternlock.ui.theme.DarkBackground
import game.all.patternlock.ui.theme.PatternLockTheme
import game.all.patternlock.ui.theme.PrimaryNeon
import game.all.patternlock.ui.theme.SecondaryNeon

@Composable
fun PlayerSetupScreen(
    settings: GameSettings,
    players: List<Player>,
    onPlayerCountChange: (Int) -> Unit,
    onPlayerNameChange: (Int, String) -> Unit,
    onWinningScoreChange: (Int) -> Unit,
    onPreviewSpeedChange: (Long) -> Unit,
    onStartGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = DarkBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Game Title Header
            Text(
                text = "PATTERN LOCK",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp,
                color = PrimaryNeon
            )
            Text(
                text = "MULTIPLAYER ARENA",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                color = SecondaryNeon
            )

            Spacer(modifier = Modifier.height(24.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Number of Players Selection (1 to 8 players)
                item {
                    SetupCard(title = "NUMBER OF PLAYERS (1 - 8)") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            (1..8).forEach { count ->
                                val isSelected = count == settings.playerCount
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) PrimaryNeon
                                            else CardBackground
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) PrimaryNeon else CardBorder,
                                            shape = CircleShape
                                        )
                                        .clickable { onPlayerCountChange(count) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$count",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.Black else Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                // Player Names Customization
                item {
                    SetupCard(title = "PLAYER PROFILES") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            players.forEachIndexed { index, player ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(player.color),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "P${player.id}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    OutlinedTextField(
                                        value = player.name,
                                        onValueChange = { onPlayerNameChange(index, it) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = player.color,
                                            unfocusedBorderColor = CardBorder,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Target Score to Win (default 100 points)
                item {
                    SetupCard(title = "TARGET WINNING SCORE") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf(50, 100, 150, 200).forEach { score ->
                                val isSelected = settings.winningScore == score
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) SecondaryNeon else CardBackground)
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) SecondaryNeon else CardBorder,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { onWinningScoreChange(score) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$score PTS",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Pattern Preview Speed
                item {
                    SetupCard(title = "PATTERN PREVIEW SPEED") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            listOf(
                                800L to "Slow",
                                600L to "Normal",
                                400L to "Fast"
                            ).forEach { (speedMs, label) ->
                                val isSelected = settings.previewSpeedMs == speedMs
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) PrimaryNeon else CardBackground)
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) PrimaryNeon else CardBorder,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { onPreviewSpeedChange(speedMs) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.Black else Color.White.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Launch Game Button
            Button(
                onClick = onStartGame,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Unspecified
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(PrimaryNeon, SecondaryNeon)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "START BATTLE (${settings.playerCount} PLAYERS)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = Color.Black
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBackground)
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.6f),
            letterSpacing = 1.2.sp
        )
        Spacer(modifier = Modifier.height(12.dp))
        content()
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PlayerSetupScreenPreview() {
    PatternLockTheme {
        PlayerSetupScreen(
            settings = GameSettings(),
            players = listOf(Player(1, "Player 1"), Player(2, "Player 2")),
            onPlayerCountChange = {},
            onPlayerNameChange = { _, _ -> },
            onWinningScoreChange = {},
            onPreviewSpeedChange = {},
            onStartGame = {}
        )
    }
}
