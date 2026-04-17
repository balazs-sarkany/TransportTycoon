package hu.elte.sztech.azulejos.vehicles;

import hu.elte.sztech.azulejos.worldmap.facilities.Material;
import hu.elte.sztech.azulejos.worldmap.facilities.Facility;

public class SmallTruck extends Vehicle
{
    protected static final float DEFAULT_SPEED = 7f;
    protected static final int DEFAULT_CAPACITY = 15;
    protected static final int DEFAULT_MAINTENANCECOST = 8;

    protected final Material material;
    protected Facility a;
    protected Facility b;

    private boolean headingToCity = true;

    public SmallTruck(Material material, Facility from, Facility to)
    {
        super(from.getX(), from.getY());
        this.material = material;
        this.a = from;
        this.b = to;

        this.speed = DEFAULT_SPEED;
        this.capacity = DEFAULT_CAPACITY;
        this.maintenanceCost = DEFAULT_MAINTENANCECOST;
        this.price = 1700;
    }

    private void pickup()
    {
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
