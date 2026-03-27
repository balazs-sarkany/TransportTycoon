package hu.elte.sztech.azulejos;

import java.util.ArrayList;
import java.util.List;

public class Taxi extends Vehicle
{
    protected static final float DEFAULT_SPEED = 2.0f;
    protected static final int DEFAULT_CAPACITY = 4;
    protected static final int DEFAULT_MAINTENANCECOST = 8;

    protected List<Passenger> passengers;
    protected List<BusStop> stops;

    public Taxi(int gridX, int gridY)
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
