package ui.scenes;

import app.AppModel;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import ui.SceneFactory;

public class CustomScene extends GameScene {

    private Parent root;
    private Button specialButton = new Button();
    private Runnable refreshSpecialButton;

    private Image bg[] = {new Image(getClass().getResource("/scenes/custom.png").toExternalForm()),
    							new Image(getClass().getResource("/scenes/custom1.png").toExternalForm()),
    							new Image(getClass().getResource("/scenes/custom2.png").toExternalForm()),
    							new Image(getClass().getResource("/scenes/custom3.png").toExternalForm())};
    
    private ImageView bgView = new ImageView();
    
	private Image suitSprite = new Image(getClass().getResource("/cards/cards.png").toExternalForm());
	// ImageView
	private ImageView suitView = new ImageView(suitSprite);
    private int cards[] = {1,1,1,1,1,1,1,1,1,0,0,0,0};
    
    public CustomScene(SceneFactory sceneFactory, AppModel model) {
        super(sceneFactory, model);
        setup();
    }
    
    private void setup() {
    	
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
        returnBtn.setOnAction(e -> sceneFactory.custom2playmode());
        
	    Pane mainPane = new Pane(bgView, returnBtn);
	    
	    
	    // --- 26 BUTTONS (13 vertical pairs) ---
	    Button[] buttons = new Button[26];

	    // Sizes
	    double btnW = 19;
	    double btnH = 19;


	    double startX = 67;       
	    double spacingX = 48.225;   
	    double topY = 314;         
	    double bottomY = topY + 100;
	    
	    
	    for (int i = 0; i < 13; i++) {
	        

	        int topIndex = i * 2;
	        Button topBtn = new Button();
	        topBtn.setPrefSize(btnW, btnH);
	        topBtn.setLayoutX(startX + (i * spacingX));
	        topBtn.setLayoutY(topY);
	        topBtn.setStyle(invisible);

	        buttons[topIndex] = topBtn;


	        // Bottom button
	        int bottomIndex = topIndex + 1;
	        Button bottomBtn = new Button();
	        bottomBtn.setPrefSize(btnW, btnH);
	        bottomBtn.setLayoutX(startX + (i * spacingX));
	        bottomBtn.setLayoutY(bottomY);
	        bottomBtn.setStyle(invisible);
	        
	        buttons[bottomIndex] = bottomBtn;
	        
	        // Add both to pane
	        mainPane.getChildren().addAll(topBtn, bottomBtn);
	        
	     // ---- LABEL BETWEEN BUTTONS ----
	        Label lbl = new Label("" + cards[i]);  
	        lbl.setFont(Font.font("Dingos Stamp Black", 16));
	        lbl.setTextFill(Color.web("#eaba40"));
	        

	        double labelX = startX + 2.5 + (i * (spacingX));
	        double labelY = topY + ((bottomY - topY) / 2);

	        lbl.setLayoutX(labelX);
	        lbl.setLayoutY(labelY);
	        
	        final int index = i;
	        topBtn.setOnAction(e -> {
	        		if (cards[index] < 9) {   
	                cards[index]++;
	                updateSpecialButton();
	                lbl.setText("" + cards[index]);
	            }
	        });

	        bottomBtn.setOnAction(e -> {
	            if (cards[index] > 0) {   // prevent negative numbers
	                cards[index]--;
	                updateSpecialButton();
	                lbl.setText("" + cards[index]);
	            }
	        });
	        
	        mainPane.getChildren().add(lbl);

	    }

		 // ===== HORIZONTAL BUTTONS + LABEL =====

		 double hBtnW = 30;
		 double hBtnH = 30;
	
		 // Horizontal layout
		 double leftX  = 173.5; 
		 double midX   = leftX + 42;
		 double rightX = midX + 48;
		 double y = 180;        // Vertical position
	
		 // --- LEFT BUTTON ---
		 Button leftBtn = new Button();
		 leftBtn.setPrefSize(hBtnW, hBtnH);
		 leftBtn.setLayoutX(leftX);
		 leftBtn.setLayoutY(y);
		 leftBtn.setStyle(invisible);
	
		 // --- LABEL ---
		 Label centerLbl = new Label("21");   // default value
		 centerLbl.setFont(Font.font("Dingos Stamp Black", 20));
		 centerLbl.setTextFill(Color.web("#eaba40"));
		 centerLbl.setLayoutX(midX);
		 centerLbl.setLayoutY(y + 3);   
	
		 // --- RIGHT BUTTON ---
		 Button rightBtn = new Button();
		 rightBtn.setPrefSize(hBtnW, hBtnH);
		 rightBtn.setLayoutX(rightX);
		 rightBtn.setLayoutY(y);
		 rightBtn.setStyle(invisible);
	
		 // Counter value
		 final int[] centerValue = {21};
	
		 // --- BUTTON LOGIC ---
		 leftBtn.setOnAction(e -> {
		     if (centerValue[0] > 11) {
		         centerValue[0]--;
		         centerLbl.setText("" + centerValue[0]);
		     }
		 });
	
		 rightBtn.setOnAction(e -> {
		     if (centerValue[0] < 99) {
		         centerValue[0]++;
		         centerLbl.setText("" + centerValue[0]);
		     }
		 });
	
		 // Add everything
		 mainPane.getChildren().addAll(leftBtn, centerLbl, rightBtn);
		 
		// ===== HORIZONTAL SUIT SELECTOR =====

		// Suit options
		String[] suits = {"  Clubs     ", "Diamonds", " Spades     ", " Hearts     "};
		final int[] suitIndex = {0};  // starting at "Spades"

		// Same button sizes
		double h2BtnW = 30;
		double h2BtnH = 30;

		// Horizontal layout (adjust as needed)
		double leftX2  = 462;    // X for left button
		double midX2   = leftX2 + 45;
		double rightX2 = midX2 + 145;
		double y2 = 180;         // Same vertical line as previous row (change if needed)

		// --- LEFT BUTTON ---
		Button leftBtn2 = new Button();
		leftBtn2.setPrefSize(h2BtnW, h2BtnH);
		leftBtn2.setLayoutX(leftX2);
		leftBtn2.setLayoutY(y2);
		leftBtn2.setStyle(invisible);

		// --- LABEL ---
		Label suitLbl = new Label(suits[suitIndex[0]]);
		suitLbl.setFont(Font.font("Dingos Stamp Black", 20));
		suitLbl.setTextFill(Color.web("#eaba40"));
		suitLbl.setLayoutX(midX2);
		suitLbl.setLayoutY(y2 + 3);

		// --- RIGHT BUTTON ---
		Button rightBtn2 = new Button();
		rightBtn2.setPrefSize(h2BtnW, h2BtnH);
		rightBtn2.setLayoutX(rightX2);
		rightBtn2.setLayoutY(y2);
		rightBtn2.setStyle(invisible);

		// --- BUTTON LOGIC ---
		leftBtn2.setOnAction(e -> {
		    suitIndex[0]--;
		    if (suitIndex[0] < 0) suitIndex[0] = suits.length - 1; // loop backwards
		    updateSuit(suitIndex[0]);
		    suitLbl.setText(suits[suitIndex[0]]);
		});

		rightBtn2.setOnAction(e -> {
		    suitIndex[0]++;
		    if (suitIndex[0] >= suits.length) suitIndex[0] = 0; // loop forward
		    updateSuit(suitIndex[0]);
		    suitLbl.setText(suits[suitIndex[0]]);
		});

		// Add to pane
		mainPane.getChildren().addAll(leftBtn2, suitLbl, rightBtn2);
		
		Image disabledImg = new Image(getClass().getResource("/scenes/selected.png").toExternalForm());
		double width = 310;
		double height = 60;
		
		specialButton.setPrefSize(width, height);
		specialButton.setLayoutX(196);
		specialButton.setLayoutY(447);
		specialButton.setOnAction(e -> {model.setCustom(cards); 
		model.setCustomBust(Integer.parseInt(centerLbl.getText())); model.setCustomSuit(suitIndex[0]); sceneFactory.custom2single();});
		
		refreshSpecialButton = () -> {
		    if (specialButton.isDisabled()) {
		        // ✔️ Show image
		        ImageView view = new ImageView(disabledImg);
		        view.setFitWidth(width);
		        view.setFitHeight(height);
		        specialButton.setGraphic(view);
		        
		        // ✔️ Make button visible
		        specialButton.setStyle("""
		                -fx-background-color: transparent;
		                -fx-border-color: transparent;
		                -fx-opacity: 0.6;
		        """);

		    } else {
		        // ✔️ No image
		        specialButton.setGraphic(null);

		        // ✔️ Fully invisible
		        specialButton.setStyle("""
		                -fx-background-color: transparent;
		                -fx-border-color: transparent;
		                -fx-text-fill: transparent;
		                -fx-opacity: 0.0;
		        """);
		    }
		};

		updateSpecialButton();
		
		mainPane.getChildren().add(specialButton);
		
		// Load full sprite


		// Image dimensions
		double imgWidth = suitSprite.getWidth();
		double imgHeight = suitSprite.getHeight();
		double rowHeight = imgHeight / 4;   // 4 rows

		// Show only first row (default)
		suitView.setViewport(new Rectangle2D(
		        0, 0 * rowHeight,       // x, y offset
		        imgWidth, rowHeight     // width, height of row
		));

		suitView.setFitWidth(625);   // display width
		suitView.setFitHeight(71);  // display height
		suitView.setLayoutX(54);   // X position on Pane
		suitView.setLayoutY(233);   // Y position on Pane
		
		mainPane.getChildren().add(suitView);
		
	    this.setRoot(mainPane);
	    
    }
    
    private void updateSpecialButton() {
        int sum = calculateCardSum();

        specialButton.setDisable(sum < 10);
        refreshSpecialButton.run();
    }

    private void updateSuit(int suitIndex) {
        double rowHeight = suitSprite.getHeight() / 4;

        suitView.setViewport(new Rectangle2D(
                0,
                suitIndex * rowHeight,   // moves viewport down by row
                suitSprite.getWidth(),
                rowHeight
        ));
    }

    
    private int calculateCardSum() {
        int sum = 0;
        for (int c : cards) {
            sum += c;
        }
        return sum;
    }

    
	public Parent getRoot() {
		return root;
	}

	private void setRoot(Parent root) {
		this.root = root;
	}
    
}