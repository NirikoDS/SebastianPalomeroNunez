package logic.components;

import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;

public class PokerCard extends Card {

    private static final int COLUMNS = 13;
    private static final int ROWS = 4;
    private static final int TOTAL = COLUMNS * ROWS; // \
    
    private int index;
    
    private static final String spritePath = "/cards/cards.png";
    private Image spriteSheet;

    /** 
     * index: 0..22 for front cards 
     * last tile (23) is used as back
     */
    public PokerCard(int index) {
        super();
        this.index = index;
        
        if (index < 0 || index >= TOTAL) {
            throw new IllegalArgumentException("Index out of range");
        }

        // Load spritesheet
        spriteSheet = new Image(getClass().getResource(spritePath).toExternalForm());

        double tileWidth = spriteSheet.getWidth() / COLUMNS;
        double tileHeight = spriteSheet.getHeight() / ROWS;

        // Set front and back images using the scaling methods
        setFront(extractTile(index, tileWidth, tileHeight));
    }

    /** Extract a tile from the sheet based on linear index */
    private Image extractTile(int index, double tileWidth, double tileHeight) {
        int col = index % COLUMNS;
        int row = index / COLUMNS;

        return new WritableImage(
                spriteSheet.getPixelReader(),
                (int) (col * tileWidth),
                (int) (row * tileHeight),
                (int) tileWidth,
                (int) tileHeight
        );
    }
    
    @Override
    public int getScore() {
    		if (index == 0 || index == 13 || index == 26 || index == 39) return 11;
		return index % COLUMNS>9?10: index % COLUMNS+1;
    }
}
