package ui.scenes;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import network.client.ClientApp;
import ui.SceneFactory;

import java.util.List;

import app.AppModel;

public class ServerScene extends GameScene{
		
	private ListView<String> listView;
    private Button infoButton;
    private Button joinButton;
    private Button hostButton;
    private HBox labelContainer;
    private HBox buttonContainer;
    private TextField inputField;
    private ClientApp client;
    private String name = "";
    private VBox root;
    private Boolean populated = false;
    private Boolean isRefreshing = false;
    
    
    
    public ServerScene(SceneFactory sceneFactory, AppModel model) {
		super(sceneFactory,model);
        if (this.model.getClient() != null) this.client = this.model.getClient();
		else this.client = new ClientApp(sceneFactory);
        
		setupLabel();
        setupListView();
        setupJoinButton();
        
        // Build a brand-new layout VBox
        this.root = buildLayout();
        
        // Optional: re-style scrollbars
        styleScrollBar();
        

        
	}
    
    private void setupLabel() {
		// Replace label with input field
	    inputField = new TextField();
	    if (!name.equals("")) inputField.setText(name);
	    	else inputField.setPromptText("USERNAME...");
	    inputField.setPrefWidth(200); // optional width
	    
	    inputField.textProperty().addListener((obs, oldText, newText) -> {
	        switchButtonState(isNameValid(newText), hostButton);
	    });
	
	    
	    inputField.addEventFilter(javafx.scene.input.KeyEvent.KEY_TYPED, e -> {
	        if (e.getCharacter().equals(" ")) {
	            e.consume(); // block space
	        }
	    });

	    // Create button with PNG
	    infoButton = new Button();
	    Image img = new Image("file:src/res/icons/refresh.png"); // your PNG
	    ImageView iv = new ImageView(img);
	    iv.setFitWidth(32);  // size of the icon
	    iv.setFitHeight(32);
	    infoButton.setGraphic(iv);
	    infoButton.setDisable(true);
	    infoButton.setStyle("-fx-background-color: transparent; -fx-padding: -6;"); // no button background
	    infoButton.setOnAction(e -> {
	        if (isRefreshing) return;   // ignore spam

	        isRefreshing = true;
	        infoButton.setDisable(true);

	        populateListViewAsync();  // IMPORTANT: async call
	    });


	    // Wrap label + button in HBox
	    labelContainer = new HBox(5); // spacing between label and button
	    Region spacer = new Region();
	    HBox.setHgrow(spacer, Priority.ALWAYS); // spacer expands

	    labelContainer.getChildren().addAll(inputField, spacer, infoButton);
	}
    
    private void switchButtonState(boolean state, Button button) {
        if (state) {
            // ON state
        		button.setDisable(false);
        		button.setStyle(
                "-fx-background-color: #87CEFA;" +   // sky blue
                "-fx-text-fill: black;" +
                "-fx-font-size: 14px;" +
                "-fx-padding: 10 30;" +
                "-fx-background-radius: 8;"
            );
        } else {
            // OFF state
        		button.setDisable(true);
        		button.setStyle(
                "-fx-background-color: #b0b0b0;" +   // grey
                "-fx-text-fill: #666;" +
                "-fx-font-size: 14px;" +
                "-fx-padding: 10 30;" +
                "-fx-background-radius: 8;"
            );
        }
    }
    
    private boolean isNameValid(String text) {
        return text != null && !text.trim().isEmpty();
    }
    
    private void populateListViewAsync() {

        Task<List<String>> task = new Task<>() {
            @Override
            protected List<String> call() {
                return client.getRooms();  // blocking network call
            }
        };

        task.setOnSucceeded(ev -> {
            List<String> rooms = task.getValue();
            updateListView(rooms);

            infoButton.setDisable(false);
            isRefreshing = false;
        });

        task.setOnFailed(ev -> {
            infoButton.setDisable(false);
            isRefreshing = false;
        });

        new Thread(task).start();
    }
    
    private void updateListView(List<String> rooms) {
        listView.getItems().clear();

        if (!populated) { populated = true; return; }

        if (rooms.size() == 1 && rooms.getFirst().equals("ROOM_LIST_EMPTY"))
            return;

        listView.getItems().addAll(rooms);
    }


    private void setupListView() {
        listView = new ListView<>();
        listView.setStyle(
            "-fx-background-color: #e1e1e1;" +  // container
            "-fx-control-inner-background: transparent;" + // cells
            "-fx-selection-bar: transparent;" +
            "-fx-faint-focus-color: transparent;"
        );
        
        // Get numbers of items
        populateListViewAsync();
        
        // Custom cell factory
        listView.setCellFactory(lv -> createCustomCell());

        // Selection listener
        listView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
            		switchButtonState(true, joinButton);
            }
            else {
            		switchButtonState(false, joinButton);
            }
        });
    }
    
    private ListCell<String> createCustomCell() {
        return new ListCell<String>() {
            private final VBox box = new VBox();
            private final Label lbl = new Label();

            {
                box.setPadding(new Insets(10));
                box.getChildren().add(lbl);
                VBox.setMargin(box, new Insets(0, 0, 10, 0));
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    lbl.setText(item);
                    lbl.setStyle("-fx-text-fill: white;");

                    // Update background on selection
                    box.setStyle(isSelected()
                        ? "-fx-background-color: #1E90FF; -fx-background-radius: 5;"
                        : "-fx-background-color: #87CEFA; -fx-background-radius: 5;");

                    setText(null);
                    setGraphic(box);
                    setPrefHeight(74);
                }
            }
        };
    }
    
    private void setupJoinButton() {
        joinButton = new Button("JOIN");
        
        joinButton.setDisable(true);
        joinButton.setStyle(
            "-fx-background-color: #b0b0b0;" +   // grey
            "-fx-text-fill: #666;" +
            "-fx-font-size: 14px;" +
            "-fx-padding: 10 30;" +
            "-fx-background-radius: 8;"
        );

        joinButton.setOnAction(e -> {
            String server = listView.getSelectionModel().getSelectedItem();
            String enteredName = inputField.getText();

            if (server == null) return;                     // No server selected
            if (!isNameValid(enteredName)) return;          // Name is blank or spaces

            if (!enteredName.equals(name)) {
                if (!client.setName(enteredName)) return;   // Server rejected name

                name = enteredName;
            }

            if (client.joinRoom(server.split(" ")[1])) {
            		model.setClient(client);
            		model.setServerName(server.split(" ")[1]);
            		model.setUsername(name);
            		
                this.sceneFactory.serverList2rooms();
            } else {
            		populateListViewAsync();
            }
        });

        
        hostButton = new Button("HOST");
        hostButton.setStyle(
                "-fx-background-color: #b0b0b0;" +   // grey
                "-fx-text-fill: #666;" +
                "-fx-font-size: 14px;" +
                "-fx-padding: 8 30;" +
                "-fx-background-radius: 8;"
            );
        switchButtonState(!name.equals(""), hostButton);
        hostButton.setOnAction(e -> {
            String enteredName = inputField.getText();

            if (!isNameValid(enteredName)) return;          // block blank names

            if (!enteredName.equals(name)) {
                if (!client.setName(enteredName)) return;
                name = enteredName;
            }

            String server = client.hostRoom();
            if (!server.equals("")) {
	            	model.setClient(client);
	        		model.setServerName(server);
	        		model.setUsername(name);
	        		
	            this.sceneFactory.serverList2rooms();
            }
        });

        
        // Wrap button in HBox
        buttonContainer = new HBox(5);
	    Region spacer = new Region();
	    HBox.setHgrow(spacer, Priority.ALWAYS); // spacer expands

	    buttonContainer.getChildren().addAll(spacer, hostButton, joinButton);
    }
    
    private VBox buildLayout() {
        VBox root = new VBox(10);
        root.getChildren().addAll(labelContainer, listView, buttonContainer);
        root.setPadding(new Insets(20));
        return root;
    }
    
    private void styleScrollBar() {
        Platform.runLater(() -> {
        		//this.mainScene.getRoot().requestFocus();
            listView.lookupAll(".scroll-bar").forEach(sb -> {
                sb.setStyle("-fx-background-color: transparent;"); // track

                sb.lookupAll(".thumb").forEach(thumb -> {
                    thumb.setStyle(
                        "-fx-background-color: #c8c8c8;" +
                        "-fx-background-radius: 5;" +
                        "-fx-pref-width: 12px;" +
                        "-fx-min-width: 12px;" +
                        "-fx-max-width: 12px;"
                    );
                });
            });
        });

    }
    
    public VBox getRoot() {
    		return root;
    }
}


