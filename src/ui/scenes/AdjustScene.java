package ui.scenes;

import app.AppModel;
import javafx.beans.value.ChangeListener;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import ui.SceneFactory;

public class AdjustScene extends GameScene {

    private Parent root;
    private Label songTitle, backgroundTitle;
    private Button buttonsVolume[], buttonsMusic[], buttonsSound[];
    private int volumeLevel, musicLevel, soundLevel;
    
    private String themes[] = {"Classic", "Pirate", "Christmas", "Paraguay"};
    private int theme = 0;
    
    private ChangeListener<String> songChangeListener;

    
    private Image bg[] = {new Image(getClass().getResource("/scenes/settings.png").toExternalForm()),
    							new Image(getClass().getResource("/scenes/settings1.png").toExternalForm()),
    							new Image(getClass().getResource("/scenes/settings2.png").toExternalForm()),
    							new Image(getClass().getResource("/scenes/settings3.png").toExternalForm())};
    
    private ImageView bgView = new ImageView();
    
    
    
    
    public AdjustScene(SceneFactory sceneFactory, AppModel model) {
        super(sceneFactory, model);
        theme = getThemeIndex(model.getTheme());
        volumeLevel = model.getGeneralVolume();
        musicLevel = model.getMusicVolume();
        soundLevel = model.getSoundVolume();
        setup();
    }
    
    private int getThemeIndex(String t) {
		switch (t) {
			case "Classic":
				return 0;
			case "Pirate":
				return 1;
			case "Christmas":
				return 2;
			case "Paraguay":
				return 3;
		}
	return -1;
}

    private void setup() {
        // Background
	    	songChangeListener = (obs, oldSong, newSong) -> {
	    	    System.out.println("Song changed to: " + newSong);
	    	    songTitle.setText("" + newSong);
	    	};
	
	    	model.mixer.currentSongProperty().addListener(songChangeListener);

    		Font.loadFont(getClass().getResourceAsStream("/fonts/Dingos-Stamp_Black.ttf"), 24);
    		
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
        returnBtn.setOnAction(e -> {model.mixer.currentSongProperty().removeListener(songChangeListener); sceneFactory.settings2menu();});
        
        songTitle = new Label(model.mixer.getCurrentSong());
        songTitle.setFont(Font.font("Dingos Stamp Black", 16));
        songTitle.setTextFill(Color.web("#eaba40"));

        // Agregar a un Pane
        Pane songPane = new Pane();
        songPane.getChildren().add(songTitle);
        songTitle.setLayoutY(320);

        // Centrar horizontalmente usando layoutBounds
        songTitle.layoutBoundsProperty().addListener((obs, oldBounds, newBounds) -> {
            songTitle.setLayoutX(462 - newBounds.getWidth() / 2);
        });

        
     // --- CREATE 11 BUTTONS ---
        buttonsVolume = new Button[11];
        double buttonWidth = 37;   // width of each button
        double buttonHeight = 25;  // height of each button
        double startX = 277;        // left margin
        double yPos = 180;         // vertical position for all buttons

        for (int i = 0; i < 11; i++) {
            Button b = new Button();

            // Set button size as before
            if (i == 0) {
                b.setPrefSize(21, buttonHeight);
                b.setLayoutX(startX);
            } else {
                b.setPrefSize(i == 10 ? 20 : buttonWidth, buttonHeight);
                b.setLayoutX(startX + 22 + (i - 1) * buttonWidth);
            }
            b.setLayoutY(yPos);
            
            b.setStyle(invisible);
            
            final int index = i;
            b.setOnAction(e -> setVolumeMaster(index));

            // --- Add image without resizing ---
            if (i == 0) {
                Image img = new Image(getClass().getResource("/scenes/volume1.png").toExternalForm());
                ImageView iv = new ImageView(img);
                // Do NOT resize the ImageView
                iv.setPreserveRatio(true); // keep original ratio
                iv.setSmooth(true);
                
                iv.setTranslateX(-9);
                iv.setTranslateY(-4);
                
                b.setGraphic(iv);
                b.setClip(null);
            }
            else if (i == 9){
	        		Image img = new Image(getClass().getResource("/scenes/volume3.png").toExternalForm());
	            ImageView iv = new ImageView(img);
	            // Do NOT resize the ImageView
	            iv.setPreserveRatio(true); // keep original ratio
	            iv.setSmooth(true);
	            
	            iv.setTranslateX(9);
                iv.setTranslateY(-4);
	            
	            b.setGraphic(iv);
	            b.setClip(null);
	        	
	        }
	            
            else if (i < 10){
            		Image img = new Image(getClass().getResource("/scenes/volume2.png").toExternalForm());
                ImageView iv = new ImageView(img);
                // Do NOT resize the ImageView
                iv.setPreserveRatio(true); // keep original ratio
                iv.setSmooth(true);
                
                iv.setTranslateX(9);
                iv.setTranslateY(-4);
                
                b.setGraphic(iv);
                b.setClip(null);
            	
            }


            buttonsVolume[i] = b;
        }

        // --- CREATE 11 BUTTONS ---
        buttonsMusic = new Button[11];
        yPos = 223.5;         // vertical position for all buttons

        for (int i = 0; i < 11; i++) {
            Button b = new Button();

            // Set button size as before
            if (i == 0) {
                b.setPrefSize(21, buttonHeight);
                b.setLayoutX(startX);
            } else {
                b.setPrefSize(i == 10 ? 20 : buttonWidth, buttonHeight);
                b.setLayoutX(startX + 22 + (i - 1) * buttonWidth);
            }
            b.setLayoutY(yPos);
            
            b.setStyle(invisible);
            
            final int index = i;
            b.setOnAction(e -> setVolumeMusic(index));

            // --- Add image without resizing ---
            if (i == 0) {
                Image img = new Image(getClass().getResource("/scenes/volume1.png").toExternalForm());
                ImageView iv = new ImageView(img);
                // Do NOT resize the ImageView
                iv.setPreserveRatio(true); // keep original ratio
                iv.setSmooth(true);
                
                iv.setTranslateX(-9);
                iv.setTranslateY(-4);
                
                b.setGraphic(iv);
                b.setClip(null);
            }
            else if (i == 9){
	        		Image img = new Image(getClass().getResource("/scenes/volume3.png").toExternalForm());
	            ImageView iv = new ImageView(img);
	            // Do NOT resize the ImageView
	            iv.setPreserveRatio(true); // keep original ratio
	            iv.setSmooth(true);
	            
	            iv.setTranslateX(9);
                iv.setTranslateY(-4);
	            
	            b.setGraphic(iv);
	            b.setClip(null);
	        	
	        }
	            
            else if (i < 10){
            		Image img = new Image(getClass().getResource("/scenes/volume2.png").toExternalForm());
                ImageView iv = new ImageView(img);
                // Do NOT resize the ImageView
                iv.setPreserveRatio(true); // keep original ratio
                iv.setSmooth(true);
                
                iv.setTranslateX(9);
                iv.setTranslateY(-4);
                
                b.setGraphic(iv);
                b.setClip(null);
            	
            }


            buttonsMusic[i] = b;
        }
        
        
     // --- CREATE 11 BUTTONS ---
        buttonsSound = new Button[11];
        yPos = 269;         // vertical position for all buttons

        for (int i = 0; i < 11; i++) {
            Button b = new Button();

            // Set button size as before
            if (i == 0) {
                b.setPrefSize(21, buttonHeight);
                b.setLayoutX(startX-1);
            } else {
                b.setPrefSize(i == 10 ? 20 : buttonWidth, buttonHeight);
                b.setLayoutX(startX-1 + 22 + (i - 1) * buttonWidth);
            }
            b.setLayoutY(yPos);
            
            b.setStyle(invisible);
            
            final int index = i;
            b.setOnAction(e -> setVolumeSound(index));

            // --- Add image without resizing ---
            if (i == 0) {
                Image img = new Image(getClass().getResource("/scenes/volume1.png").toExternalForm());
                ImageView iv = new ImageView(img);
                // Do NOT resize the ImageView
                iv.setPreserveRatio(true); // keep original ratio
                iv.setSmooth(true);
                
                iv.setTranslateX(-9);
                iv.setTranslateY(-4);
                
                b.setGraphic(iv);
                b.setClip(null);
            }
            else if (i == 9){
	        		Image img = new Image(getClass().getResource("/scenes/volume3.png").toExternalForm());
	            ImageView iv = new ImageView(img);
	            // Do NOT resize the ImageView
	            iv.setPreserveRatio(true); // keep original ratio
	            iv.setSmooth(true);
	            
	            iv.setTranslateX(9);
                iv.setTranslateY(-4);
	            
	            b.setGraphic(iv);
	            b.setClip(null);
	        	
	        }
	            
            else if (i < 10){
            		Image img = new Image(getClass().getResource("/scenes/volume2.png").toExternalForm());
                ImageView iv = new ImageView(img);
                // Do NOT resize the ImageView
                iv.setPreserveRatio(true); // keep original ratio
                iv.setSmooth(true);
                
                iv.setTranslateX(9);
                iv.setTranslateY(-4);
                
                b.setGraphic(iv);
                b.setClip(null);
            	
            }


            buttonsSound[i] = b;
        }
        
        
        Button nextTheme = new Button();
        nextTheme.setPrefSize(21, 21);  // width x height
        nextTheme.setLayoutX(660);       // X position
        nextTheme.setLayoutY(363);       // Y position
        
        nextTheme.setStyle(invisible);
        // Example: add an action
        nextTheme.setOnAction(e -> {
            changeTheme(1);
        });
        
        Button previousTheme = new Button();
        previousTheme.setPrefSize(21, 21);  // width x height
        previousTheme.setLayoutX(246);       // X position
        previousTheme.setLayoutY(363);       // Y position
        previousTheme.setStyle(invisible);
        // Example: add an action
        previousTheme.setOnAction(e -> {
            changeTheme(-1);
        });
        
        
        Button nextSong = new Button();
        nextSong.setPrefSize(21, 21);  // width x height
        nextSong.setLayoutX(660);       // X position
        nextSong.setLayoutY(318);       // Y position
        
        nextSong.setStyle(invisible);
        // Example: add an action
        nextSong.setOnAction(e -> {
            changeSong(1);
        });
        
        Button previousSong = new Button();
        previousSong.setPrefSize(21, 21);  // width x height
        previousSong.setLayoutX(246);       // X position
        previousSong.setLayoutY(318);       // Y position
        previousSong.setStyle(invisible);
        // Example: add an action
        previousSong.setOnAction(e -> {
        		changeSong(-1);
        });
        
        // -----------------------------------------------------------
        
        Button upVolume = new Button();
        upVolume.setPrefSize(21, 21);  // width x height
        upVolume.setLayoutX(659);       // X position
        upVolume.setLayoutY(182);       // Y position
        upVolume.setStyle(invisible);
        upVolume.setOnAction(e -> {
        		setVolumeMaster(volumeLevel + 1);
        });
        
        Button downVolume = new Button();
        downVolume.setPrefSize(21, 21);  // width x height
        downVolume.setLayoutX(246);       // X position
        downVolume.setLayoutY(182);       // Y position
        downVolume.setStyle(invisible);
        downVolume.setOnAction(e -> {
        		setVolumeMaster(volumeLevel - 1);
        });
        
        // -----------------------------------------------------------
        
        Button upMusic = new Button();
        upMusic.setPrefSize(21, 21);  // width x height
        upMusic.setLayoutX(660);       // X position
        upMusic.setLayoutY(227);       // Y position
        upMusic.setStyle(invisible);
        // Example: add an action
        upMusic.setOnAction(e -> {
        		setVolumeMusic(musicLevel + 1);
        });
        
        Button downMusic = new Button();
        downMusic.setPrefSize(21, 21);  // width x height
        downMusic.setLayoutX(244.5);       // X position
        downMusic.setLayoutY(227);       // Y position
        downMusic.setStyle(invisible);
        // Example: add an action
        downMusic.setOnAction(e -> {
        		setVolumeMusic(musicLevel - 1);
        });
        
        // -----------------------------------------------------------
        
        Button upSound = new Button();
        upSound.setPrefSize(21, 21);  // width x height
        upSound.setLayoutX(660);       // X position
        upSound.setLayoutY(272);       // Y position
        upSound.setStyle(invisible);
        upSound.setOpacity(0.8);
        // Example: add an action
        upSound.setOnAction(e -> {
        		setVolumeSound(soundLevel + 1);
        });
        
        Button downSound = new Button();
        downSound.setPrefSize(21, 21);  // width x height
        downSound.setLayoutX(244.5);       // X position
        downSound.setLayoutY(272);       // Y position
        downSound.setStyle(invisible);
        downSound.setOpacity(0.8);
        // Example: add an action
        downSound.setOnAction(e -> {
        		setVolumeSound(soundLevel - 1);
        });
       

        
        backgroundTitle = new Label(themes[theme]);
        backgroundTitle.setFont(Font.font("Dingos Stamp Black", 16));
        backgroundTitle.setTextFill(Color.web("#eaba40"));

        // Agregar a un Pane
        Pane backgroundPane = new Pane();
        backgroundPane.getChildren().add(backgroundTitle);
        backgroundTitle.setLayoutY(365);

        // Centrar horizontalmente usando layoutBounds
        backgroundTitle.layoutBoundsProperty().addListener((obs, oldBounds, newBounds) -> {
        		backgroundTitle.setLayoutX(462 - newBounds.getWidth() / 2);
        });
        
        // Main Pane
        Pane mainPane = new Pane();
        mainPane.getChildren().addAll(bgView);
        mainPane.getChildren().add(songPane);
        mainPane.getChildren().add(backgroundPane);
        for (Button b : buttonsVolume) {
        		b.setOpacity(0.85);
            mainPane.getChildren().add(b);
        }
        for (Button b : buttonsMusic) {
    			b.setOpacity(0.85);
            mainPane.getChildren().add(b);
        }
        for (Button b : buttonsSound) {
    			b.setOpacity(0.85);
        		mainPane.getChildren().add(b);
        }
        
        
        mainPane.getChildren().addAll(downVolume, upVolume,
        							downMusic, upMusic,
        							downSound, upSound,
        							nextTheme, previousTheme,
        							nextSong, previousSong, returnBtn);

        	
     // --- BOTTOM FIVE BUTTONS ---
        Button[] bottomButtons = new Button[5];

        // Load your 5 images (replace file names)
        double btnW = 66, btnH = 91;
        double startXb = 266.5;       // adjust based on your layout
        double yB = 401;            // bottom row Y position

        final int[] selectedIndex = { -1 }; // which button is selected

        for (int i = 0; i < 5; i++) {
            final int index = i;  

            Button b = new Button();
            b.setPrefSize(btnW, btnH);

            b.setLayoutX(startXb + i * (btnW + 11.5));
            b.setLayoutY(yB);

            b.setStyle("-fx-background-color: transparent;");

            ImageView iv = new ImageView(model.getBackCardPart(i));
            iv.setFitWidth(btnW);
            iv.setFitHeight(btnH);
            iv.setPreserveRatio(false);
            b.setGraphic(iv);

            ColorAdjust dark = new ColorAdjust();
            dark.setBrightness(-0.6);

            ColorAdjust hover = new ColorAdjust();
            hover.setBrightness(-0.3);

            ColorAdjust selected = new ColorAdjust();
            selected.setBrightness(0.0);

            b.setEffect(dark);
            if (i == 0) { 
            		b.setEffect(selected);
            		selectedIndex[0] = index;
		        model.setBackIndex(index);
        		}
            b.setOnMouseEntered(e -> {
                if (selectedIndex[0] != index) {
                    b.setEffect(hover);
                }
            });

            b.setOnMouseExited(e -> {
                if (selectedIndex[0] != index) {
                    b.setEffect(dark);
                }
            });

            b.setOnAction(e -> {
                selectedIndex[0] = index;
                model.setBackIndex(index);
                for (int j = 0; j < 5; j++) {
                    if (j == index) {
                        bottomButtons[j].setEffect(selected);
                    } else {
                        bottomButtons[j].setEffect(dark);
                    }
                }
            });
            

            bottomButtons[i] = b;
            mainPane.getChildren().add(b);
        }
        
        setVolumeMaster(volumeLevel);
        setVolumeMusic(musicLevel);
        setVolumeSound(soundLevel);
        
        this.root = mainPane;
    }

    private void changeSong(int i) {
		if (i > 0) model.mixer.playNextSong();
		else model.mixer.playPreviousSong();
	}

	private void changeTheme(int i) {
		theme += i;
		if (theme >= themes.length) theme = 0;
		if (theme < 0) theme = themes.length - 1;
		backgroundTitle.setText(themes[theme]);
		
		model.setTheme(themes[theme]);
		
		bgView.setImage(bg[theme]);
	}

	private void setVolumeSound(int i) {
		if (i < 0) i = 0;
		else if (i > 10) i = 10;
		this.soundLevel = i;
    		model.mixer.setSoundVolume(i);
    		model.setSoundVolume(i);
        for (int j = 0; j < buttonsSound.length; j++) {
            if (j < i) {
            		buttonsSound[j].setOpacity(0.85); // fully visible
            } else {
            		buttonsSound[j].setOpacity(0); // semi-transparent
            }
        }
    }

	private void setVolumeMaster(int i) {
		if (i < 0) i = 0;
		else if (i > 10) i = 10;
		this.volumeLevel = i;
    		model.mixer.setGeneralVolume(i);
    		model.setGeneralVolume(i);
        for (int j = 0; j < buttonsVolume.length; j++) {
            if (j < i) {
            		buttonsVolume[j].setOpacity(0.85); // fully visible
            } else {
            		buttonsVolume[j].setOpacity(0); // semi-transparent
            }
        }
    }
    
    private void setVolumeMusic(int i) {
    		if (i < 0) i = 0;
		else if (i > 10) i = 10;
		this.musicLevel = i;
		model.mixer.setMusicVolume(i);
		model.setMusicVolume(i);
		for (int j = 0; j < buttonsMusic.length; j++) {
        if (j < i) {
        		buttonsMusic[j].setOpacity(0.85); // fully visible
        } else {
        		buttonsMusic[j].setOpacity(0); // semi-transparent
        }
    }
}
    
    
    public Parent getRoot() {
        return root;
    }
    
    
}
