package ui.scenes;

import app.AppModel;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.util.Duration;
import ui.SceneFactory;
import logic.ArcanaGame;
import logic.BlackjackGame;
import logic.Game;
import logic.components.Card;

public class SinglePlayerScene extends GameScene {

    private Parent root;
    private Pane dealerArea, playerArea;
    private Label playerScoreLabel, dealerScoreLabel, moneyLabel, currentbetLabel;
    private Label endgameLabel;

    private Game game;

    private Button hitButton, standButton, playButton;

    // --- Bet screen ---
    private Pane betPane;
    private Label betLabel;
    private TextField betField;
    private int currentBet = 0;

    private int gameType;
    
    private Image bg[] = {new Image(getClass().getResource("/scenes/single.png").toExternalForm()),
			new Image(getClass().getResource("/scenes/single1.png").toExternalForm()),
			new Image(getClass().getResource("/scenes/single2.png").toExternalForm()),
			new Image(getClass().getResource("/scenes/single3.png").toExternalForm())};

    private ImageView bgView = new ImageView();


    public SinglePlayerScene(SceneFactory sceneFactory, AppModel model, int gameType) {
        super(sceneFactory, model);
        this.gameType = gameType;
        switch (gameType) {
        case 1:
        		game = new BlackjackGame();
        		break;
        case 2:
    			game = new BlackjackGame();
        		break;
        case 3:
        		game = new ArcanaGame();
        		break;
        case 4:
    			game = new BlackjackGame();
    			game.customize(model);
    			break;
        }
        
        setup();
    }




    private void setup() {

        // Background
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

        // Areas
        dealerArea = new Pane();
        dealerArea.setPrefSize(700, 180);
        dealerArea.setLayoutX(323);
        dealerArea.setLayoutY(114);

        playerArea = new Pane();
        playerArea.setPrefSize(700, 180);
        playerArea.setLayoutX(323);
        playerArea.setLayoutY(324);

        // Buttons
        hitButton = new Button();
        standButton = new Button();
        playButton = new Button();

        standButton.setVisible(false);
        hitButton.setVisible(false);

        hitButton.setLayoutX(477); hitButton.setLayoutY(500);
        standButton.setLayoutX(598); standButton.setLayoutY(500);
        playButton.setLayoutX(593); playButton.setLayoutY(14);
        
        hitButton.setPrefWidth(116);
        standButton.setPrefWidth(116);
        playButton.setPrefWidth(116);
        hitButton.setPrefHeight(35);
        standButton.setPrefHeight(35);
        playButton.setPrefHeight(35);
        
        String invisible = """
                -fx-background-color: transparent;
                -fx-border-color: transparent;
                -fx-text-fill: transparent;
                """;
        hitButton.setStyle(invisible);
        standButton.setStyle(invisible);
        playButton.setStyle(invisible);
        

        // Labels
        playerScoreLabel = new Label("0");
        dealerScoreLabel = new Label("0");
        moneyLabel = new Label("");
        currentbetLabel = new Label("0");

        playerScoreLabel.setLayoutX(282);
        playerScoreLabel.setLayoutY(322);

        dealerScoreLabel.setLayoutX(282);
        dealerScoreLabel.setLayoutY(112);

        playerScoreLabel.setStyle("-fx-text-fill: black; -fx-font-size: 26px; -fx-font-weight: bold;");
        dealerScoreLabel.setStyle("-fx-text-fill: black; -fx-font-size: 26px; -fx-font-weight: bold;");
        moneyLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");
        moneyLabel.setLayoutY(484);

        currentbetLabel.setStyle("-fx-text-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");
        currentbetLabel.setLayoutY(429);
        
        
        
        updateMoneyLabel(0);
        

        // Endgame Label
        endgameLabel = new Label();
        endgameLabel.setStyle("-fx-text-fill: blue; -fx-font-size: 40px; -fx-font-weight: bold;");
        endgameLabel.setVisible(false);
        endgameLabel.setLayoutX(250);
        endgameLabel.setLayoutY(215);


        // Main Pane
        Pane mainPane = new Pane();
        mainPane.getChildren().addAll(bgView, dealerArea, playerArea,
                hitButton, standButton, playButton,
                playerScoreLabel, dealerScoreLabel, moneyLabel, currentbetLabel, endgameLabel);


        // --- BET SCREEN ---
        betPane = new Pane();
        betPane.setPrefSize(720, 540);
        betPane.setStyle("-fx-background-color: rgba(0,0,0,0.75);");

        betLabel = new Label("PLACE YOUR BET");
        betLabel.setStyle("-fx-text-fill: gold; -fx-font-size: 32px; -fx-font-weight: bold;");
        betLabel.setLayoutX(200);
        betLabel.setLayoutY(120);

        betField = new TextField();
        betField.setPromptText("Enter bet amount");
        betField.setPrefWidth(200);
        betField.setLayoutX(250);
        betField.setLayoutY(200);
        
        Button returnBtn = new Button();
        returnBtn.setPrefSize(71, 47);   // Size of button area

        // Position (change if needed)
        returnBtn.setLayoutX(2);
        returnBtn.setLayoutY(9);
        
        // Fully invisible style
        

        returnBtn.setStyle(invisible);
        
        // Go back to menu
        returnBtn.setOnAction(e -> sceneFactory.single2playmode());
        
        betPane.getChildren().addAll(betLabel, betField);
        mainPane.getChildren().addAll(betPane, returnBtn);  // Add overlay
        
        betLabel.layoutXProperty().bind(
        		betPane.widthProperty()
        	        .subtract(betLabel.widthProperty())
        	        .divide(2)
        	);
        betField.layoutXProperty().bind(
        		betPane.widthProperty()
        	        .subtract(betField.widthProperty())
        	        .divide(2)
        	);
        
        betPane.setVisible(true);  // show bet at start

        // Actions
        betField.setOnAction(e -> confirmBet());
        playButton.setOnAction(e -> {
        		if (game.getMoney() <= 0) sceneFactory.showPlaymodeScene(); 
            endgameLabel.setVisible(false);
            betPane.setVisible(true);
            Platform.runLater(() -> betField.requestFocus());

        });

        hitButton.setOnAction(e -> playerHit());
        standButton.setOnAction(e -> playerStand());
        
        playerScoreLabel.setVisible(false);
        dealerScoreLabel.setVisible(false);
        
        endgameLabel.layoutXProperty().bind(
        	    mainPane.widthProperty()
        	        .subtract(endgameLabel.widthProperty())
        	        .divide(2)
        	);
        
        moneyLabel.layoutXProperty().bind(
        	    mainPane.widthProperty()
        	        .subtract(moneyLabel.widthProperty())
        	        .subtract(599)
        	        .divide(2)
        	);
        
        currentbetLabel.layoutXProperty().bind(
        	    mainPane.widthProperty()
        	        .subtract(currentbetLabel.widthProperty())
        	        .subtract(599)
        	        .divide(2)
        	);

        Platform.runLater(() -> betField.requestFocus());

        this.root = mainPane;
    }





    private void confirmBet() {
        try {
            int bet = Integer.parseInt(betField.getText().trim());

            if (bet <= 0) return;
            if (bet > game.getMoney()) return;

            currentBet = bet;
            updateMoneyLabel(-bet);
            updateBetLabel();
            betPane.setVisible(false);
            dealNewRound();

        } catch (Exception e) {
            // ignore invalid input
        }
    }




    private void dealNewRound() {
        playerArea.getChildren().clear();
        dealerArea.getChildren().clear();
        standButton.setVisible(false);
        hitButton.setVisible(false);
        playButton.setVisible(false);

        game.reset();
        endgameLabel.setVisible(false);

        playerScoreLabel.setVisible(true);
        dealerScoreLabel.setVisible(true);

        // deal animation
        PauseTransition deal1 = new PauseTransition(Duration.seconds(0.4));
        PauseTransition deal2 = new PauseTransition(Duration.seconds(0.4));
        PauseTransition deal3 = new PauseTransition(Duration.seconds(0.4));

        deal1.setOnFinished(e -> {
            playerHit();
            deal2.play();
        });

        deal2.setOnFinished(e -> {
            dealerHit(true);
            deal3.play();
        });

        deal3.setOnFinished(e -> {
            dealerHit(false);
            standButton.setDisable(false);
            hitButton.setDisable(false);
            standButton.setVisible(true);
            hitButton.setVisible(true);
            playButton.setVisible(true);
        });

        playerHit();
        deal1.play();

        updatePlayerLabel();
        updateDealerLabel();
    }




    private void playerHit() {
        Card card = game.drawPlayerCard();
        card.setBack(model.getBackCardPart());
        playerArea.getChildren().add(card.getNode());
        layoutHand(game.getPlayerHand().getCards(), playerArea);
        card.reveal();
        if (gameType == 2 && game.getPlayerHand().getCards().size()>2) {
	    		if (game.getMoney() > currentBet) {
	    			updateMoneyLabel(-currentBet);
	    			currentBet *= 2;
	    			updateBetLabel();
		    		hitButton.setDisable(true);
	    		};
        }
        updatePlayerLabel();
        

    }

    private void dealerHit(boolean reveal) {
        Card card = game.drawDealerCard();
        card.setBack(model.getBackCardPart());
        dealerArea.getChildren().add(card.getNode());
        layoutHand(game.getDealerHand().getCards(), dealerArea);
        if (reveal) card.reveal();
        updateDealerLabel();
    }

    private void updateMoneyLabel(int amount) {
        int money = game.updateMoney(amount);
        moneyLabel.setText("" + money);
    }
    
    private void updateBetLabel() {
        currentbetLabel.setText("" + currentBet);
    }

    private void updatePlayerLabel() {
        playerScoreLabel.setLayoutX(282 - 9 * (game.getPlayerHand().getCards().size()-1));
        playerScoreLabel.setText("" + game.getPlayerScore());

        if (game.isPlayerBust()) {
            hitButton.setDisable(true);
            endgame();
        }
    }

    private void updateDealerLabel() {
        dealerScoreLabel.setLayoutX(282 - 9 * (game.getDealerHand().getCards().size()-1));
        dealerScoreLabel.setText("" + game.getDealerScore());
    }

    private void dealersTurn() {
        PauseTransition pause = new PauseTransition(Duration.seconds(0.4));
        pause.setOnFinished(e -> {
            for (Card c : game.getDealerHand().getCards()) {
                if (!c.isRevealed()) c.reveal();
            }
            updateDealerLabel();
            dealerAutoPlay();
        });
        pause.play();
    }

    private void dealerAutoPlay() {
        PauseTransition pause = new PauseTransition(Duration.seconds(0.4));
        if (!game.playDealerTurn()) {
            pause.setOnFinished(e -> endgame());
        } else {
            pause.setOnFinished(e -> {
                dealerHit(true);
                updateDealerLabel();
                dealerAutoPlay();
            });
        }
        pause.play();
    }




    private void endgame() {

        hitButton.setDisable(true);
        standButton.setDisable(true);

        String result = game.determineWinner();
        endgameLabel.setText(result);
        endgameLabel.setVisible(true);

        if (result.contains("Player")) updateMoneyLabel(currentBet * 2);
        else if (result.contains("Dealer")) updateMoneyLabel(0);
        else updateMoneyLabel(currentBet);

        playButton.setDisable(false);
        playButton.setVisible(true);
    }




    private void playerStand() {
        standButton.setDisable(true);
        hitButton.setDisable(true);
        dealersTurn();
    }

    private void layoutHand(java.util.List<Card> hand, Pane area) {
        double spacing = 18;
        for (int i = 0; i < hand.size(); i++) {
            Card c = hand.get(i);
            c.draw(i * spacing - 9*(hand.size()-1), 0);
        }
    }




    public Parent getRoot() {
        return root;
    }
}
