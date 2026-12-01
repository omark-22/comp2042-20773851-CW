package com.comp2042;

import com.comp2042.view.ViewManager;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX application entry point for the Snake game.
 */
public class Main extends Application {

    private static ViewManager viewManager;

    /**
     * Constructs the JavaFX {@code Main} application instance.
     */
    public Main() {
    }

    @Override
    public void start(Stage primaryStage) {
        viewManager = new ViewManager();
        viewManager.initializeMainMenu();
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Returns the shared {@link ViewManager} instance.
     *
     * @return application view manager
     */
    public static ViewManager getViewManager() {
        return viewManager;
    }
}
