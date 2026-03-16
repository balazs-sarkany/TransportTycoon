package hu.elte.sztech.azulejos;

import java.awt.*;

public class City extends Sprite {

    public RepairShop[] repairShop;
    public int productionValue;
    public int paperStock;
    public int vehiclePartsStock;
    public Passenger[] passengers;

    private int happyPassengers;

    public City(int x, int y, int w, int h, Image img) {
        super(x, y, w, h, img);
    }

    private void receiveProduct(Material material, int sum) {
        switch(material.getType()) {

            case PAPER:
                paperStock += sum;
                break;
            case VEHICLE_PARTS:
                vehiclePartsStock += sum;
                break;
            default:
                throw new IllegalStateException("Unexpected value: " + material.getType());
        }

        pay(sum * productionValue);
    }

    private void pay(int sum) {
        Player.addMoney(sum);
    }
}
