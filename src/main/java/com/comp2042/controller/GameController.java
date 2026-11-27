package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.model.Direction;
import com.comp2042.model.Game;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.coin.BlueCoin;
import com.comp2042.model.coin.Coin;
import com.comp2042.model.coin.GoldCoin;
import com.comp2042.model.coin.RainbowCoin;
import com.comp2042.model.coin.SilverCoin;
import com.comp2042.view.GameView;
import com.comp2042.view.ViewManager;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Random;

/**
 * Coordinates player keyboard input, the JavaFX game loop timeline,
 * coin interactions, and view updates.
 */
public class GameController {
    private Snake snake;
    private Coin coin;
    private final GameView gameView;
    private final Game game;
    private final Stage stage;
    private final Obstacle obstacle;

    private Direction currentDirection = Direction.LEFT;
    private boolean keyPressed = false;
    private final Timeline animation;

    /**
     * Constructs a {@code GameController} and configures the game tick timeline.
     *
     * @param snake    initial snake instance
     * @param coin     initial coin instance
     * @param game     game model
     * @param gameView game canvas view
     * @param obstacle obstacle manager
     * @param stage    active game stage
     */
    public GameController(Snake snake, Coin coin, Game game, GameView gameView, Obstacle obstacle, Stage stage) {
        this.snake = snake;
        this.coin = coin;
        this.gameView = gameView;
        this.game = game;
        this.stage = stage;
        this.obstacle = obstacle;
        this.animation = new Timeline(new KeyFrame(Duration.seconds(1), event -> tick()));
        animation.setCycleCount(Animation.INDEFINITE);
        animation.setRate(game.getSpeed());
    }

    private void tick() {
        if (snake.isDead()) {
            return;
        }
        snake.move(currentDirection);

        if (!snake.isDead() && snake.ateCoin(coin)) {
            powerCoin();
            game.incScore();
            if (game.gameWon()) {
                gameView.drawGrid(coin, snake, obstacle, gameView.gc);
                return;
            }
            newCoin();
        }

        keyPressed = false;

        if (!snake.isDead() || snake.hitSelf()) {
            gameView.drawGrid(coin, snake, obstacle, gameView.gc);
        }

        gameView.gameWon();
        gameView.gameOver(snake);
        gameView.updateScoreLabel();
    }

    /**
     * Processes keyboard events for snake movement, pausing, restarting, fullscreen, and returning to menu.
     *
     * @param event key press event
     */
    public void handle(KeyEvent event) {
        KeyCode code = event.getCode();
        if (code.isArrowKey()) {
            animation.play();
        }

        Direction requested = mapKeyToDirection(code);
        if (requested != null && !keyPressed && !requested.isOpposite(currentDirection)) {
            currentDirection = requested;
            keyPressed = true;
        }

        if (code.equals(KeyCode.P)) {
            animation.stop();
        }

        if (code.equals(KeyCode.TAB)) {
            reset();
            gameView.scoreLabel.setText("Score: " + game.getScorePoints());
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
                vm.getPrimaryStage().show();
                vm.getGameStage().close();
            }
        }
    }

    private Direction mapKeyToDirection(KeyCode code) {
        return switch (code) {
            case LEFT -> Direction.LEFT;
            case RIGHT -> Direction.RIGHT;
            case UP -> Direction.UP;
            case DOWN -> Direction.DOWN;
            default -> null;
        };
    }

    private void reset() {
        animation.jumpTo(Duration.ZERO);
        animation.stop();

        snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        coin = new Coin(game.getWidth(), game.getHeight(), snake, obstacle);

        animation.setRate(game.getSpeed());
        currentDirection = Direction.LEFT;
        keyPressed = false;
        game.resetScore();
        obstacle.reset();

        gameView.gameWon();
        gameView.gameOver(snake);
        gameView.updateScoreLabel();

        gameView.drawGrid(coin, snake, obstacle, gameView.gc);
    }

    private void powerCoin() {
        animation.setRate(game.getSpeed());
        snake.setIgnoreBorders(false);
        if (coin.getClass().equals(RainbowCoin.class)) {
            RainbowCoin tempCoin = (RainbowCoin) coin;
            animation.setRate(game.getSpeed() + tempCoin.getSpeedBonus());
        } else if (coin.getClass().equals(SilverCoin.class)) {
            Random rnd = new Random();
            obstacle.newObstacles(snake, coin, rnd.nextInt(game.getWidth() * game.getHeight() / 20) + 3);
            game.decMaxScore(obstacle.getObstacles().size());
        } else if (coin.getClass().equals(BlueCoin.class)) {
            snake.setIgnoreBorders(true);
        }
        game.addPoints(coin.getPoints());
    }

    private void newCoin() {
        if (game.isPowerUp()) {
            Random rnd = new Random();
            int ran = rnd.nextInt(12);
            if (ran == 1) {
                coin = new GoldCoin(game.getWidth(), game.getHeight(), snake, obstacle);
            } else if (ran == 2) {
                coin = new RainbowCoin(game.getWidth(), game.getHeight(), snake, obstacle);
            } else if (ran == 3) {
                coin = new BlueCoin(game.getWidth(), game.getHeight(), snake, obstacle);
            } else if (ran == 4 && obstacle.getObstacles().isEmpty()) {
                coin = new SilverCoin(game.getWidth(), game.getHeight(), snake, obstacle);
            } else {
                coin = new Coin(game.getWidth(), game.getHeight(), snake, obstacle);
            }
        } else {
            coin = new Coin(game.getWidth(), game.getHeight(), snake, obstacle);
        }
    }
}
