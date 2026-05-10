package hu.elte.sztech.azulejos.vehicles;

import hu.elte.sztech.azulejos.core.GameEngine;
import hu.elte.sztech.azulejos.worldmap.facilities.Material;
import hu.elte.sztech.azulejos.worldmap.facilities.Facility;
import hu.elte.sztech.azulejos.worldmap.City;
import hu.elte.sztech.azulejos.worldmap.*;

public class SmallTruck extends Vehicle
{
    protected static final float DEFAULT_SPEED = 7f;
    protected static final int DEFAULT_CAPACITY = 15;
    protected static final int DEFAULT_MAINTENANCECOST = 8;

    protected final Material material;
    public Facility a;
    protected City b;

    public Tile cityTile;

    private boolean headingToCity = false;

    public SmallTruck(Material material, Facility from, City to)
    {
        super(from != null ? from.getX() : 0, from != null ? from.getY() : 0);
        this.material = material;
        this.a = from;
        this.b = to;

        this.speed = DEFAULT_SPEED;
        this.capacity = DEFAULT_CAPACITY;
        this.maintenanceCost = DEFAULT_MAINTENANCECOST;
        this.price = 1700;
        this.maxAge = 10;
    }

    private void pickup()
    {
        if (a == null) return;

        int spaceLeft = this.capacity - this.currentLoad;

        if (spaceLeft > 0) {
            int takenAmount = a.extractMaterials(spaceLeft);
            this.currentLoad += takenAmount;
            System.out.println("Small Truck picked up " + takenAmount + " pieces. Current load: " + this.currentLoad);
        }
    }
    private void unload()
    {
        if (this.currentLoad > 0) {
            int revenue = this.currentLoad * this.material.value;

            hu.elte.sztech.azulejos.core.Player.addMoney(revenue);

            System.out.println("Small truck unloaded " + this.currentLoad + " pieces. Profit: " + revenue);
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

        if (headingToCity) {
            unload();
            age++;
            if (age >= maxAge) needsRepair = true;
            if (needsRepair) {
                goToNearestRepairShop(GameEngine.currentMap);
                return;
            }
            headingToCity = false;
            if (arrivalTile != null) endTile = arrivalTile;
        } else {
            pickup();
            headingToCity = true;
            if (cityTile != null) endTile = cityTile;
        }
    }
}
