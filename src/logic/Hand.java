package logic;

import logic.components.Card;

import java.util.ArrayList;
import java.util.List;

public class Hand {

    private List<Card> cards = new ArrayList<>();

    public void addCard(Card card) {
        cards.add(card);
    }

    public List<Card> getCards() {
        return cards;
    }

    public void reset() {
        cards.clear();
    }

    /** Placeholder scoring logic (replace with real blackjack logic) */
    public int getScoreBlackJack(boolean dealer) {
        int sum = 0;
        int aces = 0;

        // Count all cards
        for (Card c : cards) {
            if (!c.isRevealed()) continue;

            int value = c.getScore(); // Assuming Ace returns 11 here
            
            if (value == 11 && !dealer) {   // Detect Ace
                aces++;
            }

            sum += value;
        }

        // Adjust Aces from 11 → 1 if over 21
        while (sum > 21 && aces > 0) {
            sum -= 10;  // turning an Ace from 11 → 1
            aces--;
        }

        return sum;
    }


    public boolean isBust(boolean dealer) {
        return getScoreBlackJack(dealer) > 21;
    }
    
    public boolean isBust(boolean dealer, int Bust) {
        return getScoreBlackJack(dealer) > Bust;
    }

	public int getScoreArcana() {
		int sum = 0;

        for (Card c : cards) {
            if (!c.isRevealed()) continue;

            int value = c.getScore(); // Assuming Ace returns 11 here
         

            sum += value;
        }

        return sum;
	}

	public boolean isBustArcana() {
		return getScoreArcana() > 41;
	}
}
