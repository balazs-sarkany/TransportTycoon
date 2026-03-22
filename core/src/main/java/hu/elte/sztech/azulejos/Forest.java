package hu.elte.sztech.azulejos;

import java.awt.*;

public class Forest extends Sprite {

    public int treeCount;
    public int production;
    public boolean isRemovable;
    public int removeCost;

    public Forest(int x, int y, int w, int h) {
        super(x, y, w, h);
    }

    public void grow() {
        treeCount++;
        production++;
    }

    public void spread(Tile tile) {
        if (tile == null) return;

        if (tile.buildable && tile.getOccupant() == null) {
            Forest newForest = new Forest(tile.getX(), tile.getY(), 1, 1, image); //IMAGE TODO!!!
            tile.setOccupant(newForest);
        }
    }

    //To be continued
    //MAX_TREES
    //spreadChance
    //growthRate
}
