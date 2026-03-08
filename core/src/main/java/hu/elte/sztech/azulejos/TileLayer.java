package hu.elte.sztech.azulejos;

import java.awt.Graphics;

public abstract class TileLayer {

    protected LayerType layerType;

    public LayerType getLayerType() {
        return layerType;
    }

    public abstract void draw(Graphics g);
}
