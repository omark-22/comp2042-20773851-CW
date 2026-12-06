# COMP2042 Software Maintenance Coursework: Snake (JavaFX)

## 1. GitHub
Repository URL: https://github.com/omark-22/comp2042-20773851-CW
---

## 2. Compilation Instructions

### Prerequisites
- **JDK 25:** Tested on Oracle JDK 25.0.2 (`pom.xml` sets `<maven.compiler.release>21</maven.compiler.release>`).
- **Maven Wrapper:** `mvnw.cmd` (Windows) and `./mvnw` (macOS/Linux) are included in the project root, so no separate Maven installation or local path setup is required.
- **Dependencies (`pom.xml`):** JavaFX 25.0.1 (`javafx-controls`, `javafx-fxml`, `javafx-graphics`, `javafx-media`, `javafx-base`), JUnit 5, `maven-compiler-plugin` 3.13.0, `javafx-maven-plugin` 0.0.8, `maven-shade-plugin` 3.6.0, and `maven-javadoc-plugin` 3.6.3. Internet access is needed on the first build to download dependencies.

### Building and Running in Eclipse
1. Open Eclipse > File > Import > Maven > Existing Maven Projects, select the project folder, Finish.
2. Run > Run As > Maven build...
3. In Goals enter: `javafx:run`
4. Open the JRE tab, choose "Execution environment", scroll down and select `JavaSE-25 (jdk-25.0.2)`.
5. Click Apply, then Run.

### Running Unit Tests
Run `./mvnw.cmd clean test` (or `mvn clean test` in Eclipse) to execute the JUnit 5 test suite.

- **Latest test run:** `Tests run: 19, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`)
- **Test classes (`src/test/java`):**
  - `com.comp2042.model.PositionAndDirectionTest` (3 tests)
  - `com.comp2042.model.SnakeTest` (7 tests)
  - `com.comp2042.model.ObstacleTest` (2 tests)
  - `com.comp2042.model.GameAndLevelTest` (3 tests)
  - `com.comp2042.factory.CoinFactoryAndStrategyTest` (2 tests)
  - `com.comp2042.service.HighScoreServiceTest` (2 tests)

---

## 3. Implemented and Working Properly

### How to Play
- **Controls:** Arrow keys or `WASD` to steer, `P` or `SPACE` to pause/resume, `R` or `TAB` to restart, `M` to mute audio, `ESC` to return to the main menu, and `+` / `-` to toggle fullscreen scaling.
- **Rules:** Eat coins to grow longer and earn points. Hitting solid walls, obstacles, or your own body ends the game.
- **Coins & Power-Ups:**
  - **Red Coin:** +5 points.
  - **Gold Coin:** +15 points.
  - **Blue Coin:** +5 points and lets the snake wrap through screen edges (`BORDER WRAP`).
  - **Rainbow Coin:** +5 points and temporarily increases movement speed (`SPEED BOOST`).
  - **Silver Coin:** +5 points and spawns extra obstacles on the grid (`OBSTACLE HAZARD`).
  - **Ghost Coin (`G`):** +10 points and gives 6 seconds of immunity to walls, obstacles, and self-collision (`GHOST MODE`).
  - **Freeze Coin (`F`):** +10 points and slows game speed to 0.55x for 6 seconds (`SLOW MOTION`).
  - **Shrink Coin (`S`):** +10 points and removes up to 3 tail segments (`SHRINK TAIL`).

### Maintenance, Bug Fixes & Refactoring
- **Input Queue & Direction Fix:** Fixed the `DOWN` key validation bug in `GameController` and added a 2-step `ArrayDeque` input queue (`MAX_INPUT_QUEUE = 2`) with `Direction.isOpposite(...)`. This stops rapid double key presses within a single game tick from reversing the snake 180 degrees into itself.
- **Obstacle & Coin Spawning Fixes:** Fixed out-of-bounds obstacle generation in `Obstacle.newObstacles(...)`, added occupancy checks so obstacles and coins do not spawn on top of the snake, and fixed `RainbowCoin` spawning.
- **Removing AWT Dependencies (SRP & DIP):** Replaced `java.awt.Point` with an immutable `Position` record and `Direction` enum so `Snake`, `Obstacle`, `Coin`, and `Game` have no AWT or JavaFX imports.
- **Package Structure:** Split the original flat `com.comp2042` package into `constant`, `controller`, `event`, `factory`, `model`, `model.coin`, `service`, `strategy`, and `view`.
- **Strategy Pattern (`PowerUpStrategy`, OCP):** Replaced the `instanceof` checks in `GameController` with separate `PowerUpStrategy` implementations (`StandardCoinStrategy`, `BorderPassStrategy`, `SpeedBoostStrategy`, `SpawnObstaclesStrategy`, `GhostModeStrategy`, `FreezeSpeedStrategy`, `ShrinkSnakeStrategy`) executed via `PowerUpContext`. New coin effects can be added without modifying `GameController` or `Game`.
- **Factory Pattern (`CoinFactory`, `LevelFactory`):** Moved coin selection and level construction into dedicated factories, passing a `Random` instance into `CoinFactory` so tests stay deterministic.
- **Observer Pattern (`GameEventListener`, `GameEventType`):** Decoupled `Game` scoring and lifecycle events from `AudioService` and `HighScoreService`.
- **Classpath Resource Loading (`ResourceLoader`, `GameConstants`):** Replaced hardcoded path strings with classpath lookups in `ResourceLoader` and moved shared numbers/paths into `GameConstants`.

### Extensions & UI Updates
- **Campaign & Classic Modes (`GameMode`, `Level`, `LevelFactory`):** Added a 3-level Campaign mode alongside Classic Endless mode:
  - Level 1 (*Classic Grassland*): Target score 40, 1.0x speed, open layout.
  - Level 2 (*Stone Labyrinth*): Target score 100, 1.15x speed, solid borders, horizontal walls.
  - Level 3 (*Speed Arena*): Target score 180, 1.35x speed, solid borders, corner bunkers and gate pillars.
- **Difficulty Presets (`Difficulty`):** Added `EASY` (7.0 FPS, border wrap enabled), `NORMAL` (8.5 FPS, solid borders), and `HARD` (12.5 FPS, solid borders) in `MainMenu.fxml`.
- **New Power-Up Coins:** Implemented `GhostCoin`, `FreezeCoin`, and `ShrinkCoin` (keeping a minimum snake length of `MIN_SNAKE_LENGTH = 2`).
- **Modern Layout & Canvas Visuals:** Updated the game screen (`MainMenuController`, `game-modern.css`) to use a `BorderPane` / `HBox` / `VBox` layout with a fixed-size centred play area surrounded by panels for score, best score, level, snake length, active power-up timers, and controls. Updated `GameView` and `VisualEffectsManager` to draw the board, snake, coins, obstacles, particle bursts, floating `+N` score popups, and death screen-shake/flash effects directly on the canvas.
- **Persistent High Score:** Added `HighScoreService` to save and load the best score from `~/.comp2042_snake_highscore.dat`.

---

## 4. Implemented but Not Working Properly
- **Direct JAR Execution (`java -jar target/snake-javafx.jar`):** `pom.xml` sets `<mainClass>com.comp2042.Main</mainClass>` for both `javafx-maven-plugin` and `maven-shade-plugin`. Because `Main` extends `javafx.application.Application`, running `java -jar target/snake-javafx.jar` directly on JDK 25 without module-path flags fails with `"JavaFX runtime components are missing"`. Launching via `./mvnw.cmd javafx:run` or `java -cp target/snake-javafx.jar com.comp2042.Launcher` runs normally.
- **Fullscreen Font Scaling:** Pressing `+` or `-` in `GameController.handle(KeyEvent)` calls `gameView.scaleToFullscreen(...)`, which resets the font size on `gameOverLabel` and `gameWonLabel`, while `pauseLabel`, `levelCompleteLabel`, and `powerUpLabel` stay at fixed pixel sizes instead of scaling with the window.

---

## 5. Features Not Implemented
- **Top-N Scoreboard:** `HighScoreService` only saves a single all-time best score rather than a ranked list of multiple runs.
- **Snake Colour Selection:** There is no menu setting to change the snake's colour or skin.
- **Automated GUI Tests:** JUnit tests only cover non-UI classes (`model`, `factory`, `service`, `strategy`); no TestFX tests were added for `GameView`, `ViewManager`, or `MainMenuController`.

---

## 6. New Java Classes

| Class / Interface / Enum | Purpose | File Path |
|---|---|---|
| `Launcher` | Non-`Application` entry point calling `Main` for IDE and JAR launches | `src/main/java/com/comp2042/Launcher.java` |
| `GameConstants` | Shared constants for grid dimensions, scaling, power-up timers, and asset paths | `src/main/java/com/comp2042/constant/GameConstants.java` |
| `GameEventListener` | Observer interface for handling game events | `src/main/java/com/comp2042/event/GameEventListener.java` |
| `GameEventType` | Enum of game lifecycle and scoring events | `src/main/java/com/comp2042/event/GameEventType.java` |
| `CoinFactory` | Factory class for spawning standard and power-up coins | `src/main/java/com/comp2042/factory/CoinFactory.java` |
| `LevelFactory` | Factory class building the 3 Campaign levels | `src/main/java/com/comp2042/factory/LevelFactory.java` |
| `Difficulty` | Enum defining Easy, Normal, and Hard speed/border presets | `src/main/java/com/comp2042/model/Difficulty.java` |
| `Direction` | Enum for movement directions, coordinate deltas, rotation angles, and opposite checks | `src/main/java/com/comp2042/model/Direction.java` |
| `GameMode` | Enum selecting Campaign or Classic Endless mode | `src/main/java/com/comp2042/model/GameMode.java` |
| `GameState` | Enum tracking running, paused, level-complete, game-over, and won states | `src/main/java/com/comp2042/model/GameState.java` |
| `Level` | Level configuration object (target score, speed multiplier, colours, wall layout) | `src/main/java/com/comp2042/model/Level.java` |
| `Position` | Immutable 2D grid coordinate record replacing `java.awt.Point` | `src/main/java/com/comp2042/model/Position.java` |
| `FreezeCoin` | Cyan coin applying `FreezeSpeedStrategy` | `src/main/java/com/comp2042/model/coin/FreezeCoin.java` |
| `GhostCoin` | Violet coin applying `GhostModeStrategy` | `src/main/java/com/comp2042/model/coin/GhostCoin.java` |
| `ShrinkCoin` | Emerald coin applying `ShrinkSnakeStrategy` | `src/main/java/com/comp2042/model/coin/ShrinkCoin.java` |
| `AudioService` | Event listener that plays coin sound effects and handles muting | `src/main/java/com/comp2042/service/AudioService.java` |
| `HighScoreService` | Event listener that saves and loads the best score | `src/main/java/com/comp2042/service/HighScoreService.java` |
| `PowerUpStrategy` | Strategy interface for coin power-up effects | `src/main/java/com/comp2042/strategy/PowerUpStrategy.java` |
| `PowerUpContext` | Context wrapper passed into `PowerUpStrategy.apply` | `src/main/java/com/comp2042/strategy/PowerUpContext.java` |
| `BorderPassStrategy` | Strategy enabling border wrapping (`BlueCoin`) | `src/main/java/com/comp2042/strategy/BorderPassStrategy.java` |
| `FreezeSpeedStrategy` | Strategy slowing game tick speed (`FreezeCoin`) | `src/main/java/com/comp2042/strategy/FreezeSpeedStrategy.java` |
| `GhostModeStrategy` | Strategy enabling collision immunity (`GhostCoin`) | `src/main/java/com/comp2042/strategy/GhostModeStrategy.java` |
| `ShrinkSnakeStrategy` | Strategy trimming snake tail segments (`ShrinkCoin`) | `src/main/java/com/comp2042/strategy/ShrinkSnakeStrategy.java` |
| `SpawnObstaclesStrategy` | Strategy spawning extra grid obstacles (`SilverCoin`) | `src/main/java/com/comp2042/strategy/SpawnObstaclesStrategy.java` |
| `SpeedBoostStrategy` | Strategy increasing game tick speed (`RainbowCoin`) | `src/main/java/com/comp2042/strategy/SpeedBoostStrategy.java` |
| `StandardCoinStrategy` | Default no-effect strategy (`Coin`, `GoldCoin`) | `src/main/java/com/comp2042/strategy/StandardCoinStrategy.java` |
| `ResourceLoader` | Classpath loader for FXML, CSS, images, and audio files | `src/main/java/com/comp2042/view/ResourceLoader.java` |
| `VisualEffectsManager` | Handles particle bursts, floating score text, screen shake, and flash overlays | `src/main/java/com/comp2042/view/effects/VisualEffectsManager.java` |

---

## 7. Modified Java Classes

| Class | Original Location -> Current Location | What Changed & Why |
|---|---|---|
| `Main` | `com.comp2042.Main` | Added `getViewManager()` accessor and constructor Javadoc while keeping the JavaFX `Application` entry point. |
| `Game` | `com.comp2042.Game` -> `com.comp2042.model.Game` | Updated to handle `Difficulty`, `GameMode`, `Level` progression, `GameState`, power-up countdown timers, `PowerUpContext` execution, and `GameEventListener` notifications. |
| `Snake` | `com.comp2042.Snake` -> `com.comp2042.model.Snake` | Replaced `java.awt.Point` with `Position` and `Direction`; added `ghostMode`, `shrink(int)`, `floorMod` border wrapping, and collision checks. |
| `Obstacle` | `com.comp2042.Obstacle` -> `com.comp2042.model.Obstacle` | Fixed out-of-bounds random generation, added snake/coin occupancy checks, added `addObstacle(Position)` and `reset()` for level walls, and replaced `Point` with `Position`. |
| `Coin`, `BlueCoin`, `GoldCoin`, `RainbowCoin`, `SilverCoin` | `com.comp2042.*` -> `com.comp2042.model.coin.*` | Removed AWT `Point` usage, added safe free-cell spawning, delegated effects to `PowerUpStrategy`, and added hex colours and badge symbols for canvas rendering. |
| `GameController` | `com.comp2042.GameController` -> `com.comp2042.controller.GameController` | Fixed the `DOWN` direction validation bug; added `ArrayDeque` input buffering, `GameState` pause/level transitions, `CoinFactory` spawning, `AudioService`/`HighScoreService` listener registration, and extra keyboard shortcuts. |
| `MainMenuController` | `com.comp2042.MainMenuController` -> `com.comp2042.controller.MainMenuController` | Wired `Difficulty` and `GameMode` selectors and `highScoreLabel` from `MainMenu.fxml`, and built the `BorderPane`/`HBox`/`VBox` game screen layout (`game-modern.css`) on Start. |
| `GameView` | `com.comp2042.GameView` -> `com.comp2042.view.GameView` | Replaced AWT dependencies with custom canvas drawing for the board, snake, coins, and obstacles, and added HUD labels and `VisualEffectsManager` animations. |
| `ViewManager` | `com.comp2042.ViewManager` -> `com.comp2042.view.ViewManager` | Updated to load `MainMenu.fxml` through `ResourceLoader` and added `returnToMainMenu()` to refresh the displayed high score when returning from a game. |

---

## 8. Unexpected Problems
- **Running the project in Eclipse on newer JDKs:** The project refused to launch in Eclipse initially due to JavaFX runtime version mismatches on JDK 26. **Resolution:** Switched the Maven build JRE execution environment to `JavaSE-25 (jdk-25.0.2)` and added a non-`Application` `Launcher` class.
- **Starter CSS `@font-face` path warning:** The original stylesheet referenced `resources/views/res/...`, which failed to resolve once Maven copied `src/main/resources` to the classpath root. **Resolution:** Updated the `@font-face` paths and routed asset loading through `ResourceLoader`.