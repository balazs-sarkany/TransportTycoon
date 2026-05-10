package hu.elte.sztech.azulejos.worldmap;

import hu.elte.sztech.azulejos.core.Player;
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

    public void entersRepairShop(Vehicle v)
    {
        if (v != null)
        {
            vehicles.add(v);
            v.inRepair = true;
            v.remainingRepairTime = DEFAULT_REPAIR_TIME;
        }
    }

    public void update(float delta) {
        for (Vehicle v : new ArrayList<>(vehicles)) {
            if (v.inRepair) {
                v.remainingRepairTime -= delta;
                if (v.remainingRepairTime <= 0) {
                    v.remainingRepairTime = 0;
                    int repairCost = v.price / 20;
                    Player.addMoney(-repairCost);
                    v.inRepair = false;
                    v.age = 0;
                    v.needsRepair = false;
                    vehicles.remove(v);
                }
            }
        }
    }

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
