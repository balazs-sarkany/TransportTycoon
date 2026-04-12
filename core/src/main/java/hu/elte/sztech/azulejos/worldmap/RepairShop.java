package hu.elte.sztech.azulejos.worldmap;

import hu.elte.sztech.azulejos.vehicles.Vehicle;
import hu.elte.sztech.azulejos.worldmap.facilities.Facility;

import java.util.ArrayList;
import java.util.List;

public class RepairShop extends Facility {

    private List<Vehicle> vehicles;
    private Map map;
    private final float DEFAULT_REPAIR_TIME = 5.0f;

    public RepairShop(int x, int y, int w, int h, Map map)
    {
        super(x, y, w, h);
        vehicles = new ArrayList<>();
        this.map = map;
    }

    // MERGELVE A VEHICLES BRANCHEL NINCS ERROR
    /*public void entersRepairShop(Vehicle v)
    {
        if (v != null)
        {
            vehicles.add(v);
            v.inRepair = true;
            v.remainingRepairTime = DEFAULT_REPAIR_TIME;
        }
    }

    public void update(float delta)
    {
        for(Vehicle v : vehicles)
        {
            if (v.inRepair)
            {
                float remaining = v.remainingRepairTime - delta;
                if (remaining <= 0)
                {
                    remaining = 0;
                    v.inRepair = false;
                }
                v.remainingRepairTime = remaining;
            }
        }
    }*/

    public void repairVehicle(Vehicle v)
    {
        if (v == null) return;
        v.inRepair = false;
        v.repairCount++;
        vehicles.remove(v);
    }

    public void buyVehicle(Vehicle v)
    {
        if (v == null) return;
        this.vehicles.add(v);
        if (map != null)
        {
            vehicles.add(v);
        }
    }
}
