package hu.elte.sztech.azulejos;

import java.awt.*;

public class Tile extends Sprite {

    public boolean buildable;

    private TileLayer[] layers;
    private Sprite occupant;

    public Tile(int x, int y, int w, int h, Image img) {
        super(x, y, w, h, img);
    }

    public void addLayer(TileLayer layer) {
    }

    public void removeLayer(TileLayer layer) {
    }

    public TileLayer getLayer(LayerType type) {
        return null;
    }

    public boolean hasLayer(LayerType type) {
        return false;
    }

    public Sprite getOccupant() {
        return null;
    }

    public void setOccupant(Sprite o) {
    }

    public boolean isOccupied() {
        return false;
    }
}
