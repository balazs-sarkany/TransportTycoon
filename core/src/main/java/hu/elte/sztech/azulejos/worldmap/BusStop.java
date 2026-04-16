package hu.elte.sztech.azulejos.worldmap;

import hu.elte.sztech.azulejos.vehicles.Passenger;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BusStop extends Sprite {

    public int id;
    public int cost;

    private List<Passenger> passengersWaiting;

    public BusStop(int id, int cost) {
        super(0, 0, 1, 2);
        this.id = id;
        this.cost = cost;
        passengersWaiting = new ArrayList<>();
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    private void passengersLeaving(Passenger[] passengers) {

        for (Passenger p : passengers) {
            passengersWaiting.remove(p);
        }

    }

    private void passengersArriving(Passenger[] passengers) {

        for (Passenger p : passengers) {
            passengersWaiting.add(p);
        }

    }

    @Override
    public void draw(Graphics g) {
        g.setColor(Color.YELLOW); //Majd a kép
    }

    //To be continued:
    //spawnPassenger()
    public List<Passenger> getWaitingPassengers() {return passengersWaiting;}
    //hasPassengers()
}
