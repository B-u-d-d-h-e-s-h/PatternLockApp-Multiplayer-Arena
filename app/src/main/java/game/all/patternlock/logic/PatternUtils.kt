package game.all.patternlock.logic

import kotlin.random.Random

object PatternUtils {

    /**
     * Returns intermediate dot index if line between [from] and [to] passes directly over another unvisited dot.
     */
    fun getIntermediateDot(from: Int, to: Int): Int? {
        val min = minOf(from, to)
        val max = maxOf(from, to)
        return when {
            min == 0 && max == 2 -> 1
            min == 3 && max == 5 -> 4
            min == 6 && max == 8 -> 7
            min == 0 && max == 6 -> 3
            min == 1 && max == 7 -> 4
            min == 2 && max == 8 -> 5
            min == 0 && max == 8 -> 4
            min == 2 && max == 6 -> 4
            else -> null
        }
    }

    /**
     * Generates a random pattern of target length (between 4 and 8 dots).
     */
    fun generateRandomPattern(targetLength: Int): List<Int> {
        val boundedLength = targetLength.coerceIn(4, 8)
        var bestPattern = emptyList<Int>()

        for (attempt in 0..100) {
            val pattern = mutableListOf<Int>()
            val startDot = Random.nextInt(9)
            pattern.add(startDot)

            while (pattern.size < boundedLength) {
                val current = pattern.last()
                val candidates = (0..8).filter { it !in pattern }.shuffled()
                var added = false

                for (cand in candidates) {
                    val inter = getIntermediateDot(current, cand)
                    if (inter != null && inter !in pattern) {
                        if (pattern.size + 2 <= boundedLength) {
                            pattern.add(inter)
                            pattern.add(cand)
                            added = true
                            break
                        }
                    } else {
                        pattern.add(cand)
                        added = true
                        break
                    }
                }

                if (!added) {
                    break
                }
            }

            if (pattern.size == boundedLength) {
                return pattern
            } else if (pattern.size > bestPattern.size) {
                bestPattern = pattern
            }
        }

        return if (bestPattern.size >= 4) bestPattern else listOf(0, 1, 4, 7, 8)
    }

    /**
     * Checks whether two patterns match dot for dot.
     */
    fun isPatternMatch(target: List<Int>, drawn: List<Int>): Boolean {
        if (target.size != drawn.size) return false
        return target.zip(drawn).all { (a, b) -> a == b }
    }

    /**
     * Determines target pattern length based on max player score and total wrong attempts penalty.
     * Starts at 4 dots and gradually increases up to 8 dots.
     */
    fun calculatePatternLength(maxScore: Int, wrongAttemptsBonus: Int): Int {
        val baseLength = when {
            maxScore < 20 -> 4
            maxScore < 40 -> 5
            maxScore < 60 -> 6
            maxScore < 80 -> 7
            else -> 8
        }
        val totalLength = baseLength + wrongAttemptsBonus
        return totalLength.coerceIn(4, 8)
    }

    /**
     * Get level title for display based on pattern length.
     */
    fun getLevelTitle(patternLength: Int): String {
        return when (patternLength) {
            4 -> "Stage 1 (4 Dots)"
            5 -> "Stage 2 (5 Dots)"
            6 -> "Stage 3 (6 Dots)"
            7 -> "Stage 4 (7 Dots)"
            8 -> "Stage 5 (8 Dots — INSANE)"
            else -> "Stage 5 (8 Dots — INSANE)"
        }
    }
}
