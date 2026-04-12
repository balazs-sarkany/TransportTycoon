package hu.elte.sztech.azulejos.worldmap;

import java.awt.Graphics;

public abstract class TileLayer {

    public LayerType layerType;

    public LayerType getLayerType() {
        return layerType;
    }

    public abstract void draw(Graphics g);
}
