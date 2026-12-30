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

## 🧠 Algorithms & Technical Logic

### 1. 3x3 Grid Coordinate & Intermediate Dot Algorithm (`PatternUtils.kt`)
In Android pattern locks, moving straight from dot A to dot C across an unvisited dot B automatically includes dot B first. The grid uses index positions `0..8` mapped to 3 rows and 3 columns:

$$\text{Row} = \lfloor \frac{\text{index}}{3} \rfloor, \quad \text{Col} = \text{index} \bmod 3$$

#### Intermediate Dot Resolution Matrix:
| From Dot | To Dot | Intermediate Dot Included |
| :---: | :---: | :---: |
| `0` | `2` (Top Row) | `1` |
| `3` | `5` (Middle Row) | `4` (Center) |
| `6` | `8` (Bottom Row) | `7` |
| `0` | `6` (Left Col) | `3` |
| `1` | `7` (Center Col) | `4` (Center) |
| `2` | `8` (Right Col) | `5` |
| `0` | `8` (Main Diagonal) | `4` (Center) |
| `2` | `6` (Anti-Diagonal) | `4` (Center) |

```kotlin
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
```

---

### 2. Random Pattern Generation Algorithm
The generator generates valid, non-repeating paths of target length (between 4 and 8 dots) respecting intermediate node insertions:

1. Pick a random starting dot $S \in \{0, \dots, 8\}$.
2. Query available unvisited neighbors $N$.
3. Check if connecting to $N$ passes over an unvisited intermediate dot $I$.
4. If $I$ is unvisited and fits within target length, append $I$ then $N$; otherwise connect directly to $N$.
5. If a dead end is reached, backtrack or restart generation.

---

### 3. Dynamic Difficulty & Penalty Scaling Algorithm
Pattern length increases based on max player score and wrong attempt penalties:

$$\text{TargetLength} = \text{Clamp}\left(\text{BaseLength}(\text{MaxScore}) + \text{WrongAttemptsBonus}, \, 4, \, 8\right)$$

- **Level 1 (0–19 pts)**: 4 dots base
- **Level 2 (20–39 pts)**: 5 dots base
- **Level 3 (40–59 pts)**: 6 dots base
- **Level 4 (60–79 pts)**: 7 dots base
- **Level 5 (80+ pts)**: 8 dots base (Master Stage)
- **Penalty**: Each incorrect pattern adds **+1 Dot penalty** to upcoming rounds!

---

### 4. Touch & Gesture Recognition Algorithm (`PatternCanvas.kt`)
Calculates Euclidean distance squared between touch coordinate $(x_t, y_t)$ and dot center position $(x_d, y_d)$:

$$d^2 = (x_t - x_d)^2 + (y_t - y_d)^2$$

If $d^2 \le r_{\text{threshold}}^2$, the dot is registered as touched.

---

### 5. Synthesizer Audio Engine (`SoundManager.kt`)
Uses `android.media.ToneGenerator` to synthesize real-time audio beeps:
- **Dot Touches**: Pitch-mapped DTMF frequencies (`TONE_DTMF_1` through `TONE_DTMF_9`).
- **Preview Beeps**: High synth pulses (`TONE_PROP_BEEP`).
- **Success Chime**: Positive dual-tone sequence (`TONE_PROP_ACK`).
- **Error Buzz**: Low frequency error buzz (`TONE_PROP_NACK`).
- **Victory Fanfare**: Arpeggio audio tone sequence.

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
