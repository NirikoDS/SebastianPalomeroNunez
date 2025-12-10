package logic;

import logic.components.Card;

public class ArcanaGame extends Game {

    private Deck deck = new Deck(3);
    private Hand playerHand = new Hand();
    private Hand dealerHand = new Hand();

    public ArcanaGame() {
        super(50);  // starting money
    }

    @Override
    public void reset() {
        playerHand.reset();
        dealerHand.reset();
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
        return dealerHand.getScoreArcana() < 33;
    }

    public Hand getPlayerHand() { return playerHand; }
    public Hand getDealerHand() { return dealerHand; }

    public int getPlayerScore() { return playerHand.getScoreArcana(); }
    public int getDealerScore() { return dealerHand.getScoreArcana(); }

    public boolean isPlayerBust() { return playerHand.isBustArcana(); }
    public boolean isDealerBust() { return dealerHand.isBustArcana(); }

    @Override
    public String determineWinner() {
        if (isPlayerBust()) return "Dealer wins!";
        if (isDealerBust()) return "Player wins!";
        if (getPlayerScore() > getDealerScore()) return "Player wins!";
        if (getPlayerScore() < getDealerScore()) return "Dealer wins!";
        return "Tie!";
    }
}
