package logic;

import app.AppModel;
import logic.components.Card;

public abstract class Game {

    protected int money;

    public Game(int startingMoney) {
        this.money = startingMoney;
    }

    /** Add or remove money from the player's balance */
    public int updateMoney(int amount) {
        money += amount;
        return money;
    }

    /** Get current money */
    public int getMoney() {
        return money;
    }

    // ---- GAME FLOW (to be overridden by specific games) ---- //

    /** Reset the game state (hands, deck, board, etc.) */
    public abstract void reset();

    /** Determine winner in the game's own rules */
    public abstract String determineWinner();

	public Card drawPlayerCard() {
		return null;
	}

	public Hand getPlayerHand() {
		return null;
	}

	public Card drawDealerCard() {
		return null;
	}

	public Hand getDealerHand() {
		return null;
	}

	public boolean isPlayerBust() {
		// TODO Auto-generated method stub
		return false;
	}

	public int getDealerScore() {
		// TODO Auto-generated method stub
		return 0;
	}

	public int getPlayerScore() {
		// TODO Auto-generated method stub
		return 0;
	}

	public boolean playDealerTurn() {
		return false;
	}

	public void customize(AppModel model) {
		return;
	}

}
