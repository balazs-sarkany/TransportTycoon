package hu.elte.sztech.azulejos.worldmap;

import hu.elte.sztech.azulejos.core.*;

public class Forest extends Sprite {

    public int treeCount = 1;
    public final int maxTreeCount = 4;
    public int production = 2;
    public boolean isRemovable;
    public int removeCost;

    public int spawnX = -1;
    public int spawnY = -1;
    public int spawnDirX = 1;
    public int spawnDirY = 0;
    public int arrivalX = -1;
    public int arrivalY = -1;

    private float spreadTimer = 0f;
    private static final float SPREAD_INTERVAL = 15f; // 15 másodperc

    public String materialType = "";
    public int currentLoad = 0;

    //PRODUCTION
    private float productionCounter = 0f;
    private float productionInterval = 1f;
    public int capacity = 70;

    public Forest(int x, int y, int w, int h) {
        super(x, y, w, h);
    }

    public void grow() {
        treeCount++;
        production++; // EZ MIERT??
    }

    public void spread(Tile tile) {
        if (tile == null) return;

        if (tile.buildable && tile.getOccupant() == null) {
            Forest newForest = new Forest(tile.getX(), tile.getY(), 1, 1);
            tile.setOccupant(newForest);
        }
    }

    public void update(float delta, Map map) {
        spreadTimer += delta;

        if (spreadTimer < SPREAD_INTERVAL) return;
        spreadTimer = 0;

         // 1/3 esély
        if (Math.random() > (1.0 / 3.0)) return;

        if (treeCount < maxTreeCount) {
            grow();
        } else {
            trySpread(map);
        }
    }

    public int extractMaterials(int amount) {
        int taken = Math.min(currentLoad, amount);
        currentLoad -= taken;
        return taken;
    }

    private void trySpread(Map map) {
        int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};
        int[] d = dirs[(int)(Math.random() * dirs.length)];

        int nx = this.getX() + d[0] * this.getWidth();
        int ny = this.getY() + d[1] * this.getHeight();
        int w = this.getWidth();
        int h = this.getHeight();

        if (!canSpreadTo(map, nx, ny, w, h)) return;
        synchronized (map) {
            for (int tx = nx; tx < nx + w; tx++) {
                for (int ty = ny; ty < ny + h; ty++) {
                    Tile t = map.getTile(tx, ty);
                    if (t == null || t.isOccupied() || !t.buildable) return;
                }
            }
        }
        Forest nf = new Forest(nx, ny, w, h);
        nf.isRemovable = true;
        map.getForests().add(nf);

        for (int tx = nx; tx < nx + w; tx++) {
            for (int ty = ny; ty < ny + h + 1; ty++) {
                Tile t = map.getTile(tx, ty);
                if (t != null) t.setOccupant(nf);
            }
        }

        map.placeForestVisual(nx, ny);
    }

    private boolean canSpreadTo(Map map, int nx, int ny, int w, int h) {
        for (int tx = nx; tx < nx + w; tx++) {
            for (int ty = ny; ty < ny + h; ty++) {
                Tile t = map.getTile(tx, ty);
                if (t == null) return false;
                if (!t.buildable) return false;
                if (t.isOccupied()) return false;
                if (t.hasLayer(LayerType.ROAD)) return false;
                // később: folyó, város, épület stb.
            }
        }
        return true;
    }

    public void produce(float delta, Timer timer) {
        if (timer.getStatus() == TimeStat.PAUSED) return;

        float speedMultiplier = 1.0f;
        if (timer.getStatus() == TimeStat.FAST_2X) speedMultiplier = 2.0f;
        else if (timer.getStatus() == TimeStat.FAST_4X) speedMultiplier = 4.0f;

        productionCounter += delta * speedMultiplier;

        if (productionCounter >= productionInterval) {
            currentLoad += production;
            if (currentLoad > capacity) currentLoad = capacity;
            productionCounter = 0;
        }
    }


    //To be continued
    //MAX_TREES
    //spreadChance
    //growthRate
}
