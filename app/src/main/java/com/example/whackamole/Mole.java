package com.example.whackamole;

import android.widget.ImageView;

/**
 * Represents a single mole hole on the 3 x 3 game board.
 *
 * <p>A mole is either visible (the mole picture is shown) or hidden (the empty hole picture is
 * shown). The image switching is driven by {@link GameLogic}; this class only holds the state.</p>
 */
public class Mole {

    private final int index;
    private final ImageView imageView;
    private boolean isVisible;

    /**
     * @param index     position on the board, 0 (top left) to 8 (bottom right)
     * @param imageView the ImageView that draws this hole
     */
    public Mole(int index, ImageView imageView) {
        this.index = index;
        this.imageView = imageView;
        this.isVisible = false;
    }

    public int getIndex() {
        return index;
    }

    public ImageView getImageView() {
        return imageView;
    }

    public boolean isVisible() {
        return isVisible;
    }

    public void setVisible(boolean visible) {
        this.isVisible = visible;
    }
}
