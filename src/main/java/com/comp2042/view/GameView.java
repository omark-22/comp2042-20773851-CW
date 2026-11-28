package com.comp2042.view;

import com.comp2042.constant.GameConstants;
import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Position;
import com.comp2042.model.Snake;
import com.comp2042.model.coin.Coin;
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
 * Handles JavaFX Canvas rendering, sprite rotation, HUD labels, and fullscreen scaling
 * for the Snake game board.
 */
public class GameView {

    private static final Color DEFAULT_BOARD_COLOR = Color.web("feffe4");

    public Canvas gridCanvas;
    public GraphicsContext gc;

    public Label gameOverLabel;
    public Label gameWonLabel;
    public Label scoreLabel;
    private boolean gameOverVis = false;
    private boolean gameWonVis = false;

    private final Game game;
    private double initX;
    private double initY;
    private double fullScale = 1.0;
    private boolean fullsize = false;

    private final ImageView imageHead;
    private final ImageView imageBody;
    private final ImageView imageTurn;
    private final ImageView imageTail;
    private final Map<String, Image> coinImageCache = new HashMap<>();

    /**
     * Constructs a {@code GameView} bound to the given {@link Game} model and preloads sprites.
     *
     * @param game active game instance
     */
    public GameView(Game game) {
        this.game = game;
        this.imageHead = new ImageView(ResourceLoader.loadImage(GameConstants.RES_BASE_PATH + "snakehead.png"));
        this.imageBody = new ImageView(ResourceLoader.loadImage(GameConstants.RES_BASE_PATH + "snakebody.png"));
        this.imageTurn = new ImageView(ResourceLoader.loadImage(GameConstants.RES_BASE_PATH + "snaketurnleft.png"));
        this.imageTail = new ImageView(ResourceLoader.loadImage(GameConstants.RES_BASE_PATH + "snaketail.png"));
    }

    /**
     * Initializes the canvas and overlay labels for the gameplay scene.
     *
     * @param scene target gameplay scene
     * @param snake initial snake
     * @param coin  initial coin
     */
    public void makeScene(Scene scene, Snake snake, Coin coin) {
        gridCanvas = new Canvas(scene.getWidth(), scene.getHeight());
        initX = scene.getWidth();
        initY = scene.getHeight();
        gc = gridCanvas.getGraphicsContext2D();
        drawGrid(coin, snake, null, gc);

        String css = ResourceLoader.getResourceExternalForm(GameConstants.STYLESHEET);

        gameOverLabel = new Label("GAME OVER");
        gameOverLabel.setId("gameOverLabel");
        gameOverLabel.getStylesheets().add(css);
        gameOverLabel.setVisible(false);

        gameWonLabel = new Label("YOU WON!");
        gameWonLabel.setId("gameWonLabel");
        gameWonLabel.getStylesheets().add(css);
        gameWonLabel.setVisible(false);

        scoreLabel = new Label("Score: " + game.getScorePoints());
        scoreLabel.setId("scoreLabel");
        scoreLabel.getStylesheets().add(css);
        scoreLabel.setFont(new Font("Arial", 20));
        scoreLabel.setVisible(true);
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
     * Renders the background, coin, snake segments, and obstacles onto the canvas.
     *
     * @param coin     active coin
     * @param snake    active snake
     * @param obstacle active obstacles (may be null)
     * @param gc       graphics context
     */
    public void drawGrid(Coin coin, Snake snake, Obstacle obstacle, GraphicsContext gc) {
        double cellSize = game.getMultiplier() * fullScale;
        gc.setFill(DEFAULT_BOARD_COLOR);
        gc.fillRect(0, 0, gridCanvas.getWidth(), gridCanvas.getHeight());

        if (coin != null) {
            Image coinImg = getCachedImage(coin.getImagePath());
            double coinSize = Math.max(1.0, cellSize - 3.0 * fullScale);
            gc.drawImage(coinImg, coin.getPos().x() * cellSize, coin.getPos().y() * cellSize, coinSize, coinSize);
        }

        List<Position> body = snake.getBody();
        for (int i = 0; i < body.size(); i++) {
            drawBodySegment(snake, body, i, cellSize);
        }

        drawHead(snake, cellSize);

        if (obstacle != null) {
            gc.setFill(Color.BLACK);
            for (Position point : obstacle.getObstacles()) {
                gc.fillRect(point.x() * cellSize, point.y() * cellSize, cellSize, cellSize);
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
     * Updates visibility of the You Won label based on game state.
     */
    public void gameWon() {
        if (game.gameWon() && !gameWonVis) {
            gameWonVis = true;
            gameWonLabel.setVisible(true);
        } else if (!game.gameWon() && gameWonVis) {
            gameWonVis = false;
            gameWonLabel.setVisible(false);
        }
    }

    /**
     * Refreshes the score HUD label.
     */
    public void updateScoreLabel() {
        scoreLabel.setText("Score: " + game.getScorePoints());
    }
}
