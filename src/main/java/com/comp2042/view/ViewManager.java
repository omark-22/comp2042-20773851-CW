package com.comp2042.view;

import com.comp2042.constant.GameConstants;
import com.comp2042.controller.MainMenuController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Manages JavaFX {@link Stage} instances and transitions between the main menu and gameplay views.
 */
public class ViewManager {

    private final Stage primaryStage = new Stage();
    private AnchorPane root;
    private Stage gameStage;
    private MainMenuController mainMenuController;
    private final Image snakeLogo = ResourceLoader.loadImage(GameConstants.LOGO_ICON);

    /**
     * Constructs a {@code ViewManager} with its primary stage and preloaded window icon.
     */
    public ViewManager() {
    }

    /**
     * Loads the MainMenu FXML view and displays the primary application stage.
     */
    public void initializeMainMenu() {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(ResourceLoader.getResourceUrl(GameConstants.MAIN_MENU_FXML));
            root = loader.load();
            mainMenuController = loader.getController();
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load MainMenu FXML", exception);
        }

        Scene mainScene = new Scene(root);
        primaryStage.setScene(mainScene);
        primaryStage.setResizable(false);
        primaryStage.getIcons().add(snakeLogo);
        primaryStage.setTitle("Snake Game");
        primaryStage.show();
    }

    /**
     * Closes the gameplay stage and restores the main menu with refreshed high score data.
     */
    public void returnToMainMenu() {
        if (gameStage != null) {
            gameStage.close();
        }
        if (mainMenuController != null) {
            mainMenuController.refreshHighScore();
        }
        primaryStage.show();
    }

    /**
     * Returns the primary menu stage.
     *
     * @return primary menu {@link Stage}
     */
    public Stage getPrimaryStage() {
        return primaryStage;
    }

    /**
     * Initializes a fresh {@link Stage} for displaying the gameplay scene.
     */
    public void initGameStage() {
        gameStage = new Stage();
        gameStage.setTitle("Snake Game");
        gameStage.getIcons().add(snakeLogo);
        gameStage.setResizable(false);
    }

    /**
     * Returns the active gameplay stage.
     *
     * @return active gameplay {@link Stage}
     */
    public Stage getGameStage() {
        return gameStage;
    }
}
