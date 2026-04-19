package hu.elte.sztech.azulejos.worldmap.facilities;

import hu.elte.sztech.azulejos.worldmap.Sprite;
import hu.elte.sztech.azulejos.core.TimeStat;
import hu.elte.sztech.azulejos.core.Timer;

public abstract class Facility extends Sprite {

    //protected int price;
    protected int productionAmount;
    protected boolean connectedToCity;
    protected int capacity;
    protected int currentLoad;

    protected float productionCounter = 0f; // ido a termeles ota
    protected float productionInterval = 1f; // milyen gyakran termel

    public int spawnX = -1;
    public int spawnY = -1;
    public int spawnDirX = 1;
    public int spawnDirY = 0;
    public int arrivalX = -1;
    public int arrivalY = -1;

    public String materialType = "";
    public String acceptedMaterial = "";

    public Facility(int x, int y, int w, int h)
    {
        super(x, y, w, h);
        this.connectedToCity = false;
        this.currentLoad = 0;
    }

    public void produce(float delta, Timer timer) {
        if (timer.getStatus() == TimeStat.PAUSED) return;

        float speedMultiplier = 1.0f;
        if (timer.getStatus() == TimeStat.FAST_2X) speedMultiplier = 2.0f;
        else if (timer.getStatus() == TimeStat.FAST_4X) speedMultiplier = 4.0f;

        productionCounter += delta * speedMultiplier;

        if (productionCounter >= productionInterval)
        {
            currentLoad += productionAmount;
            if (currentLoad > capacity) currentLoad = capacity;
            productionCounter = 0;
        }
    }

    public int extractMaterials(int maxAmountRequested) {
        int amountToTake = Math.min(this.currentLoad, maxAmountRequested);
        this.currentLoad -= amountToTake;
        return amountToTake;
    }
}
