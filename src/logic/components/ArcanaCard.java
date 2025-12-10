package logic.components;

import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;

public class ArcanaCard extends Card {

    private static final int COLUMNS = 5;
    private static final int ROWS = 5;
    private static final int TOTAL = COLUMNS * ROWS; // 24
    
    private int index;
    
    private static final String spritePath = "/scenes/Arcana.png";
    private Image spriteSheet;

    /** 
     * index: 0..22 for front cards 
     * last tile (23) is used as back
     */
    public ArcanaCard(int index) {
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
    		if (index == 24) return 22;
		return index - 1;
    }
}
