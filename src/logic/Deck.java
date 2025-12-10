package logic;

import logic.components.ArcanaCard;
import logic.components.Card;
import logic.components.PokerCard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import app.AppModel;

public class Deck {

    private List<Card> cards = new ArrayList<>();
    private int drawIndex = 0;
    private int deckType;
    
    private AppModel model;
    
    public Deck(int type) {
        this.deckType = type;
    		reset();
    }
    
    public void customize(AppModel model) {
    		deckType = 2;
    		this.model = model;
    		reset();
    }
    
    /** Fill deck with cards and shuffle */
    public void reset() {
    		switch (deckType) {
    			case 1: 
    				cards.clear();
    		        // Example: 22 cards (ArcanaCard indices 0-21)
    		        for (int i = 0; i < 52; i++) {
    		            cards.add(new PokerCard(i));
    		        }
    		        Collections.shuffle(cards);
    		        drawIndex = 0;
    				return;
    			case 2:
    				cards.clear();
    				int suit = model.getCustomSuit();
    				int[] custom = model.getCustom();
    				for (int j = 0; j < 13; j++) {
        				for (int i = 0; i < custom[j]; i++) {
        					System.out.println(j + 13*suit);
        					cards.add(new PokerCard(j + 13*suit));

        				}
    				}
    				Collections.shuffle(cards);
    		        drawIndex = 0;
    				return;
    				
    			case 3: 
    				cards.clear();
    		        // Example: 22 cards (ArcanaCard indices 0-21)
    		        for (int i = 1; i < 24; i++) {
    		        		if (i == 22) continue;
    		            cards.add(new ArcanaCard(i));
    		        }
    		        Collections.shuffle(cards);
    		        drawIndex = 0;
    				return;
    		}
    }

    /** Draw the next card */
    public Card draw() {
        if (drawIndex >= cards.size()) {
            reset(); // reshuffle if deck is empty
        }
        return cards.get(drawIndex++);
    }
}
