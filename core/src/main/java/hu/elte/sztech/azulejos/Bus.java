package hu.elte.sztech.azulejos;

import java.util.ArrayList;
import java.util.List;

public class Bus extends Vehicle
{
    private List<Passenger> passengers;
    private List<BusStop> stops;

    public Bus(int gridX, int gridY, int speed, int capacity)
    {
        super(gridX, gridY, speed, capacity);
        this.passengers = new ArrayList<>(capacity);
        this.stops = new ArrayList<>();
    }

    public void onBoarding(Passenger[] passengers)
    {
        // TODO
    }
    public void offBoarding(Passenger[] passengers)
    {
        // TODO
    }
}
