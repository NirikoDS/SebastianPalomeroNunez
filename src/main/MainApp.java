package main;

import javafx.application.Application;
import javafx.stage.Stage;
import ui.SceneFactory;

public class MainApp extends Application {

    private SceneFactory factory;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Losing Streak");

        factory = new SceneFactory(stage, this);

        // Show first scene
        factory.showMenuScene();

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

    public SceneFactory getFactory() {
        return factory;
    }
    
    @Override
    public void stop() {
        factory.model.saveConfig();
    }
}
