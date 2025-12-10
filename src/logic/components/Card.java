package logic.components;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import javafx.scene.transform.Rotate;

public abstract class Card {

    protected Image front;
    protected Image back;
    protected ImageView view;

    protected double width = 65;
    protected double height = 90;

    protected boolean faceUp = false;

    public Card() {
        // Initialize ImageView
        view = new ImageView();
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setPreserveRatio(false);
        view.setRotationAxis(Rotate.Y_AXIS);
    }

    /** Set front image and scale it to card size */
    protected void setFront(Image img) {
        this.front = img;
        if (faceUp) {
            view.setImage(front);
        }
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setPreserveRatio(false);
    }

    /** Set back image and scale it to card size */
    public void setBack(Image img) {
        this.back = img;
        if (!faceUp) {
            view.setImage(back);
        }
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setPreserveRatio(false);
    }

    /** Returns the node so the scene can render it */
    public Node getNode() {
        return view;
    }

    /** Draw the card at a specific position */
    public void draw(double x, double y) {
        view.setTranslateX(x);
        view.setTranslateY(y);
    }

    /** Smooth movement animation */
    public void moveTo(double x, double y, double ms) {
        TranslateTransition tt = new TranslateTransition(Duration.millis(ms), view);
        tt.setToX(x);
        tt.setToY(y);
        tt.setInterpolator(Interpolator.EASE_BOTH);
        tt.play();
    }

    /** Flip animation (back ↔ front) */
    public void reveal() {
    		if(faceUp)return; // ONLY FACEUP
    		faceUp = true;
        RotateTransition rt1 = new RotateTransition(Duration.millis(150), view);
        rt1.setFromAngle(0);
        rt1.setToAngle(90);

        RotateTransition rt2 = new RotateTransition(Duration.millis(150), view);
        rt2.setFromAngle(90);
        rt2.setToAngle(0);

        rt1.setOnFinished(e -> {
                view.setImage(front);
                faceUp = true;
            }
        );

        SequentialTransition flip = new SequentialTransition(rt1, rt2);
        flip.play();
    }
    
    public boolean isRevealed() {
    		return faceUp;
    }
    
    public int getScore() {
		return 0;
    }
}
