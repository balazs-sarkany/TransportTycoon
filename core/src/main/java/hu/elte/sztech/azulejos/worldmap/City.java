package hu.elte.sztech.azulejos.worldmap;

import hu.elte.sztech.azulejos.core.Player;
import hu.elte.sztech.azulejos.vehicles.Passenger;
import hu.elte.sztech.azulejos.worldmap.facilities.Material;

public class City extends Sprite {

    public int productionValue;
    public int paperStock;
    public int vehiclePartsStock;
    public Passenger[] passengers;

    // VEHICLE SPAWN
    public int spawnX = -1;
    public int spawnY = -1;

    public int spawnDirX = 1;
    public int spawnDirY = 0;

    public int arrivalX = -1;
    public int arrivalY = -1;
    public City(int x, int y, int w, int h) {
        super(x, y, w, h);
    }

    private void pay(int sum) {
        Player.addMoney(sum);
    }
}
