package ui.scenes;

import java.util.List;

import app.AppModel;
import javafx.application.Platform;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import network.client.ClientApp;
import ui.SceneFactory;

public class RoomScene extends GameScene{
	
    private ClientApp client;
    
    private Label serverLabel;
    private Label playersLabel;
    private Button backButton;
    private VBox root;
    
    private String server;

	public RoomScene(SceneFactory sceneFactory, AppModel model) {
		super(sceneFactory,model);
		
		this.client = this.model.getClient();
		this.server = this.model.getServerName();
		setupLabel();
	}
    
    private void setupLabel() {
        serverLabel = new Label("Server: " + this.server);

        playersLabel = new Label("Players:\n");
        playersLabel.setStyle("-fx-font-size: 16;");

        refreshPlayersAsync();  // fetch initial player list safely

        backButton = new Button();
        Image img = new Image("file:src/res/icons/goback.png");
        ImageView iv = new ImageView(img);
        iv.setFitWidth(32);
        iv.setFitHeight(32);
        backButton.setGraphic(iv);
        backButton.setStyle("-fx-background-color: transparent; -fx-padding: -20;");
        backButton.setOnAction(e -> {backButton.setCursor(Cursor.DEFAULT); previus();});

        root = new VBox(20, backButton, serverLabel, playersLabel);
        root.setPadding(new javafx.geometry.Insets(20));
    }
    
    public void refreshPlayersAsync() {
        new Thread(() -> {
            List<String> players = client.getPlayerInRoom();
            updatePlayersInUI(players);
        }).start();
    }
    
    private void updatePlayersInUI(List<String> players) {
        Platform.runLater(() -> {
            String text = "Players:";

            for (String p : players) {
                String[] parts = p.split(" ");
                text += "\n   - " + (parts.length > 1 ? parts[1] : p);
            }

            if (text.equals("Players:")) {
                System.out.println("Error");
                previus();
                return;
            }

            playersLabel.setText(text);
        });
    }
    
    private void previus() {
        this.client.leaveRoom();
        this.sceneFactory.rooms2serverList();
    }
    
    public VBox getRoot() {
    		return root;
    }
    
}
