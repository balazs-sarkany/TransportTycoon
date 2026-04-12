package hu.elte.sztech.azulejos.vehicles;

import hu.elte.sztech.azulejos.worldmap.BusStop;

import java.util.ArrayList;
import java.util.List;

public class Bus extends Vehicle
{
    protected static final float DEFAULT_SPEED = 5.5f;
    protected static final int DEFAULT_CAPACITY = 40;
    protected static final int DEFAULT_MAINTENANCECOST = 10;

    protected List<Passenger> passengers;
    protected List<BusStop> stops;

    public Bus(int gridX, int gridY)
    {
        super(gridX, gridY);
        this.passengers = new ArrayList<>(capacity);
        this.stops = new ArrayList<>();
        this.speed = DEFAULT_SPEED;
        this.capacity = DEFAULT_CAPACITY;
        this.maintenanceCost = DEFAULT_MAINTENANCECOST;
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
