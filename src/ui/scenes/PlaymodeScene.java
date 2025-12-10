package ui.scenes;

import app.AppModel;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import ui.SceneFactory;

public class PlaymodeScene extends GameScene {

    private Parent root;
    
    private Image bg[] = {new Image(getClass().getResource("/scenes/playmode.png").toExternalForm()),
    							new Image(getClass().getResource("/scenes/playmode1.png").toExternalForm()),
    							new Image(getClass().getResource("/scenes/playmode2.png").toExternalForm()),
    							new Image(getClass().getResource("/scenes/playmode3.png").toExternalForm())};
    
    private ImageView bgView = new ImageView();
    
    
    
    
    public PlaymodeScene(SceneFactory sceneFactory, AppModel model) {
        super(sceneFactory, model);
        setup();
    }
    
    private void setup() {
		switch (model.getTheme()) {
			case "Classic":
				bgView.setImage(bg[0]);
				break;
			case "Pirate":
				bgView.setImage(bg[1]);
				break;
			case "Christmas":
				bgView.setImage(bg[2]);
				break;
			case "Paraguay":
				bgView.setImage(bg[3]);
				break;
		}
			
	    bgView.setFitWidth(720);
	    bgView.setFitHeight(540);
	    
	 // --- RETURN BUTTON ---
        Button returnBtn = new Button();
        returnBtn.setPrefSize(65, 47);   // Size of button area

        // Position (change if needed)
        returnBtn.setLayoutX(9);
        returnBtn.setLayoutY(14);
        // Fully invisible style
        String invisible = """
                -fx-background-color: transparent;
                -fx-border-color: transparent;
                -fx-text-fill: transparent;
                """;

        returnBtn.setStyle(invisible);

        // Go back to menu
        returnBtn.setOnAction(e -> sceneFactory.playmode2menu());
        
        // Hover image
        Image hoverImg = new Image(getClass().getResource("/scenes/selected.png").toExternalForm());

        Button btn1 = new Button();
        Button btn2 = new Button();
        Button btn3 = new Button();
        Button btn4 = new Button();

        double width = 310;
        double height = 60;

        Button[] buttons = {btn1, btn2, btn3, btn4};

        for (Button b : buttons) {
            b.setPrefSize(width, height);

            // Invisible default style
            b.setStyle("""
                    -fx-background-color: transparent;
                    -fx-border-color: transparent;
                    -fx-text-fill: transparent;
                    """);

            // 🔹 HOVER EFFECT → show image
            b.setOnMouseEntered(e -> {
                ImageView view = new ImageView(hoverImg);
                view.setFitWidth(width);
                view.setFitHeight(height);
                b.setGraphic(view);
                view.setOpacity(0.3);   // 50% opacity

            });

            // 🔹 EXIT HOVER → hide again
            b.setOnMouseExited(e -> {
                b.setGraphic(null);
            });
        }

        // Positioning
        btn1.setLayoutX(196); btn1.setLayoutY(210);
        btn2.setLayoutX(196); btn2.setLayoutY(275);
        btn3.setLayoutX(196); btn3.setLayoutY(340);
        btn4.setLayoutX(196); btn4.setLayoutY(405);

        // Actions
        btn1.setOnAction(e -> sceneFactory.playmode2single(1));
        btn2.setOnAction(e -> sceneFactory.playmode2single(2));
        btn3.setOnAction(e -> sceneFactory.playmode2single(3));
        btn4.setOnAction(e -> sceneFactory.playmode2custom());

	    Pane mainPane = new Pane(bgView, returnBtn);
	    mainPane.getChildren().addAll(btn1, btn2, btn3, btn4);
	    this.setRoot(mainPane);
	    
    }

	public Parent getRoot() {
		return root;
	}

	private void setRoot(Parent root) {
		this.root = root;
	}
    
}