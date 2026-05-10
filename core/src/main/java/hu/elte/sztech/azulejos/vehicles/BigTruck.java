package hu.elte.sztech.azulejos.vehicles;

import hu.elte.sztech.azulejos.core.GameEngine;
import hu.elte.sztech.azulejos.worldmap.*;
import hu.elte.sztech.azulejos.worldmap.facilities.*;

public class BigTruck extends Vehicle
{
    protected static final float DEFAULT_SPEED = 4f;
    protected static final int DEFAULT_CAPACITY = 30;
    protected static final int DEFAULT_MAINTENANCECOST = 15;

    public final Material material;
    public Sprite a;
    public Factory b;

    private boolean headingToFactory = false;

    public Tile factoryTile;

    public BigTruck(Material material, Sprite from, Factory to)
    {
        super(from != null ? from.getX() : 0, from != null ? from.getY() : 0);
        this.material = material;
        this.a = from;
        this.b = to;

        this.speed = DEFAULT_SPEED;
        this.capacity = DEFAULT_CAPACITY;
        this.maintenanceCost = DEFAULT_MAINTENANCECOST;
        this.price = 2100;
        this.maxAge = 8;
    }
    private void pickup()
    {
        if (a == null) return;

        int spaceLeft = this.capacity - this.currentLoad;

        if (spaceLeft > 0) {
            if (a instanceof Facility) {
                int takenAmount = ((Facility) a).extractMaterials(spaceLeft);
                this.currentLoad += takenAmount;
                System.out.println("Big Truck picked up " + takenAmount + " pieces. Current load: " + this.currentLoad);
            } else if (a instanceof Forest) {
                Forest forest = (Forest) a;
                int takenAmount = Math.min(forest.currentLoad, spaceLeft);
                forest.currentLoad -= takenAmount;
                this.currentLoad += takenAmount;
                System.out.println("Big Truck picked up " + takenAmount + " pieces from forest. Current load: " + this.currentLoad);
            }
        }
    }
    private void unload()
    {
        if (this.currentLoad > 0 && b != null) {
            b.receiveMaterials(this.currentLoad);
            System.out.println("Big truck unloaded " + this.currentLoad + " pieces to factory.");
            this.currentLoad = 0;
        }
    }

    /**
     * necessary checks when reaching destination, such as needing repair
     */
    @Override
    protected void onDestinationReached() {
        if (inRepair) return;
        if (targetRepairShop != null) {
            targetRepairShop.entersRepairShop(this);
            targetRepairShop = null;
            return;
        }

        if (needsRepair) {
            goToNearestRepairShop(GameEngine.currentMap);
            return;
        }

        if (headingToFactory) {
            unload();
            age++;
            if (age >= maxAge) needsRepair = true;
            if (needsRepair) {
                goToNearestRepairShop(GameEngine.currentMap);
                return;
            }
            headingToFactory = false;
            if (arrivalTile != null) endTile = arrivalTile;
        } else {
            pickup();
            headingToFactory = true;
            if (factoryTile != null) endTile = factoryTile;
        }
    }

    public void setDestinationFactory(Factory factory) {
        this.b = factory;
    }

}

