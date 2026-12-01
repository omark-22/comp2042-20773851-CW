package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.event.GameEventType;
import com.comp2042.factory.CoinFactory;
import com.comp2042.model.Direction;
import com.comp2042.model.Game;
import com.comp2042.model.GameState;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.coin.Coin;
import com.comp2042.service.AudioService;
import com.comp2042.service.HighScoreService;
import com.comp2042.view.GameView;
import com.comp2042.view.ViewManager;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * MVC Controller coordinating player keyboard input, game loop ticks, campaign level progression,
 * pause/resume overlays, persistent high scores, polymorphic coin effects, and audio feedback.
 */
public class GameController {
    private static final int MAX_INPUT_QUEUE = 2;

    private Snake snake;
    private Coin coin;
    private final GameView gameView;
    private final Game game;
    private final Stage stage;
    private final Obstacle obstacle;
    private final CoinFactory coinFactory = new CoinFactory();
    private final AudioService audioService = new AudioService();

    private Direction currentDirection = Direction.LEFT;
    private final Deque<Direction> directionQueue = new ArrayDeque<>();
    private final Timeline animation;

    /**
     * Constructs a {@code GameController} with explicit {@link HighScoreService} persistence.
     *
     * @param snake            initial snake instance
     * @param coin             initial coin instance
     * @param game             game model
     * @param gameView         game canvas view
     * @param obstacle         obstacle manager
     * @param stage            active game stage
     * @param highScoreService high score persistence observer
     */
    public GameController(Snake snake, Coin coin, Game game, GameView gameView,
                          Obstacle obstacle, Stage stage, HighScoreService highScoreService) {
        this.snake = snake;
        this.coin = coin;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;
        this.obstacle = obstacle;
        this.game.addListener(audioService);
        if (highScoreService != null) {
            this.game.addListener(highScoreService);
        }
        this.animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> tick()));
        animation.setCycleCount(Animation.INDEFINITE);
        animation.setRate(game.getEffectiveSpeed());
    }

    /**
     * Constructs a {@code GameController} using a default {@link HighScoreService}.
     *
     * @param snake    initial snake instance
     * @param coin     initial coin instance
     * @param game     game model
     * @param gameView game canvas view
     * @param obstacle obstacle manager
     * @param stage    active game stage
     */
    public GameController(Snake snake, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage) {
        this(snake, coin, game, gameView, obstacle, stage, new HighScoreService());
    }

    private void tick() {
        if (snake.isDead() || game.getState() != GameState.PLAYING) {
            return;
        }

        if (!directionQueue.isEmpty()) {
            currentDirection = directionQueue.pollFirst();
        }
        snake.move(currentDirection);

        double tickSeconds = 1.0 / Math.max(1.0, animation.getRate());
        if (game.tickPowerUpTimer(tickSeconds, snake)) {
            animation.setRate(game.getEffectiveSpeed());
        }

        if (!snake.isDead() && snake.ateCoin(coin)) {
            game.collectCoin(coin, snake, obstacle);
            animation.setRate(game.getEffectiveSpeed());

            if (game.shouldAdvanceLevel()) {
                game.advanceToNextLevel(obstacle);
                game.setState(GameState.LEVEL_COMPLETE);
                animation.stop();
                gameView.drawGrid(coin, snake, obstacle, gameView.gc);
                gameView.gameWon();
                gameView.updateScoreLabel();
                return;
            }

            if (game.gameWon()) {
                game.setState(GameState.GAME_WON);
                game.notifyListeners(GameEventType.GAME_WON);
                animation.stop();
                gameView.drawGrid(coin, snake, obstacle, gameView.gc);
                gameView.gameWon();
                gameView.updateScoreLabel();
                return;
            }
            coin = coinFactory.createNextCoin(game, snake, obstacle);
        }

        if (snake.isDead()) {
            game.setState(GameState.GAME_OVER);
            game.notifyListeners(GameEventType.GAME_OVER);
            animation.stop();
        }

        if (!snake.isDead() || snake.hitSelf()) {
            gameView.drawGrid(coin, snake, obstacle, gameView.gc);
        }

        gameView.gameWon();
        gameView.gameOver(snake);
        gameView.updateScoreLabel();
    }

    /**
     * Processes keyboard events for snake movement, level advancement, pausing,
     * restarting, audio mute, fullscreen, and menu navigation.
     *
     * @param event key press event
     */
    public void handle(KeyEvent event) {
        KeyCode code = event.getCode();

        if (game.getState() == GameState.LEVEL_COMPLETE && (code == KeyCode.SPACE || code == KeyCode.ENTER)) {
            startNextLevel();
            return;
        }

        if (game.getState() == GameState.PAUSED && code == KeyCode.SPACE) {
            togglePause();
            return;
        }

        Direction requested = mapKeyToDirection(code);
        if (requested != null) {
            if (game.getState() == GameState.READY) {
                game.setState(GameState.PLAYING);
                animation.play();
            }
            if (game.getState() == GameState.PLAYING && directionQueue.size() < MAX_INPUT_QUEUE) {
                Direction reference = directionQueue.isEmpty() ? currentDirection : directionQueue.peekLast();
                if (requested != reference && !requested.isOpposite(reference)) {
                    directionQueue.addLast(requested);
                }
            }
        }

        if (code.equals(KeyCode.P)) {
            togglePause();
        }

        if (code.equals(KeyCode.M)) {
            audioService.toggleMute();
        }

        if (code.equals(KeyCode.TAB) || code.equals(KeyCode.R)) {
            reset();
            gameView.updateScoreLabel();
        }

        if (code.equals(KeyCode.PLUS)) {
            gameView.scaleToFullscreen(true, stage, obstacle, snake, coin);
            gameView.gameOverLabel.setStyle("-fx-font-size: 50;");
            gameView.gameWonLabel.setStyle("-fx-font-size: 50;");
            gameView.scoreLabel.setStyle("-fx-font-size: 35;");
        }

        if (code.equals(KeyCode.MINUS)) {
            gameView.scaleToFullscreen(false, stage, obstacle, snake, coin);
            gameView.gameOverLabel.setStyle("-fx-font-size: 15;");
            gameView.gameWonLabel.setStyle("-fx-font-size: 15;");
            gameView.scoreLabel.setStyle("-fx-font-size: 15;");
        }

        if (code.equals(KeyCode.ESCAPE)) {
            animation.stop();
            ViewManager vm = Main.getViewManager();
            if (vm != null) {
                vm.returnToMainMenu();
            }
        }
    }

    private void startNextLevel() {
        snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = coinFactory.createNextCoin(game, snake, obstacle);
        currentDirection = Direction.LEFT;
        directionQueue.clear();
        animation.setRate(game.getEffectiveSpeed());
        game.setState(GameState.READY);
        gameView.gameWon();
        gameView.gameOver(snake);
        gameView.updateScoreLabel();
        gameView.drawGrid(coin, snake, obstacle, gameView.gc);
    }

    private void togglePause() {
        if (game.getState() == GameState.PLAYING) {
            game.setState(GameState.PAUSED);
            animation.pause();
        } else if (game.getState() == GameState.PAUSED) {
            game.setState(GameState.PLAYING);
            animation.play();
        }
        gameView.updateOverlays();
    }

    private Direction mapKeyToDirection(KeyCode code) {
        return switch (code) {
            case LEFT, A -> Direction.LEFT;
            case RIGHT, D -> Direction.RIGHT;
            case UP, W -> Direction.UP;
            case DOWN, S -> Direction.DOWN;
            default -> null;
        };
    }

    private void reset() {
        animation.jumpTo(Duration.ZERO);
        animation.stop();

        game.resetToFirstLevel(obstacle);
        snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = new Coin(game.getWidth(), game.getHeight(), snake, obstacle);

        game.clearTemporaryEffects(snake);
        game.setState(GameState.READY);
        game.notifyListeners(GameEventType.GAME_RESET);

        animation.setRate(game.getEffectiveSpeed());
        currentDirection = Direction.LEFT;
        directionQueue.clear();

        gameView.gameWon();
        gameView.gameOver(snake);
        gameView.updateScoreLabel();

        gameView.drawGrid(coin, snake, obstacle, gameView.gc);
    }
}
