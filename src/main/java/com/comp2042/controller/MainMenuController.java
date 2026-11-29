package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.constant.GameConstants;
import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameMode;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.coin.Coin;
import com.comp2042.service.HighScoreService;
import com.comp2042.view.GameView;
import com.comp2042.view.ViewManager;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Controller for the main menu FXML scene, handling difficulty/mode selection,
 * high score display, and launching gameplay sessions.
 */
public class MainMenuController {

    private static final boolean POWER_UP = true;

    @FXML
    private ComboBox<Difficulty> difficultyBox;

    @FXML
    private ComboBox<GameMode> modeBox;

    @FXML
    private Label highScoreLabel;

    private Scene gameScene;
    private final ViewManager viewManager = Main.getViewManager();
    private final HighScoreService highScoreService = new HighScoreService();

    /**
     * Populates difficulty/mode selectors and displays the persisted high score.
     */
    @FXML
    public void initialize() {
        if (difficultyBox != null) {
            difficultyBox.getItems().setAll(Difficulty.values());
            difficultyBox.setValue(Difficulty.NORMAL);
        }
        if (modeBox != null) {
            modeBox.getItems().setAll(GameMode.values());
            modeBox.setValue(GameMode.CAMPAIGN);
        }
        refreshHighScore();
    }

    /**
     * Reloads and updates the displayed high score label.
     */
    public void refreshHighScore() {
        if (highScoreLabel != null) {
            highScoreLabel.setText("High Score: " + highScoreService.loadHighScore());
        }
    }

    /**
     * Handles the Start button click by initializing the game stage and launching gameplay.
     */
    public void handleStart() {
        viewManager.initGameStage();

        Difficulty selectedDifficulty = (difficultyBox != null && difficultyBox.getValue() != null)
                ? difficultyBox.getValue()
                : Difficulty.NORMAL;
        GameMode selectedMode = (modeBox != null && modeBox.getValue() != null)
                ? modeBox.getValue()
                : GameMode.CAMPAIGN;

        Stage gameStage = viewManager.getGameStage();
        launchSnake(gameStage, selectedDifficulty, selectedMode);
        gameStage.setScene(gameScene);
        viewManager.getPrimaryStage().close();
        gameStage.show();
    }

    private void launchSnake(Stage gameStage, Difficulty difficulty, GameMode mode) {
        Game game = new Game(GameConstants.DEFAULT_GRID_WIDTH, GameConstants.DEFAULT_GRID_HEIGHT, POWER_UP, difficulty, mode);
        Obstacle obstacle = new Obstacle(game.getWidth(), game.getHeight());
        game.applyLevelSettings(obstacle);
        Snake snake = new Snake(game.getWidth(), game.getHeight(), game.isNoBorder(), obstacle);
        Coin coin = new Coin(game.getWidth(), game.getHeight(), snake, obstacle);

        GameView gameView = new GameView(game, highScoreService);
        GameController controller = new GameController(snake, coin, game, gameView, obstacle, gameStage, highScoreService);

        StackPane gamePane = new StackPane();
        gameScene = new Scene(gamePane, game.getWidth() * game.getMultiplier(), game.getHeight() * game.getMultiplier());

        gameScene.setOnKeyPressed(controller::handle);

        gameView.makeScene(gameScene, snake, coin, obstacle);
        gamePane.getChildren().addAll(
                gameView.gridCanvas,
                gameView.gameOverLabel,
                gameView.gameWonLabel,
                gameView.levelCompleteLabel,
                gameView.pauseLabel,
                gameView.powerUpLabel,
                gameView.scoreLabel
        );
        gamePane.setPadding(new Insets(20));
        StackPane.setAlignment(gameView.gameOverLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(gameView.gameWonLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(gameView.levelCompleteLabel, Pos.CENTER);
        StackPane.setAlignment(gameView.pauseLabel, Pos.CENTER);
        StackPane.setAlignment(gameView.powerUpLabel, Pos.TOP_LEFT);
        StackPane.setAlignment(gameView.scoreLabel, Pos.BOTTOM_CENTER);
    }

    /** @return application {@link ViewManager} */
    public ViewManager getViewManager() {
        return viewManager;
    }
}
