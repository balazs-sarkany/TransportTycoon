package hu.elte.sztech.azulejos;

import java.awt.*;

public class Forest extends Sprite {

    public int treeCount;
    public int production;
    public boolean isRemovable;
    public int removeCost;

    public Forest(int x, int y, int w, int h, Image img) {
        super(x, y, w, h, img);
    }

    public void grow() {
    }

    public void spread(Tile tile) {
    }
}
