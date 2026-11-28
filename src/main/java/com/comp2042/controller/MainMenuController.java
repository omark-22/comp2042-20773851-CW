package com.comp2042.controller;

import com.comp2042.Main;
import com.comp2042.constant.GameConstants;
import com.comp2042.model.Difficulty;
import com.comp2042.model.Game;
import com.comp2042.model.GameMode;
import com.comp2042.model.Obstacle;
import com.comp2042.model.Snake;
import com.comp2042.model.coin.Coin;
import com.comp2042.view.GameView;
import com.comp2042.view.ViewManager;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Controller for the main menu FXML scene, handling difficulty/mode selection
 * and launching gameplay sessions.
 */
public class MainMenuController {

    private static final boolean POWER_UP = true;

    @FXML
    private ComboBox<Difficulty> difficultyBox;

    @FXML
    private ComboBox<GameMode> modeBox;

    private Scene gameScene;
    private final ViewManager viewManager = Main.getViewManager();

    /**
     * Populates difficulty and game mode selectors after FXML injection.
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

        GameView gameView = new GameView(game);
        GameController controller = new GameController(snake, coin, game, gameView, obstacle, gameStage);

        StackPane gamePane = new StackPane();
        gameScene = new Scene(gamePane, game.getWidth() * game.getMultiplier(), game.getHeight() * game.getMultiplier());

        gameScene.setOnKeyPressed(controller::handle);

        gameView.makeScene(gameScene, snake, coin, obstacle);
        gamePane.getChildren().addAll(
                gameView.gridCanvas,
                gameView.gameOverLabel,
                gameView.gameWonLabel,
                gameView.levelCompleteLabel,
                gameView.scoreLabel
        );
        gamePane.setPadding(new Insets(20));
        StackPane.setAlignment(gameView.gameOverLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(gameView.gameWonLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(gameView.levelCompleteLabel, Pos.CENTER);
        StackPane.setAlignment(gameView.scoreLabel, Pos.BOTTOM_CENTER);
    }

    /**
     * Returns the application {@link ViewManager}.
     *
     * @return view manager instance
     */
    public ViewManager getViewManager() {
        return viewManager;
    }
}
