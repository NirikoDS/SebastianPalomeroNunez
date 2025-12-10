package ui;

import app.AppModel;
import javafx.scene.Scene;
import javafx.stage.Stage;
import main.MainApp;
import ui.scenes.AdjustScene;
import ui.scenes.CustomScene;
import ui.scenes.GameScene;
import ui.scenes.MenuScene;
import ui.scenes.PlaymodeScene;
import ui.scenes.RoomScene;
import ui.scenes.ServerScene;
import ui.scenes.SinglePlayerScene;

public class SceneFactory {

    private final Stage stage;
    private final MainApp app;
    public AppModel model = new AppModel();
    
    private int width = 720;
    private int height = 540;
    
    private GameScene current;

    public SceneFactory(Stage stage, MainApp app) {
        this.stage = stage;
        this.app = app;
    }
    
    // --- Load server list scene ---
    public void showServerScene() {
        current = new ServerScene(this, model);
        Scene scene = new Scene(((ServerScene) current).getRoot(), width, height);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setScene(scene);
    }

    // --- Load room scene ---
    public void showRoomScene() {
    		current = new RoomScene(this, model);
        Scene scene = new Scene(((RoomScene) current).getRoot(), width, height);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setScene(scene);
    }
    
    public void showMenuScene() {
		current = new MenuScene(this, model);
	    Scene scene = new Scene(((MenuScene) current).getRoot(), width, height);
	    scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
	    stage.setScene(scene);
    }
    
    public void showSinglePlayerScene(int i) {
		current = new SinglePlayerScene(this, model, i);
	    Scene scene = new Scene(((SinglePlayerScene) current).getRoot(), width, height);
	    scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
	    stage.setScene(scene);
    }
    
    public void showAdjustScene() {
		current = new AdjustScene(this, model);
	    Scene scene = new Scene(((AdjustScene) current).getRoot(), width, height);
	    scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
	    stage.setScene(scene);
    }
    
    public void showPlaymodeScene() {
		current = new PlaymodeScene(this, model);
	    Scene scene = new Scene(((PlaymodeScene) current).getRoot(), width, height);
	    scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
	    stage.setScene(scene);
    }
    
    public void showCustomScene() {
		current = new CustomScene(this, model);
	    Scene scene = new Scene(((CustomScene) current).getRoot(), width, height);
	    scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
	    stage.setScene(scene);
    }
    
    
    public void rooms2serverList() {
    		showServerScene();
    }
    
	public void serverList2rooms() {
		showRoomScene();
	}
	
	public void menu2servers() {
		showServerScene();
	}
	
	public void menu2playmode() {
		showPlaymodeScene();
	}

	public MainApp getApp() {
		return app;
	}
	
	public GameScene getCurrent() {
		return current;
	}

	public void menu2adjust() {
		showAdjustScene();
	}

	public void settings2menu() {
		showMenuScene();
	}

	public void playmode2menu() {
		showMenuScene();
	}

	public void playmode2custom() {
		showCustomScene();
	}

	public void custom2playmode() {
		showPlaymodeScene();
	}

	public void custom2single() {
		showSinglePlayerScene(4);
	}
	
	public void playmode2single(int i) {
		showSinglePlayerScene(i);
	}

	public void single2playmode() {
		showPlaymodeScene();
	}

	
}
