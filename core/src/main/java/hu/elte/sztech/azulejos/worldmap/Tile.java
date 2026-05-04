package hu.elte.sztech.azulejos.worldmap;

import java.util.ArrayList;
import java.util.List;

public class Tile extends Sprite {

    public boolean buildable;

    private List<TileLayer> layers;
    private Sprite occupant;

    public Tile(int x, int y, int w, int h) {
        super(x, y, w, h);
        layers = new ArrayList<>();
    }

    public void addLayer(TileLayer layer) {
        if (layer == null) return;

        if (hasLayer(layer.getLayerType())) return;

        layers.add(layer);
    }

    public void removeLayer(TileLayer layer) {
        layers.remove(layer);
    }

    public TileLayer getLayer(LayerType type) {
        for (TileLayer layer : layers) {
            if (layer.getLayerType() == type) {
                return layer;
            }
        }
        return null;
    }

    public boolean hasLayer(LayerType type) {
        return getLayer(type) != null;
    }

    public Sprite getOccupant() {
        return occupant;
    }

    public void setOccupant(Sprite o) {
        this.occupant = o;
    }

    public boolean isOccupied() {
        return occupant != null;
    }

    public float getSpeedMultiplier() {
        TileLayer layer = getLayer(LayerType.ROAD);
        if (layer instanceof Road) {
            return ((Road) layer).speedLimit;
        }
        return 1.0f;
    }
}
