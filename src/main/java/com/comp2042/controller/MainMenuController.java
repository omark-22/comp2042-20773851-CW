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
import com.comp2042.view.ResourceLoader;
import com.comp2042.view.ViewManager;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.util.Duration;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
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

    @FXML
    private Label titleLabel;

    @FXML
    private javafx.scene.control.Button btn_start;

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
        if (titleLabel != null) {
            ScaleTransition pulse = new ScaleTransition(Duration.seconds(1.8), titleLabel);
            pulse.setFromX(1.0);
            pulse.setFromY(1.0);
            pulse.setToX(1.05);
            pulse.setToY(1.05);
            pulse.setAutoReverse(true);
            pulse.setCycleCount(javafx.animation.Animation.INDEFINITE);
            pulse.play();
        }
        if (btn_start != null) {
            btn_start.setOnMouseEntered(e -> {
                btn_start.setScaleX(1.05);
                btn_start.setScaleY(1.05);
            });
            btn_start.setOnMouseExited(e -> {
                btn_start.setScaleX(1.0);
                btn_start.setScaleY(1.0);
            });
        }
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

        BorderPane rootPane = new BorderPane();
        rootPane.getStyleClass().add("game-root");
        rootPane.setPadding(new Insets(16));

        double boardWidth = game.getWidth() * game.getMultiplier();
        double boardHeight = game.getHeight() * game.getMultiplier();
        gameScene = new Scene(rootPane, boardWidth + 320, Math.max(540, boardHeight + 130));
        gameScene.getStylesheets().add(ResourceLoader.getResourceExternalForm(GameConstants.VIEWS_BASE_PATH + "game-modern.css"));
        gameScene.setOnKeyPressed(controller::handle);

        gameView.makeScene(gameScene, snake, coin, obstacle);

        // Top bar: Title + Level badge
        Label titleLabel = new Label("SNAKE");
        titleLabel.getStyleClass().add("title-text");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox topBar = new HBox(12, titleLabel, spacer, gameView.levelLabel);
        topBar.getStyleClass().add("top-bar");
        topBar.setAlignment(Pos.CENTER_LEFT);
        BorderPane.setMargin(topBar, new Insets(0, 0, 14, 0));
        rootPane.setTop(topBar);

        // Center: Fixed-size board framed and centred
        StackPane boardFrame = new StackPane(
                gameView.gridCanvas,
                gameView.gameOverLabel,
                gameView.gameWonLabel,
                gameView.levelCompleteLabel,
                gameView.pauseLabel
        );
        boardFrame.getStyleClass().add("board-frame");
        boardFrame.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        StackPane.setAlignment(gameView.gameOverLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(gameView.gameWonLabel, Pos.TOP_CENTER);
        StackPane.setAlignment(gameView.levelCompleteLabel, Pos.CENTER);
        StackPane.setAlignment(gameView.pauseLabel, Pos.CENTER);

        StackPane centerWrapper = new StackPane(boardFrame);
        centerWrapper.setAlignment(Pos.CENTER);
        rootPane.setCenter(centerWrapper);

        // Right side panel: Score, Best Score, Snake Length, Active Power-Up, Controls
        Label scoreHeading = new Label("SCORE");
        scoreHeading.getStyleClass().add("panel-heading");
        Label bestHeading = new Label("BEST SCORE");
        bestHeading.getStyleClass().add("panel-heading");
        Label lengthHeading = new Label("SNAKE LENGTH");
        lengthHeading.getStyleClass().add("panel-heading");
        Label powerUpHeading = new Label("ACTIVE POWER-UP");
        powerUpHeading.getStyleClass().add("panel-heading");
        Label controlsHeading = new Label("CONTROLS");
        controlsHeading.getStyleClass().add("panel-heading");
        Label controlsBody = new Label("Arrows / WASD : Move\nP / Space : Pause\nR / Tab : Restart\nM : Mute Audio\n+ / - : Fullscreen\nESC : Main Menu");
        controlsBody.getStyleClass().add("controls-text");

        VBox sidePanel = new VBox(7,
                scoreHeading, gameView.scoreLabel,
                bestHeading, gameView.bestScoreLabel,
                lengthHeading, gameView.snakeLengthLabel,
                powerUpHeading, gameView.powerUpLabel, gameView.powerUpProgressBar,
                controlsHeading, controlsBody
        );
        sidePanel.getStyleClass().add("side-panel");
        BorderPane.setMargin(sidePanel, new Insets(0, 0, 0, 16));
        rootPane.setRight(sidePanel);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(250), rootPane);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        fadeIn.play();
    }

    /** @return application {@link ViewManager} */
    public ViewManager getViewManager() {
        return viewManager;
    }
}
