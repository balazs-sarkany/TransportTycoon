package hu.elte.sztech.azulejos;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BusStop extends TileLayer {

    public int id;
    public int cost;

    private List<Passenger> passengersWaiting;

    public BusStop(int id, int cost) {
        this.id = id;
        this.cost = cost;
        passengersWaiting = new ArrayList<>();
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
    //getWaitingPassengers()
    //hasPassengers()
}
