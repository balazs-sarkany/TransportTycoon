package hu.elte.sztech.azulejos.worldmap;

public class Road extends TileLayer {

    public boolean isRemovable = true;
    public float speedLimit = 1.0f;

    public Road() {
        this.layerType = LayerType.ROAD;
    }

    @Override
    public void draw(java.awt.Graphics g) {

    }
}
