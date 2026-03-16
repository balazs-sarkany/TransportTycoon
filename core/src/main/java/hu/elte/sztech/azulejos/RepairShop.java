package hu.elte.sztech.azulejos;

import java.awt.*;

public class RepairShop extends Facility {

    public Vehicle[] vehicles;

    public RepairShop(int x, int y, int w, int h) {
        super(x, y, w, h);
    }

    public void repairVehicle(Vehicle v) {
    }

    public Vehicle buyVehicle(String type) {
        return null;
    }
}
