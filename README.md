# COMP2042 Software Maintenance Coursework — Snake (JavaFX)

## 1. GitHub
Repository URL: `(https://github.com/omark-22/comp2042-20773851-CW)`
---

## 2. Compilation Instructions

### Prerequisites
- **JDK 25** (verified with Oracle JDK 25.0.2; `pom.xml` compiles with `<maven.compiler.release>21</maven.compiler.release>`).
- **Maven Wrapper** (`mvnw.cmd` on Windows, `./mvnw` on macOS/Linux) — no separate system Maven installation or hardcoded local paths are required.
- **Internet connection** on the first build so Maven can download dependencies into `~/.m2/repository` (offline builds work afterward with `-o`).

### Dependencies (`pom.xml`)
- `org.openjfx:javafx-controls:25.0.1`
- `org.openjfx:javafx-fxml:25.0.1`
- `org.openjfx:javafx-graphics:25.0.1`
- `org.openjfx:javafx-media:25.0.1`
- `org.openjfx:javafx-base:25.0.1`
- Build plugins: `maven-compiler-plugin:3.13.0`, `javafx-maven-plugin:0.0.8`, `maven-shade-plugin:3.6.0`, `maven-javadoc-plugin:3.6.3`.

### Step-by-Step Build and Run Instructions (Eclipse + Maven)
1. Open Eclipse > File > Import > Maven > Existing Maven Projects, select the project folder, Finish.
2. Run > Run As > Maven build...
3. In Goals enter: `javafx:run`
4. Open the JRE tab, choose "Execution environment", scroll down and select `JavaSE-25 (jdk-25.0.2)`.
5. Click Apply, then Run.

### JUnit Test Plan & Observed `mvn test` Results
- **How to run tests:** Execute `./mvnw.cmd clean test` (or `mvn clean test`).
- **Observed `mvn test` result:**
  - `Tests run: 19, Failures: 0, Errors: 0, Skipped: 0` — **`BUILD SUCCESS`**.
- **Implemented JUnit 5 Test Classes (`src/test/java`):**
  - `com.comp2042.model.PositionAndDirectionTest` (3 tests)
  - `com.comp2042.model.SnakeTest` (7 tests)
  - `com.comp2042.model.ObstacleTest` (2 tests)
  - `com.comp2042.model.GameAndLevelTest` (3 tests)
  - `com.comp2042.factory.CoinFactoryAndStrategyTest` (2 tests)
  - `com.comp2042.service.HighScoreServiceTest` (2 tests)

---

## 3. Implemented and Working Properly

### How to Play
- **Controls:** Use the **Arrow keys** (or `WASD`) to steer the snake, `P` / `SPACE` to pause/resume, `R` / `TAB` to restart, `M` to mute audio, and `ESC` to return to the main menu.
- **Objective & Rules:** Eat coins to grow longer and earn points. Avoid colliding with solid walls, obstacles, or your own body—any collision ends the game.
- **Power-Up Coins:**
  - **Red / Gold Coin:** +5 pts / +15 pts.
  - **Blue Coin:** +5 pts and enables temporary border wrapping (`BORDER WRAP`).
  - **Rainbow Coin:** +5 pts and grants a temporary speed boost (`SPEED BOOST`).
  - **Silver Coin:** +5 pts and spawns additional obstacles (`OBSTACLE HAZARD`).
  - **Ghost Coin (`G`):** +10 pts and 6s immunity to walls, obstacles, and self-collision (`GHOST MODE`).
  - **Freeze Coin (`F`):** +10 pts and 6s slow-motion (`SLOW MOTION`, 0.55x speed).
  - **Shrink Coin (`S`):** +10 pts and trims up to 3 tail segments (`SHRINK TAIL`).

### Core Maintenance, Bug Fixes & SOLID Refactoring
- **Input Direction Bug Fix & Buffering:** Fixed the `DOWN` key validation bug in `GameController` and introduced `Direction.isOpposite(Direction)` with a 2-step `ArrayDeque` input queue (`MAX_INPUT_QUEUE = 2`) to prevent accidental 180-degree self-collisions on rapid key presses.
- **Obstacle & Spawn Bounds Fixes:** Fixed out-of-bounds obstacle coordinates in `Obstacle.newObstacles(...)`, added occupancy checks avoiding the snake and coin, and fixed `RainbowCoin` spawning.
- **Domain Decoupling (SRP & DIP):** Replaced `java.awt.Point` with an immutable Java `Position` record and `Direction` enum so `Snake`, `Obstacle`, `Coin`, and `Game` have zero AWT/Swing or JavaFX UI dependencies.
- **MVC Package Organisation:** Reorganized the flat `com.comp2042` package into cohesive packages: `constant`, `controller`, `event`, `factory`, `model`, `model.coin`, `service`, `strategy`, and `view`.
- **Strategy Pattern (`PowerUpStrategy`, OCP):** Replaced `instanceof` chains in `GameController` with polymorphic `PowerUpStrategy` implementations (`StandardCoinStrategy`, `BorderPassStrategy`, `SpeedBoostStrategy`, `SpawnObstaclesStrategy`, `GhostModeStrategy`, `FreezeSpeedStrategy`, `ShrinkSnakeStrategy`) executed via `PowerUpContext`. Adding a new power-up requires no changes to `GameController` or `Game`.
- **Factory Pattern (`CoinFactory`, `LevelFactory`):** Centralized coin roll selection and level construction, with dependency-injectable `Random` in `CoinFactory` for testability.
- **Observer Pattern (`GameEventListener`, `GameEventType`):** Decoupled `Game` lifecycle/scoring events from `AudioService` and `HighScoreService`, eliminating tight coupling between game state updates and side effects.
- **Classpath-Safe Resource Loading (`ResourceLoader` + `GameConstants`):** Replaced fragile file/path lookups with `ResourceLoader` classpath streams/URLs and centralized constants.

### Gameplay Extensions
- **3-Level Campaign & Classic Endless Modes (`GameMode`, `Level`, `LevelFactory`):**
  - Level 1: *Classic Grassland* (target score 40, 1.0x speed, open layout).
  - Level 2: *Stone Labyrinth* (target score 100, 1.15x speed, solid borders, symmetrical horizontal walls).
  - Level 3: *Speed Arena* (target score 180, 1.35x speed, solid borders, corner bunkers and gate pillars).
  - Smooth level transition banner (`SPACE` or `ENTER` to advance).
- **Selectable Difficulty Tiers (`Difficulty`):** `EASY` (7.0 FPS, border wrap by default), `NORMAL` (8.5 FPS, solid borders), and `HARD` (12.5 FPS, solid borders) selectable in `MainMenu.fxml`.
- **New Power-Up Coins:**
  - `GhostCoin` (`G`, 10 pts): 6s immunity to walls, obstacles, and self-collision with translucent snake rendering.
  - `FreezeCoin` (`F`, 10 pts): 6s slow-motion (`0.55x` speed factor) for tight maneuvering.
  - `ShrinkCoin` (`S`, 10 pts): Trims up to 3 tail segments while preserving `MIN_SNAKE_LENGTH = 2`.
- **Visual Features:**
  - Dark gradient theme with glassy rounded panels (`styling.css`, `game-modern.css`), animated menu title, and hover button scaling.
  - Procedural Canvas rendering: checkerboard board, rounded gradient snake with directional eyes, glowing/pulsing coin shapes (with hue-cycling `RainbowCoin`), and styled rounded obstacle tiles.
  - Power-up & gameplay cues: Ghost Mode translucency, Freeze blue board tint, Shrink/Obstacle flash, coin-pickup particle bursts with floating `+N` popups, score pop, death screen-shake/red flash, and slide-in Game Over overlay.
- **Pause Overlay, Power-Up HUD & Persistent High Score:**
  - `P` / `SPACE` pauses/resumes with an on-screen overlay; `R` / `TAB` restarts; `M` mutes audio; `ESC` returns to the main menu; `+` / `-` toggles fullscreen scaling.
  - Modern dark-themed `BorderPane` / `HBox` / `VBox` layout (`game-modern.css`) with a fixed-size centred board and top/side HUD panels displaying score, best score, level badge, active power-up countdown, and controls.
  - Persistent all-time high score (`HighScoreService` saved to `~/.comp2042_snake_highscore.dat`).

---

## 4. Implemented but Not Working Properly
- **Shaded JAR Direct Launch (`java -jar target/snake-javafx.jar`):** `pom.xml` sets `<mainClass>com.comp2042.Main</mainClass>` for both `javafx-maven-plugin` and `maven-shade-plugin`. Because `Main` extends `javafx.application.Application`, running `java -jar target/snake-javafx.jar` directly on JDK 25 without module-path flags can fail with `"JavaFX runtime components are missing"` unless launched via `./mvnw.cmd javafx:run` or `java -cp target/snake-javafx.jar com.comp2042.Launcher`.
- **Fullscreen Font Styling Reset:** In `GameController.handle(KeyEvent)`, pressing `+` or `-` calls `gameView.scaleToFullscreen(...)` (which sets `Font("Arial", 25 * fullScale)` on `gameOverLabel`/`gameWonLabel`) and immediately overwrites inline CSS `-fx-font-size` (`50` or `15`), while `pauseLabel`, `levelCompleteLabel`, and `powerUpLabel` retain fixed pixel font sizes rather than scaling proportionally.
- **Unchecked `Design.pdf` CLI Export:** `docs/Design.mmd` is complete and matches the codebase, but automated `npx @mermaid-js/mermaid-cli` PDF generation stalled in this environment (likely due to headless Chromium download/launch), so `Design.pdf` requires manual export from `docs/Design.mmd`.

---

## 5. Features Not Implemented
- **Full Scoreboard (Top-N List):** Only a single all-time best score is persisted (`HighScoreService`); a multi-entry top-N leaderboard was not implemented.
- **Custom Snake Colour Selection:** There is no UI or configuration option to change the snake's colour/skin.
- **UI/FX Integration Tests:** No TestFX or automated GUI tests were implemented for `GameView`, `ViewManager`, or `MainMenuController`.

---

## 6. New Java Classes

| Class / Interface / Enum | Purpose | File Path |
|---|---|---|
| `Launcher` | Non-`Application` entry point delegating to `Main` for IDE/JAR compatibility | `src/main/java/com/comp2042/Launcher.java` |
| `GameConstants` | Central constants for grid size, cell scaling, power-up duration, and resource paths | `src/main/java/com/comp2042/constant/GameConstants.java` |
| `GameEventListener` | Observer interface for decoupled game event handling | `src/main/java/com/comp2042/event/GameEventListener.java` |
| `GameEventType` | Enum of domain lifecycle and scoring events | `src/main/java/com/comp2042/event/GameEventType.java` |
| `CoinFactory` | Factory pattern class spawning standard and power-up coins | `src/main/java/com/comp2042/factory/CoinFactory.java` |
| `LevelFactory` | Factory pattern class constructing the 3 Campaign levels | `src/main/java/com/comp2042/factory/LevelFactory.java` |
| `Difficulty` | Enum defining Easy, Normal, and Hard speed/border presets | `src/main/java/com/comp2042/model/Difficulty.java` |
| `Direction` | Enum representing cardinal directions, deltas, rotation angles, and opposite checks | `src/main/java/com/comp2042/model/Direction.java` |
| `GameMode` | Enum selecting Campaign or Classic Endless mode | `src/main/java/com/comp2042/model/GameMode.java` |
| `GameState` | Enum representing discrete session lifecycle states | `src/main/java/com/comp2042/model/GameState.java` |
| `Level` | Immutable level definition (target score, speed multiplier, theme colors, walls) | `src/main/java/com/comp2042/model/Level.java` |
| `Position` | Immutable 2D grid coordinate record replacing `java.awt.Point` | `src/main/java/com/comp2042/model/Position.java` |
| `FreezeCoin` | Procedural cyan coin applying `FreezeSpeedStrategy` | `src/main/java/com/comp2042/model/coin/FreezeCoin.java` |
| `GhostCoin` | Procedural violet coin applying `GhostModeStrategy` | `src/main/java/com/comp2042/model/coin/GhostCoin.java` |
| `ShrinkCoin` | Procedural emerald coin applying `ShrinkSnakeStrategy` | `src/main/java/com/comp2042/model/coin/ShrinkCoin.java` |
| `AudioService` | Observer service playing coin sound effects with mute toggle | `src/main/java/com/comp2042/service/AudioService.java` |
| `HighScoreService` | Observer service persisting/loading the all-time high score | `src/main/java/com/comp2042/service/HighScoreService.java` |
| `PowerUpStrategy` | Strategy interface for polymorphic coin effects | `src/main/java/com/comp2042/strategy/PowerUpStrategy.java` |
| `PowerUpContext` | Context object passed to `PowerUpStrategy.apply` | `src/main/java/com/comp2042/strategy/PowerUpContext.java` |
| `BorderPassStrategy` | Strategy enabling border wrapping (`BlueCoin`) | `src/main/java/com/comp2042/strategy/BorderPassStrategy.java` |
| `FreezeSpeedStrategy` | Strategy slowing game tick rate (`FreezeCoin`) | `src/main/java/com/comp2042/strategy/FreezeSpeedStrategy.java` |
| `GhostModeStrategy` | Strategy enabling collision immunity (`GhostCoin`) | `src/main/java/com/comp2042/strategy/GhostModeStrategy.java` |
| `ShrinkSnakeStrategy` | Strategy trimming snake tail segments (`ShrinkCoin`) | `src/main/java/com/comp2042/strategy/ShrinkSnakeStrategy.java` |
| `SpawnObstaclesStrategy` | Strategy spawning grid obstacles (`SilverCoin`) | `src/main/java/com/comp2042/strategy/SpawnObstaclesStrategy.java` |
| `SpeedBoostStrategy` | Strategy increasing tick speed (`RainbowCoin`) | `src/main/java/com/comp2042/strategy/SpeedBoostStrategy.java` |
| `StandardCoinStrategy` | Default no-side-effect strategy (`Coin`, `GoldCoin`) | `src/main/java/com/comp2042/strategy/StandardCoinStrategy.java` |
| `ResourceLoader` | Classpath-safe loader for images, FXML, CSS, and audio | `src/main/java/com/comp2042/view/ResourceLoader.java` |
| `VisualEffectsManager` | 60 FPS particle bursts, floating `+N` popups, board flash/shake, and UI transitions | `src/main/java/com/comp2042/view/effects/VisualEffectsManager.java` |

---

## 7. Modified Java Classes

| Class | Original Location -> Current Location | What Changed & Why |
|---|---|---|
| `Main` | `com.comp2042.Main` | Added `getViewManager()` accessor and documented constructor; retains JavaFX `Application` entry point. |
| `Game` | `com.comp2042.Game` -> `com.comp2042.model.Game` | Expanded to manage `Difficulty`, `GameMode`, `Level` progression, `GameState`, timed power-up countdowns, `PowerUpContext` execution, and `GameEventListener` observer notifications. |
| `Snake` | `com.comp2042.Snake` -> `com.comp2042.model.Snake` | Decoupled from `java.awt.Point` using `Position` and `Direction`; added `ghostMode`, `shrink(int)`, `floorMod` border wrapping, and clean collision checks. |
| `Obstacle` | `com.comp2042.Obstacle` -> `com.comp2042.model.Obstacle` | Fixed out-of-bounds random generation bug, added occupancy checks against snake/coin, added `addObstacle(Position)` and `reset()` for level presets, and replaced `Point` with `Position`. |
| `Coin`, `BlueCoin`, `GoldCoin`, `RainbowCoin`, `SilverCoin` | `com.comp2042.*` -> `com.comp2042.model.coin.*` | Decoupled from `Point`/AWT, added safe free-cell spawning, attached `PowerUpStrategy` delegation, and added procedural rendering metadata (`getDisplayColorHex`, `getBadgeSymbol`). |
| `GameController` | `com.comp2042.GameController` -> `com.comp2042.controller.GameController` | Fixed `DOWN` direction validation bug; added `ArrayDeque` input queue, `GameState` pause/level transitions, `CoinFactory` spawning, `AudioService`/`HighScoreService` listener wiring, and keyboard shortcuts (`WASD`, `P`, `M`, `R`, `ESC`). |
| `MainMenuController` | `com.comp2042.MainMenuController` -> `com.comp2042.controller.MainMenuController` | Connected `Difficulty` and `GameMode` `ComboBox`es and `highScoreLabel` from `MainMenu.fxml`, and wired `BorderPane`/`HBox`/`VBox` modern GUI layout (`game-modern.css`) with `GameView`/`GameController` assembly on Start. |
| `GameView` | `com.comp2042.GameView` -> `com.comp2042.view.GameView` | Decoupled from AWT; procedural Canvas snake/coin/board/obstacle rendering; added `bestScoreLabel`, `levelLabel`, `snakeLengthLabel`, `powerUpProgressBar`, and `VisualEffectsManager` particle/shake/flash cues. |
| `ViewManager` | `com.comp2042.ViewManager` -> `com.comp2042.view.ViewManager` | Updated to load `MainMenu.fxml` via `ResourceLoader` and added `returnToMainMenu()` to refresh high scores when returning from a game. |

---

## 8. Unexpected Problems
- **Broken Maven Wrapper Distribution URL:** The starter `.mvn/wrapper/maven-wrapper.properties` pointed to an invalid URL (`.../apache-maven/3/apache-maven-3-bin.zip`), causing `./mvnw.cmd` to fail with `FileNotFoundException`. **Resolution:** Updated `distributionUrl` to Apache Maven `3.9.9` (`apache-maven-3.9.9-bin.zip`), enabling `./mvnw.cmd clean test`, `clean package`, `javafx:run`, and `javadoc:javadoc` to run cleanly.
- **JDK 25 Strict Javadoc (`doclint`) Warnings:** Running `maven-javadoc-plugin` with `<doclint>all</doclint>` and `<failOnWarnings>true</failOnWarnings>` flagged 56 warnings (`no main description` on `@return`-only comments, missing comments on `GameView` public fields, and implicit default constructors). **Resolution:** Added main descriptions, field Javadocs, and documented no-arg constructors where needed; `maven-javadoc-plugin:3.6.3` now builds `./Javadoc/index.html` with zero errors and zero warnings.
- **Mermaid CLI PDF Export Hang:** Attempting `npx @mermaid-js/mermaid-cli` to convert `docs/Design.mmd` into `Design.pdf` hung indefinitely in the terminal environment. **Resolution:** Preserved the verified `docs/Design.mmd` source and documented manual export (via [mermaid.live](https://mermaid.live) or VS Code Mermaid preview) to generate `Design.pdf`.
