package com.comp2042.view;

import com.comp2042.constant.GameConstants;
import com.comp2042.model.Game;
import com.comp2042.model.GameMode;
import com.comp2042.model.GameState;
import com.comp2042.model.Level;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Position;
import com.comp2042.model.Snake;
import com.comp2042.model.coin.Coin;
import com.comp2042.service.HighScoreService;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles JavaFX Canvas rendering, sprite rotation, procedural power-up coins,
 * level themes, pause/power-up HUD overlays, and fullscreen scaling.
 */
public class GameView {

    public Canvas gridCanvas;
    public GraphicsContext gc;

    public Label gameOverLabel;
    public Label gameWonLabel;
    public Label levelCompleteLabel;
    public Label pauseLabel;
    public Label powerUpLabel;
    public Label scoreLabel;
    /** HUD label displaying the persisted all-time best score. */
    public Label bestScoreLabel;
    /** HUD badge displaying the current level or mode. */
    public Label levelLabel;
    /** HUD label displaying the snake's current length. */
    public Label snakeLengthLabel;
    /** Progress bar showing remaining duration for timed power-ups. */
    public javafx.scene.control.ProgressBar powerUpProgressBar;
    private boolean gameOverVis = false;
    private boolean gameWonVis = false;

    private final Game game;
    private final HighScoreService highScoreService;
    private double initX;
    private double initY;
    private double fullScale = 1.0;
    private boolean fullsize = false;

    private final ImageView imageHead;
    private final ImageView imageBody;
    private final ImageView imageTurn;
    private final ImageView imageTail;
    private final Map<String, Image> coinImageCache = new HashMap<>();
    private Snake lastSnake;

    /**
     * Constructs a {@code GameView} bound to the given {@link Game} model and {@link HighScoreService}.
     *
     * @param game             active game instance
     * @param highScoreService high score service for HUD best score display
     */
    public GameView(Game game, HighScoreService highScoreService) {
        this.game = game;
        this.highScoreService = highScoreService;
        this.imageHead = new ImageView(ResourceLoader.loadImage(GameConstants.RES_BASE_PATH + "snakehead.png"));
        this.imageBody = new ImageView(ResourceLoader.loadImage(GameConstants.RES_BASE_PATH + "snakebody.png"));
        this.imageTurn = new ImageView(ResourceLoader.loadImage(GameConstants.RES_BASE_PATH + "snaketurnleft.png"));
        this.imageTail = new ImageView(ResourceLoader.loadImage(GameConstants.RES_BASE_PATH + "snaketail.png"));
    }

    /**
     * Constructs a {@code GameView} with a default {@link HighScoreService}.
     *
     * @param game active game instance
     */
    public GameView(Game game) {
        this(game, new HighScoreService());
    }

    /**
     * Initializes the canvas and overlay labels for the gameplay scene.
     *
     * @param scene    target gameplay scene
     * @param snake    initial snake
     * @param coin     initial coin
     * @param obstacle initial obstacles
     */
    public void makeScene(Scene scene, Snake snake, Coin coin, Obstacle obstacle) {
        double boardWidth = game.getWidth() * game.getMultiplier();
        double boardHeight = game.getHeight() * game.getMultiplier();
        gridCanvas = new Canvas(boardWidth, boardHeight);
        initX = boardWidth;
        initY = boardHeight;
        gc = gridCanvas.getGraphicsContext2D();
        drawGrid(coin, snake, obstacle, gc);

        String css = ResourceLoader.getResourceExternalForm(GameConstants.STYLESHEET);

        gameOverLabel = new Label("GAME OVER\nPress R to Restart  |  ESC: Menu");
        gameOverLabel.setId("gameOverLabel");
        gameOverLabel.getStyleClass().addAll("overlay-card", "overlay-danger");
        gameOverLabel.setVisible(false);

        gameWonLabel = new Label("YOU WON!\nPress R to Play Again  |  ESC: Menu");
        gameWonLabel.setId("gameWonLabel");
        gameWonLabel.getStyleClass().addAll("overlay-card", "overlay-success");
        gameWonLabel.setVisible(false);

        levelCompleteLabel = new Label("LEVEL COMPLETE!\nPress SPACE for Next Level");
        levelCompleteLabel.getStyleClass().addAll("overlay-card", "overlay-success");
        levelCompleteLabel.setVisible(false);

        pauseLabel = new Label("PAUSED\nPress P or SPACE to Resume\nR: Restart  |  ESC: Menu");
        pauseLabel.getStyleClass().add("overlay-card");
        pauseLabel.setVisible(false);

        powerUpLabel = new Label("None");
        powerUpLabel.getStyleClass().add("powerup-chip");
        powerUpLabel.setVisible(true);

        powerUpProgressBar = new javafx.scene.control.ProgressBar(0.0);
        powerUpProgressBar.getStyleClass().add("powerup-bar");
        powerUpProgressBar.setMaxWidth(Double.MAX_VALUE);
        powerUpProgressBar.setVisible(false);

        scoreLabel = new Label(String.valueOf(game.getScorePoints()));
        scoreLabel.setId("scoreLabel");
        scoreLabel.getStyleClass().add("stat-value");
        scoreLabel.setVisible(true);

        int best = Math.max(game.getScorePoints(), highScoreService != null ? highScoreService.getHighScore() : 0);
        bestScoreLabel = new Label(String.valueOf(best));
        bestScoreLabel.getStyleClass().add("stat-subvalue");

        snakeLengthLabel = new Label(String.valueOf(snake.getLength()));
        snakeLengthLabel.getStyleClass().add("stat-subvalue");

        levelLabel = new Label(formatLevelText());
        levelLabel.getStyleClass().add("level-badge");
    }

    /**
     * Backward-compatible scene initialization helper.
     *
     * @param scene target scene
     * @param snake initial snake
     * @param coin  initial coin
     */
    public void makeScene(Scene scene, Snake snake, Coin coin) {
        makeScene(scene, snake, coin, null);
    }

    /**
     * Toggles fullscreen scaling while maintaining aspect ratio and redrawing the grid.
     *
     * @param fullScreen   {@code true} to enter fullscreen, {@code false} to restore windowed size
     * @param primaryStage gameplay stage
     * @param obstacle     obstacle manager
     * @param snake        current snake
     * @param coin         current coin
     */
    public void scaleToFullscreen(boolean fullScreen, Stage primaryStage, Obstacle obstacle, Snake snake, Coin coin) {
        primaryStage.setFullScreen(fullScreen);

        double xScaling = Screen.getPrimary().getVisualBounds().getHeight() / initY;
        double yScaling = Screen.getPrimary().getVisualBounds().getWidth() / initX;

        if (fullScreen && !fullsize) {
            fullScale = Math.min(xScaling, yScaling);
            gridCanvas.setWidth(initX * fullScale);
            gridCanvas.setHeight(initY * fullScale);
            fullsize = true;
        } else if (!fullScreen) {
            fullScale = 1.0;
            gridCanvas.setWidth(initX);
            gridCanvas.setHeight(initY);
            fullsize = false;
        }

        gameOverLabel.setFont(new Font("Arial", 25 * fullScale));
        gameWonLabel.setFont(new Font("Arial", 25 * fullScale));
        drawGrid(coin, snake, obstacle, gc);
    }

    /**
     * Renders the themed background, subtle grid lines, coin, snake segments, and obstacles.
     *
     * @param coin     active coin
     * @param snake    active snake
     * @param obstacle active obstacles (may be null)
     * @param gc       graphics context
     */
    public void drawGrid(Coin coin, Snake snake, Obstacle obstacle, GraphicsContext gc) {
        this.lastSnake = snake;
        double cellSize = game.getMultiplier() * fullScale;
        Level level = game.getCurrentLevel();
        gc.setFill(Color.web(level.getBoardColorHex()));
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        if (coin != null) {
            drawCoin(coin, cellSize);
        }

        gc.save();
        if (snake.isGhostMode()) {
            gc.setGlobalAlpha(0.55);
        }
        List<Position> body = snake.getBody();
        for (int i = 0; i < body.size(); i++) {
            drawBodySegment(snake, body, i, cellSize);
        }

        drawHead(snake, cellSize);
        gc.restore();

        if (obstacle != null) {
            gc.setFill(Color.web(level.getObstacleColorHex()));
            for (Position point : obstacle.getObstacles()) {
                gc.fillRect(point.x() * cellSize, point.y() * cellSize, cellSize, cellSize);
            }
        }
    }

    private void drawCoin(Coin coin, double cellSize) {
        String imagePath = coin.getImagePath();
        double x = coin.getPos().x() * cellSize;
        double y = coin.getPos().y() * cellSize;
        double coinSize = Math.max(1.0, cellSize - 3.0 * fullScale);

        if (imagePath != null) {
            Image coinImg = getCachedImage(imagePath);
            gc.drawImage(coinImg, x, y, coinSize, coinSize);
        } else {
            gc.setFill(Color.web(coin.getDisplayColorHex()));
            gc.fillOval(x + 1.5 * fullScale, y + 1.5 * fullScale, coinSize, coinSize);
            gc.setStroke(Color.WHITE);
            gc.setLineWidth(1.5 * fullScale);
            gc.strokeOval(x + 1.5 * fullScale, y + 1.5 * fullScale, coinSize, coinSize);
            String symbol = coin.getBadgeSymbol();
            if (!symbol.isEmpty()) {
                gc.setFill(Color.WHITE);
                gc.setFont(new Font("Arial", Math.max(9.0, cellSize * 0.55)));
                gc.fillText(symbol, x + cellSize * 0.30, y + cellSize * 0.68);
            }
        }
    }

    private Image getCachedImage(String path) {
        return coinImageCache.computeIfAbsent(path, ResourceLoader::loadImage);
    }

    private void drawHead(Snake snake, double cellSize) {
        Image rotatedImage = rotateSprite(imageHead, snake.getSnakeDir());
        Position head = snake.getHead();
        gc.drawImage(rotatedImage, head.x() * cellSize, head.y() * cellSize, cellSize, cellSize);
    }

    private void drawBodySegment(Snake snake, List<Position> body, int index, double cellSize) {
        Position current = body.get(index);
        Image rotatedImage;

        if (body.size() <= 1) {
            rotatedImage = rotateSprite(imageTail, snake.getSnakeDir());
        } else if (index == 0) {
            Position next = body.get(1);
            int tailAngle = computeAngleToNeighbor(current, next);
            rotatedImage = rotateSprite(imageTail, tailAngle);
        } else {
            Position prev = body.get(index - 1);
            Position next = (index == body.size() - 1) ? snake.getHead() : body.get(index + 1);
            int dx1 = wrapDelta(prev.x() - current.x(), game.getWidth());
            int dy1 = wrapDelta(prev.y() - current.y(), game.getHeight());
            int dx2 = wrapDelta(next.x() - current.x(), game.getWidth());
            int dy2 = wrapDelta(next.y() - current.y(), game.getHeight());

            if (dx1 + dx2 == 0 && dy1 + dy2 == 0) {
                int straightAngle = (dy1 == 0) ? 270 : 0;
                rotatedImage = rotateSprite(imageBody, straightAngle);
            } else {
                int turnAngle = computeTurnAngle(dx1, dy1, dx2, dy2);
                rotatedImage = rotateSprite(imageTurn, turnAngle);
            }
        }

        gc.drawImage(rotatedImage, current.x() * cellSize, current.y() * cellSize, cellSize, cellSize);
    }

    private int wrapDelta(int delta, int max) {
        if (delta > 1) {
            return delta - max;
        }
        if (delta < -1) {
            return delta + max;
        }
        return delta;
    }

    private int computeAngleToNeighbor(Position from, Position to) {
        int dx = wrapDelta(to.x() - from.x(), game.getWidth());
        int dy = wrapDelta(to.y() - from.y(), game.getHeight());
        if (dy < 0) {
            return 0;
        }
        if (dy > 0) {
            return 180;
        }
        if (dx < 0) {
            return 270;
        }
        return 90;
    }

    private int computeTurnAngle(int dx1, int dy1, int dx2, int dy2) {
        int sx = dx1 + dx2;
        int sy = dy1 + dy2;
        if (sx > 0 && sy < 0) {
            return 180;
        }
        if (sx > 0 && sy > 0) {
            return 270;
        }
        if (sx < 0 && sy < 0) {
            return 90;
        }
        return 0;
    }

    private Image rotateSprite(ImageView view, int angle) {
        view.setRotate(angle);
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        return view.snapshot(params, null);
    }

    /**
     * Updates visibility of the Game Over label based on snake state.
     *
     * @param snake active snake
     */
    public void gameOver(Snake snake) {
        if (snake.isDead() && !gameOverVis) {
            gameOverVis = true;
            gameOverLabel.setVisible(true);
        } else if (!snake.isDead() && gameOverVis) {
            gameOverLabel.setVisible(false);
            gameOverVis = false;
        }
    }

    /**
     * Updates visibility of the You Won and Level Complete banners based on game state.
     */
    public void gameWon() {
        if (game.gameWon() && !gameWonVis) {
            gameWonVis = true;
            gameWonLabel.setVisible(true);
        } else if (!game.gameWon() && gameWonVis) {
            gameWonVis = false;
            gameWonLabel.setVisible(false);
        }
        if (levelCompleteLabel != null) {
            levelCompleteLabel.setVisible(game.getState() == GameState.LEVEL_COMPLETE);
        }
    }

    /**
     * Refreshes pause overlay visibility and active power-up HUD indicator.
     */
    public void updateOverlays() {
        if (pauseLabel != null) {
            pauseLabel.setVisible(game.getState() == GameState.PAUSED);
        }
        if (powerUpLabel != null) {
            String effect = game.getActivePowerUpName();
            if (effect != null && !effect.isEmpty()) {
                double remaining = game.getPowerUpRemainingSeconds();
                String text = remaining > 0.0
                        ? String.format("%s (%.1fs)", effect, remaining)
                        : effect;
                powerUpLabel.setText(text);
                if (powerUpProgressBar != null) {
                    if (remaining > 0.0) {
                        powerUpProgressBar.setProgress(Math.min(1.0, remaining / GameConstants.POWERUP_DURATION_SECONDS));
                        powerUpProgressBar.setVisible(true);
                    } else {
                        powerUpProgressBar.setVisible(false);
                    }
                }
            } else {
                powerUpLabel.setText("None");
                if (powerUpProgressBar != null) {
                    powerUpProgressBar.setVisible(false);
                }
            }
            powerUpLabel.setVisible(true);
        }
    }

    /**
     * Refreshes the score, best score, and level HUD label.
     */
    public void updateScoreLabel() {
        scoreLabel.setText(String.valueOf(game.getScorePoints()));
        if (bestScoreLabel != null) {
            int best = Math.max(game.getScorePoints(), highScoreService != null ? highScoreService.getHighScore() : 0);
            bestScoreLabel.setText(String.valueOf(best));
        }
        if (levelLabel != null) {
            levelLabel.setText(formatLevelText());
        }
        if (snakeLengthLabel != null && lastSnake != null) {
            snakeLengthLabel.setText(String.valueOf(lastSnake.getLength()));
        }
        updateOverlays();
    }

    private String formatLevelText() {
        if (game.getMode() == GameMode.CAMPAIGN) {
            Level lvl = game.getCurrentLevel();
            return String.format("L%d: %s (%d/%d)",
                    lvl.getLevelNumber(), lvl.getName(), game.getScorePoints(), lvl.getTargetScore());
        }
        return "Classic Endless";
    }
}
