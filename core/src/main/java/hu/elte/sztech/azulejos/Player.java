package hu.elte.sztech.azulejos;

import java.util.ArrayList;
import java.util.List;

public class Player
{
    private static int stock;
    private List<Vehicle> vehicles;

    public Player()
    {
        this.stock = 0;
        this.vehicles = new ArrayList<>();
    }

    public void sellVehicle(Vehicle vehicle)
    {
        // TODO
    }

    public void buyVehicle(Vehicle vehicle)
    {
        // TODO
    }

    public void buildBridge(Bridge bridge)
    {
        // TODO, build hova?

    }

    public void buildRepairShop(RepairShop rs)
    {
        // TODO
    }

    public void buildRoad(Road road)
    {
        // TODO
    }

    public void buildBusStop(BusStop busStop)
    {
        // TODO
    }

    public static void addMoney(int amount) {
        stock += amount;
    }
}
