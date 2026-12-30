package game.all.patternlock.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import game.all.patternlock.audio.SoundManager
import game.all.patternlock.logic.PatternUtils
import game.all.patternlock.model.GameSettings
import game.all.patternlock.model.Player
import game.all.patternlock.ui.components.PatternCanvasMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class GamePhase {
    SETUP,
    PREVIEW,
    PLAYER_INPUT,
    RESULT,
    GAME_OVER
}

data class GameUiState(
    val phase: GamePhase = GamePhase.SETUP,
    val settings: GameSettings = GameSettings(),
    val players: List<Player> = emptyList(),
    val activePlayerIndex: Int = 0,
    val currentLevel: Int = 1,
    val targetPattern: List<Int> = emptyList(),
    val canvasMode: PatternCanvasMode = PatternCanvasMode.PREVIEW,
    val winner: Player? = null,
    val statusBannerText: String = "",
    val roundNumber: Int = 1,
    val isReplayAvailable: Boolean = true,
    val wrongAttemptsBonus: Int = 0
) {
    val activePlayer: Player?
        get() = players.getOrNull(activePlayerIndex)

    val patternLength: Int
        get() = targetPattern.size
}

class GameViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        updatePlayerCount(2)
    }

    fun updatePlayerCount(count: Int) {
        val validCount = count.coerceIn(1, 8)
        val currentPlayers = _uiState.value.players.toMutableList()

        if (currentPlayers.size < validCount) {
            for (i in currentPlayers.size + 1..validCount) {
                currentPlayers.add(Player(id = i, name = "Player $i"))
            }
        } else if (currentPlayers.size > validCount) {
            while (currentPlayers.size > validCount) {
                currentPlayers.removeAt(currentPlayers.size - 1)
            }
        }

        _uiState.update {
            it.copy(
                players = currentPlayers,
                settings = it.settings.copy(playerCount = validCount)
            )
        }
    }

    fun updatePlayerName(index: Int, name: String) {
        val currentPlayers = _uiState.value.players.toMutableList()
        if (index in currentPlayers.indices) {
            currentPlayers[index] = currentPlayers[index].copy(name = name)
            _uiState.update { it.copy(players = currentPlayers) }
        }
    }

    fun updateWinningScore(targetScore: Int) {
        _uiState.update {
            it.copy(settings = it.settings.copy(winningScore = targetScore))
        }
    }

    fun updatePreviewSpeed(speedMs: Long) {
        _uiState.update {
            it.copy(settings = it.settings.copy(previewSpeedMs = speedMs))
        }
    }

    fun startGame() {
        val players = if (_uiState.value.players.isEmpty()) {
            listOf(Player(1, "Player 1"), Player(2, "Player 2"))
        } else {
            _uiState.value.players.map { it.copy(score = 0, attempts = 0, successCount = 0) }
        }

        _uiState.update {
            it.copy(
                phase = GamePhase.PREVIEW,
                players = players,
                activePlayerIndex = 0,
                currentLevel = 1,
                roundNumber = 1,
                wrongAttemptsBonus = 0,
                winner = null
            )
        }

        startTurnForCurrentPlayer()
    }

    private fun startTurnForCurrentPlayer() {
        val currentState = _uiState.value
        val player = currentState.activePlayer ?: return

        val highestScore = currentState.players.maxOfOrNull { it.score } ?: 0
        val targetLen = PatternUtils.calculatePatternLength(highestScore, currentState.wrongAttemptsBonus)
        val pattern = PatternUtils.generateRandomPattern(targetLen)

        _uiState.update {
            it.copy(
                phase = GamePhase.PREVIEW,
                currentLevel = targetLen,
                targetPattern = pattern,
                canvasMode = PatternCanvasMode.PREVIEW,
                statusBannerText = "${player.name}'s Turn ($targetLen Dots) — Watch Carefully!",
                isReplayAvailable = true
            )
        }
    }

    fun replayPreviewPattern() {
        if (_uiState.value.phase == GamePhase.PLAYER_INPUT && _uiState.value.isReplayAvailable) {
            _uiState.update {
                it.copy(
                    phase = GamePhase.PREVIEW,
                    canvasMode = PatternCanvasMode.PREVIEW,
                    statusBannerText = "Replay — Watch Pattern Carefully!",
                    isReplayAvailable = false
                )
            }
        }
    }

    fun onPreviewComplete() {
        val player = _uiState.value.activePlayer
        val len = _uiState.value.patternLength
        _uiState.update {
            it.copy(
                phase = GamePhase.PLAYER_INPUT,
                canvasMode = PatternCanvasMode.USER_INPUT,
                statusBannerText = "${player?.name ?: "Player"}, draw the $len-dot pattern now!"
            )
        }
    }

    fun submitDrawnPattern(drawnPattern: List<Int>) {
        val currentState = _uiState.value
        if (currentState.phase != GamePhase.PLAYER_INPUT) return

        val isMatch = PatternUtils.isPatternMatch(currentState.targetPattern, drawnPattern)
        val activeIndex = currentState.activePlayerIndex
        val activePlayer = currentState.players[activeIndex]

        if (isMatch) {
            // SUCCESS: +10 Points! Slightly reduce wrong attempts bonus penalty
            SoundManager.playSuccessSound()
            val newScore = activePlayer.score + 10
            val updatedPlayer = activePlayer.copy(
                score = newScore,
                attempts = activePlayer.attempts + 1,
                successCount = activePlayer.successCount + 1
            )

            val updatedPlayers = currentState.players.toMutableList()
            updatedPlayers[activeIndex] = updatedPlayer

            val winTarget = currentState.settings.winningScore
            val newBonus = (currentState.wrongAttemptsBonus - 1).coerceAtLeast(0)

            if (newScore >= winTarget) {
                SoundManager.playVictorySound()
                _uiState.update {
                    it.copy(
                        phase = GamePhase.GAME_OVER,
                        canvasMode = PatternCanvasMode.SUCCESS,
                        players = updatedPlayers,
                        winner = updatedPlayer,
                        statusBannerText = "🏆 ${updatedPlayer.name} WINS THE GAME! 🏆"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        phase = GamePhase.RESULT,
                        canvasMode = PatternCanvasMode.SUCCESS,
                        players = updatedPlayers,
                        wrongAttemptsBonus = newBonus,
                        statusBannerText = "🎉 Correct! ${updatedPlayer.name} earned +10 PTS!"
                    )
                }

                viewModelScope.launch {
                    delay(1500L)
                    advanceToNextTurn()
                }
            }
        } else {
            // FAIL: Increase wrong attempt bonus difficulty penalty! (+1 dot for upcoming patterns)
            SoundManager.playErrorSound()
            val updatedPlayer = activePlayer.copy(
                attempts = activePlayer.attempts + 1
            )
            val updatedPlayers = currentState.players.toMutableList()
            updatedPlayers[activeIndex] = updatedPlayer

            val newBonus = (currentState.wrongAttemptsBonus + 1).coerceAtMost(4)

            _uiState.update {
                it.copy(
                    phase = GamePhase.RESULT,
                    canvasMode = PatternCanvasMode.FAIL,
                    players = updatedPlayers,
                    wrongAttemptsBonus = newBonus,
                    statusBannerText = "❌ Wrong Pattern! Difficulty Increased (+1 Dot)!"
                )
            }

            viewModelScope.launch {
                delay(1500L)
                advanceToNextTurn()
            }
        }
    }

    private fun advanceToNextTurn() {
        val currentState = _uiState.value
        if (currentState.phase == GamePhase.GAME_OVER) return

        val nextIndex = (currentState.activePlayerIndex + 1) % currentState.players.size
        val nextRound = if (nextIndex == 0) currentState.roundNumber + 1 else currentState.roundNumber

        _uiState.update {
            it.copy(
                activePlayerIndex = nextIndex,
                roundNumber = nextRound
            )
        }

        startTurnForCurrentPlayer()
    }

    fun returnToSetup() {
        _uiState.update {
            it.copy(
                phase = GamePhase.SETUP,
                winner = null
            )
        }
    }
}
