package game.all.patternlock.model

data class GameSettings(
    val playerCount: Int = 2,
    val winningScore: Int = 100,
    val previewSpeedMs: Long = 600L,
    val allowReplay: Boolean = true,
    val showNumbers: Boolean = false
)
