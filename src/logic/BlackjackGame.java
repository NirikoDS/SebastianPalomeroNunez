package logic;

import app.AppModel;
import logic.components.Card;

public class BlackjackGame extends Game {

    private Deck deck = new Deck(1);
    private Hand playerHand = new Hand();
    private Hand dealerHand = new Hand();
    
    private int Bust = 21;
    private int DealerTake = 17;
    
    public BlackjackGame() {
        super(50);  // starting money
    }

    @Override
    public void reset() {
        playerHand.reset();
        dealerHand.reset();
    }
    
    @Override
    public void customize(AppModel model) {
    		Bust = model.getCustomBust();
    		DealerTake = (int) Math.round(Bust * 0.8);
    		deck.customize(model);
    }
    
    public void resetHands() {
        reset();
    }

    public Card drawPlayerCard() {
        Card c = deck.draw();
        playerHand.addCard(c);
        return c;
    }

    public Card drawDealerCard() {
        Card c = deck.draw();
        dealerHand.addCard(c);
        return c;
    }

    /** Dealer must hit until 17 */
    public boolean playDealerTurn() {
        return dealerHand.getScoreBlackJack(true) < DealerTake;
    }

    public Hand getPlayerHand() { return playerHand; }
    public Hand getDealerHand() { return dealerHand; }

    public int getPlayerScore() { return playerHand.getScoreBlackJack(false); }
    public int getDealerScore() { return dealerHand.getScoreBlackJack(true); }
    
    public boolean isPlayerBust() { if ( Bust == 21) return playerHand.isBust(false); 
    									else return playerHand.isBust(false, Bust);}
    public boolean isDealerBust() { if ( Bust == 21) return dealerHand.isBust(true); 
    									else return dealerHand.isBust(true, Bust);}

    @Override
    public String determineWinner() {
        if (isPlayerBust()) return "Dealer wins!";
        if (isDealerBust()) return "Player wins!";
        if (getPlayerScore() > getDealerScore()) return "Player wins!";
        if (getPlayerScore() < getDealerScore()) return "Dealer wins!";
        return "Tie!";
    }
}
