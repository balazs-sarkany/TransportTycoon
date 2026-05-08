package hu.elte.sztech.azulejos.worldmap;

public class Road extends TileLayer {

    public int direction = 0;   // később: 0=straight, 1=turn, stb.
    public int cost = 1;        // alap költség (később Player kezeli)
    public boolean isRemovable = true;
    public float speedLimit = 1.0f;
    public int length = 2;

    public Road() {
        this.layerType = LayerType.ROAD;
    }

    @Override
    public void draw(java.awt.Graphics g) {

    }
}
