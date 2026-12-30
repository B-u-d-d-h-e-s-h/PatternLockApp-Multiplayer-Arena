package game.all.patternlock.model

import androidx.compose.ui.graphics.Color
import game.all.patternlock.ui.theme.PlayerColors

data class Player(
    val id: Int,
    val name: String,
    val score: Int = 0,
    val attempts: Int = 0,
    val successCount: Int = 0,
    val avatarId: Int = id % 8
) {
    val color: Color
        get() = PlayerColors[avatarId % PlayerColors.size]
}
