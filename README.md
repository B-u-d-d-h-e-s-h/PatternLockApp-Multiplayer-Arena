# 🔒 Pattern Lock: Multiplayer Arena

A modern, high-tech Android multiplayer memory and reflex game built with **Jetpack Compose**, **Kotlin Coroutines**, **StateFlow**, and **Material 3**. 

Up to 8 players compete on a single device in a turn-based 3x3 pattern lock battle. Watch the pattern slowly draw, memorize the path, and replicate it accurately under dynamic difficulty scaling and live audio feedback!

---

## 🎮 Game Concept & Workflow

1. **Player Setup (1 - 8 Players)**:
   - Configure 1 to 8 active players with customizable profile names.
   - Each player is automatically assigned a distinct glowing neon theme color (Cyan, Pink, Gold, Green, Electric Purple, Orange, Teal, Royal Blue).
   - Set the winning target score (**50**, **100**, **150**, or **200 PTS**).

2. **Pattern Preview Phase (Slow Draw)**:
   - When a turn starts, a random pattern is generated.
   - The game **slowly draws the target pattern dot-by-dot** on the 3x3 grid with animated glowing strokes and audio beeps.
   - Players must watch carefully and memorize the exact sequence.

3. **Player Draw Phase (Touch Drag Input)**:
   - The current player drags their finger across the 3x3 grid dots.
   - Real-time gesture tracking draws glowing neon connecting lines with immediate haptic and pitch-mapped audio beeps for each dot touched.

4. **Outcome & Dynamic Difficulty**:
   - **Success (+10 PTS)**: Green glow animation, cheerful chime tone, points added to live scoreboard.
   - **Failure (0 PTS)**: Error red shake effect, low error buzz, and **+1 Dot penalty added to upcoming patterns** to make subsequent turns more challenging!

5. **Victory & Leaderboard**:
   - The first player to reach the winning target score (default 100 PTS) wins the match!
   - Triggers confetti particle effects, victory fanfare, and a final ranked standings leaderboard.

---

## 📊 Game Lifecycle & Turn Flowchart

```mermaid
flowchart TD
    A["🚀 Launch App (SETUP Phase)"] --> B["⚙️ Configure Players (1-8), Names & Target Score"]
    B --> C["🎮 Start Match (Round 1)"]
    C --> D["👁️ PREVIEW Phase: Animated Pattern Draw & Sound Beeps"]
    D --> E["✏️ PLAYER_INPUT Phase: Player Drags Finger on 3x3 Grid"]
    E --> F{"❓ Does Pattern Match?"}
    
    F -- "YES (Success)" --> G["🎉 Earn +10 PTS & Play Success Chime"]
    G --> H{"🏆 Reached Target Score (100 PTS)?"}
    H -- "YES" --> I["👑 GAME_OVER: Play Fanfare & Show Winner Leaderboard"]
    H -- "NO" --> J["🔄 Advance to Next Player Turn"]
    
    F -- "NO (Fail)" --> K["❌ 0 PTS, Red Shake, Error Buzz & Increase Difficulty (+1 Dot)"]
    K --> J
    
    J --> D
    I --> L["🔄 Play Again or Return to Setup"]
    L -- "Setup" --> A
    L -- "Replay" --> C
```

---

## 🧠 Comprehensive Algorithms & Kotlin Source Code

### 1. Random Pattern Generation Algorithm (`PatternUtils.kt`)

#### 📌 Explanation for Students:
In standard Android pattern locks, a pattern is a sequence of non-repeating dots on a 3x3 grid. However, simply picking random numbers `0..8` causes two problems:
1. **Invalid Jumps**: Jumping from dot `0` to dot `2` without visiting intermediate dot `1` is illegal in Android pattern lock unless dot `1` is added first.
2. **Dead Ends**: Randomly choosing unvisited dots can trap the generator in a corner before reaching the target length.

To solve this cleanly, our generator uses **Randomized Neighbor Exploration with Intermediate Dot Auto-Insertion and Fallback Retries**:

#### 💻 Complete Kotlin Implementation:
```kotlin
fun generateRandomPattern(targetLength: Int): List<Int> {
    // 1. Clamp target length strictly between 4 and 8 dots
    val boundedLength = targetLength.coerceIn(4, 8)
    var bestPattern = emptyList<Int>()

    // 2. Retry up to 100 times to avoid getting stuck in a dead-end
    for (attempt in 0..100) {
        val pattern = mutableListOf<Int>()
        
        # Step A: Pick a random starting dot in range 0..8
        val startDot = Random.nextInt(9)
        pattern.add(startDot)

        # Step B: Keep adding valid dots until target length is reached
        while (pattern.size < boundedLength) {
            val current = pattern.last()
            
            # Find all remaining unvisited dots (0..8) and shuffle them randomly
            val candidates = (0..8).filter { it !in pattern }.shuffled()
            var added = false

            # Step C: Evaluate each candidate dot
            for (cand in candidates) {
                # Check if moving from 'current' to 'cand' passes over an unvisited intermediate dot
                val inter = getIntermediateDot(current, cand)
                
                if (inter != null && inter !in pattern) {
                    # Intermediate dot exists and hasn't been visited yet.
                    # It MUST be added before 'cand'! Check if adding BOTH fits in target length.
                    if (pattern.size + 2 <= boundedLength) {
                        pattern.add(inter)
                        pattern.add(cand)
                        added = true
                        break
                    }
                } else {
                    # Direct connection allowed! Add candidate dot directly.
                    pattern.add(cand)
                    added = true
                    break
                }
            }

            # If no valid candidate could be added, a dead end occurred for this attempt
            if (!added) {
                break
            }
        }

        # Step D: Return immediately if target length exact match is achieved
        if (pattern.size == boundedLength) {
            return pattern
        } else if (pattern.size > bestPattern.size) {
            bestPattern = pattern
        }
    }

    # Step E: Fallback safety default pattern if exact length wasn't met in 100 tries
    return if (bestPattern.size >= 4) bestPattern else listOf(0, 1, 4, 7, 8)
}
```

---

### 2. 3x3 Grid Coordinate & Intermediate Dot Algorithm (`PatternUtils.kt`)

#### 📌 Explanation for Students:
The 9 dots on screen are indexed `0` to `8`:
$$\begin{matrix} 0 & 1 & 2 \\ 3 & 4 & 5 \\ 6 & 7 & 8 \end{matrix}$$

Mathematical conversion from index to grid coordinates:
$$\text{Row} = \lfloor \frac{\text{index}}{3} \rfloor, \quad \text{Col} = \text{index} \bmod 3$$

When drawing a straight line from `from` to `to`, if the line passes directly through a center dot `mid`, the center dot must be resolved first.

#### 💻 Complete Kotlin Implementation:
```kotlin
fun getIntermediateDot(from: Int, to: Int): Int? {
    val min = minOf(from, to)
    val max = maxOf(from, to)
    return when {
        // Horizontal intermediate dots
        min == 0 && max == 2 -> 1  // Top row: 0 -> 2 passes 1
        min == 3 && max == 5 -> 4  // Middle row: 3 -> 5 passes 4
        min == 6 && max == 8 -> 7  // Bottom row: 6 -> 8 passes 7
        
        // Vertical intermediate dots
        min == 0 && max == 6 -> 3  // Left col: 0 -> 6 passes 3
        min == 1 && max == 7 -> 4  // Center col: 1 -> 7 passes 4
        min == 2 && max == 8 -> 5  // Right col: 2 -> 8 passes 5
        
        // Diagonal intermediate dots
        min == 0 && max == 8 -> 4  // Main diagonal: 0 -> 8 passes 4
        min == 2 && max == 6 -> 4  // Anti-diagonal: 2 -> 6 passes 4
        
        else -> null               // No intermediate dot (e.g. Knight moves or adjacent dots)
    }
}
```

---

### 3. Dynamic Difficulty & Penalty Scaling Algorithm (`PatternUtils.kt`)

#### 📌 Explanation for Students:
The pattern length dynamically increases as players score higher or when players fail.

$$\text{TargetLength} = \text{Clamp}\left(\text{BaseLength}(\text{MaxScore}) + \text{WrongAttemptsBonus}, \, 4, \, 8\right)$$

#### 💻 Complete Kotlin Implementation:
```kotlin
fun calculatePatternLength(maxScore: Int, wrongAttemptsBonus: Int): Int {
    // 1. Calculate Base Pattern Length based on leading player's score
    val baseLength = when {
        maxScore < 20 -> 4  // Stage 1 (0 - 19 PTS): 4 Dots
        maxScore < 40 -> 5  // Stage 2 (20 - 39 PTS): 5 Dots
        maxScore < 60 -> 6  // Stage 3 (40 - 59 PTS): 6 Dots
        maxScore < 80 -> 7  // Stage 4 (60 - 79 PTS): 7 Dots
        else -> 8           // Stage 5 (80+ PTS): 8 Dots (Master)
    }
    
    // 2. Add penalty bonus from wrong attempts (+1 Dot per mistake)
    val totalLength = baseLength + wrongAttemptsBonus
    
    // 3. Clamp result strictly between 4 and 8 dots
    return totalLength.coerceIn(4, 8)
}
```

---

### 4. Touch Collision & Drag Distance Algorithm (`PatternCanvas.kt`)

#### 📌 Explanation for Students:
When a player touches or drags their finger across the screen at pixel coordinate $(x_t, y_t)$, we determine which dot $(x_d, y_d)$ they touched using the **Euclidean Distance Squared Formula**:

$$d^2 = (x_t - x_d)^2 + (y_t - y_d)^2$$

Comparing $d^2 \le \text{threshold}^2$ avoids calculating computationally expensive square roots ($\sqrt{\phantom{x}}$) on every single drag motion event!

#### 💻 Complete Kotlin Implementation:
```kotlin
private fun getTouchedDot(touch: Offset, gridPositions: List<Offset>): Int? {
    val touchRadiusThreshold = 90f // Radius of touch hit-box in pixels
    
    for (i in gridPositions.indices) {
        val pos = gridPositions[i]
        
        // Calculate squared Euclidean distance
        val distSquare = (touch.x - pos.x) * (touch.x - pos.x) + 
                         (touch.y - pos.y) * (touch.y - pos.y)
                         
        if (distSquare <= touchRadiusThreshold * touchRadiusThreshold) {
            return i // Return index (0..8) of touched dot
        }
    }
    return null // Touch position is not on any dot
}
```

---

### 5. Synthesizer Audio Engine (`SoundManager.kt`)

#### 📌 Explanation for Students:
Instead of bundling large `.mp3` sound files into the app, we use Android's native hardware `ToneGenerator` to synthesize real-time synth frequencies on demand with zero latency.

#### 💻 Complete Kotlin Implementation:
```kotlin
object SoundManager {
    private var toneGenerator: ToneGenerator? = null

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 90)
        } catch (_: Exception) {}
    }

    // 1. Play unique pitch tone for each dot index (0..8)
    fun playDotBeep(dotIndex: Int) {
        val toneType = when (dotIndex % 9) {
            0 -> ToneGenerator.TONE_DTMF_1
            1 -> ToneGenerator.TONE_DTMF_2
            2 -> ToneGenerator.TONE_DTMF_3
            3 -> ToneGenerator.TONE_DTMF_4
            4 -> ToneGenerator.TONE_DTMF_5
            5 -> ToneGenerator.TONE_DTMF_6
            6 -> ToneGenerator.TONE_DTMF_7
            7 -> ToneGenerator.TONE_DTMF_8
            else -> ToneGenerator.TONE_DTMF_9
        }
        playTone(toneType, 80)
    }

    // 2. Play cheerful dual-tone chime on SUCCESS
    fun playSuccessSound() {
        CoroutineScope(Dispatchers.Default).launch {
            playTone(ToneGenerator.TONE_PROP_ACK, 120)
            delay(100L)
            playTone(ToneGenerator.TONE_DTMF_D, 140)
        }
    }

    // 3. Play low error buzz on FAIL
    fun playErrorSound() {
        CoroutineScope(Dispatchers.Default).launch {
            playTone(ToneGenerator.TONE_PROP_NACK, 150)
            delay(120L)
            playTone(ToneGenerator.TONE_SUP_ERROR, 200)
        }
    }

    private fun playTone(toneType: Int, durationMs: Int) {
        try {
            toneGenerator?.startTone(toneType, durationMs)
        } catch (_: Exception) {}
    }
}
```

---

## 📂 Complete Project Structure & File Guide

```text
PatternLock/
├── app/
│   ├── build.gradle.kts           # App-level dependencies, SDK versions, signing configs
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml # App manifest, permissions, activity registration
│       │   ├── java/game/all/patternlock/
│       │   │   ├── MainActivity.kt               # Entry Activity hosting Jetpack Compose UI
│       │   │   ├── audio/
│       │   │   │   └── SoundManager.kt           # Real-time ToneGenerator audio synthesizer
│       │   │   ├── logic/
│       │   │   │   └── PatternUtils.kt           # Pattern generator, intermediate dots & difficulty logic
│       │   │   ├── model/
│       │   │   │   ├── GameSettings.kt           # Settings data model (players, winning score, speed)
│       │   │   │   └── Player.kt                 # Player entity model (name, score, color, stats)
│       │   │   ├── ui/
│       │   │   │   ├── components/
│       │   │   │   │   ├── ConfettiEffect.kt     # Particle animation for victory celebration
│       │   │   │   │   ├── PatternCanvas.kt      # Interactive Canvas drawing 3x3 pattern lock
│       │   │   │   │   └── ScoreBoard.kt         # Horizontal live scoreboard card list
│       │   │   │   ├── screens/
│       │   │   │   │   ├── GameOverDialog.kt     # Match winner dialog & leaderboard table
│       │   │   │   │   ├── GamePlayScreen.kt     # Main battle screen layout & top headers
│       │   │   │   │   └── PlayerSetupScreen.kt  # Pre-game setup screen (1-8 players, names, score)
│       │   │   │   └── theme/
│       │   │   │       ├── Color.kt              # Neon color palette & player themes
│       │   │   │       ├── Theme.kt              # Material3 Dark Theme setup
│       │   │   │       └── Type.kt               # Typography definitions
│       │   │   └── viewmodel/
│       │   │       └── GameViewModel.kt          # MVVM StateFlow state manager & game phase controller
│       │   └── res/
│       │       ├── drawable/                     # Vector drawables (App icon background & foreground)
│       │       ├── mipmap-*/                     # Launcher icon mipmaps
│       │       └── values/                       # Strings, colors, XML themes
├── gradle/
│   └── libs.versions.toml         # Version Catalog for dependencies
├── build.gradle.kts               # Top-level root Gradle build file
├── key.properties                 # Keystore password configuration (git-ignored)
├── patternlock-release-key.jks   # Official Production Signing Keystore (git-ignored)
└── settings.gradle.kts            # Subproject inclusion & repository settings
```

---

## 🎓 Educational Guide: Understanding Android Studio & Architecture

### 1. Project-Level vs App-Level Files
- **`build.gradle.kts` (Root)**: Configures global plugins and repositories shared across all modules.
- **`app/build.gradle.kts`**: Defines module-specific settings like `applicationId`, `minSdk` (24), `targetSdk` (37), Compose features, and dependencies.
- **`libs.versions.toml`**: Android's modern **Version Catalog** file where all dependency versions (Compose, Lifecycle, Activity) are centralized.

### 2. Android Manifest (`AndroidManifest.xml`)
The blueprint of an Android app. Declares:
- System permissions (e.g. `<uses-permission android:name="android.permission.VIBRATE"/>`).
- App components (e.g. `MainActivity`) and launcher category filters.

### 3. MVVM Architecture & StateFlow
This project follows the **Model-View-ViewModel (MVVM)** design pattern:
- **Model**: Data structures (`Player`, `GameSettings`).
- **ViewModel (`GameViewModel.kt`)**: Holds game state in a read-only `StateFlow<GameUiState>`. Survives configuration changes (screen rotation).
- **View (`GamePlayScreen`, `PlayerSetupScreen`)**: Declarative Jetpack Compose UI that observes `uiState` via `.collectAsState()` and automatically recomposes when state updates.

### 4. Jetpack Compose & Custom Canvas
Instead of legacy XML layouts, UI is declared in Kotlin:
- **`PatternCanvas.kt`**: Uses Compose `Canvas` and `pointerInput` (`detectDragGestures`) to draw paths, glow effects, and animate step-by-step preview lines directly onto the screen buffer.

---

## 🛠️ How to Build & Run

### Prerequisites:
- **Android Studio** (2024.1+ / Ladybug / Koala / Jellyfish or newer)
- **JDK 11** or **JDK 17**
- **Android Device or Emulator** running Android 7.0+ (API 24+)

### Steps:
1. Clone the repository:
   ```bash
   git clone https://github.com/B-u-d-d-h-e-s-h/PatternLockApp-Multiplayer-Arena.git
   ```
2. Open the project folder in **Android Studio**.
3. Let Gradle sync dependencies.
4. Click **Run ▶️** to launch on your connected device or emulator!

---

## 📄 License
This project is created for educational and entertainment purposes under Codebreakers Technology.
