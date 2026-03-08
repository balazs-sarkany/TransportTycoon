package hu.elte.sztech.azulejos;

import java.awt.*;

public abstract class Facility extends Sprite {

    public int price;
    public int productionValue;
    private boolean connectedToCity;
    public int capacity;
    public int currentLoad;

    public Facility(int x, int y, int w, int h, Image img) {
        super(x, y, w, h, img);
    }

    public void removeProductCount(int sum) {
    }
}
