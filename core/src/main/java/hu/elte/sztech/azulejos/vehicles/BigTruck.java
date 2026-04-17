package hu.elte.sztech.azulejos.vehicles;

import hu.elte.sztech.azulejos.worldmap.City;
import hu.elte.sztech.azulejos.worldmap.facilities.Facility;
import hu.elte.sztech.azulejos.worldmap.facilities.Material;

public class BigTruck extends Vehicle
{
    protected static final float DEFAULT_SPEED = 4f;
    protected static final int DEFAULT_CAPACITY = 30;
    protected static final int DEFAULT_MAINTENANCECOST = 15;

    protected final Material material;
    protected Facility a;
    protected City b;

    private boolean headingToCity = false;

    public BigTruck(Material material, Facility from, City to)
    {
        super(from != null ? from.getX() : 0, from != null ? from.getY() : 0);
        this.material = material;
        this.a = from;
        this.b = to;

        this.speed = DEFAULT_SPEED;
        this.capacity = DEFAULT_CAPACITY;
        this.maintenanceCost = DEFAULT_MAINTENANCECOST;
        this.price = 2100;
    }
    private void pickup()
    {
        if (a == null) return;

        int spaceLeft = this.capacity - this.currentLoad;

        if (spaceLeft > 0) {
            int takenAmount = a.extractMaterials(spaceLeft);
            this.currentLoad += takenAmount;
            System.out.println("Big Truck picked up " + takenAmount + " pieces. Current load: " + this.currentLoad);
        }
    }
    private void unload()
    {
        if (this.currentLoad > 0) {
            int revenue = this.currentLoad * this.material.value;

            hu.elte.sztech.azulejos.core.Player.addMoney(revenue);

            System.out.println("Big truck unloaded " + this.currentLoad + " pieces. Profit: " + revenue);
            this.currentLoad = 0;
        }
    }

    @Override
    protected void onDestinationReached() {
        if (headingToCity) {
            unload();
            headingToCity = false;
        } else {
            pickup();
            headingToCity = true;
        }
    }
}

