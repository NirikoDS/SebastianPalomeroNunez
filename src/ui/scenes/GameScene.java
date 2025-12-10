package ui.scenes;

import app.AppModel;
import ui.SceneFactory;

public abstract class GameScene {
	protected SceneFactory sceneFactory;
	protected AppModel model;

    public GameScene(SceneFactory sceneFactory, AppModel model) {
        this.sceneFactory = sceneFactory;
        this.model = model;
    }
    
}
