package hu.elte.sztech.azulejos.vehicles;

import hu.elte.sztech.azulejos.core.GameEngine;
import hu.elte.sztech.azulejos.core.Player;
import hu.elte.sztech.azulejos.ui.GameScreen;
import hu.elte.sztech.azulejos.worldmap.BusStop;
import hu.elte.sztech.azulejos.worldmap.Map;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Bus extends Vehicle
{
    protected static final float DEFAULT_SPEED = 5.5f;
    protected static final int DEFAULT_CAPACITY = 40;
    protected static final int DEFAULT_MAINTENANCECOST = 10;

    protected List<Passenger> passengers;
    protected List<BusStop> stops;

    private int currentStopIndex = 0;
    public Bus(int gridX, int gridY)
    {
        super(gridX, gridY);
        this.passengers = new ArrayList<>(capacity);
        this.stops = new ArrayList<>();
        this.speed = DEFAULT_SPEED;
        this.capacity = DEFAULT_CAPACITY;
        this.maintenanceCost = DEFAULT_MAINTENANCECOST;
    }

    public void onBoarding(List<Passenger> passengers)
    {
        BusStop currentStop = stops.get(currentStopIndex);
        List<Passenger> waiting = currentStop.getWaitingPassengers();
        Iterator<Passenger> it = waiting.iterator();

        while (it.hasNext() && passengers.size() < capacity) {
            Passenger p = it.next();
            passengers.add(p);
            it.remove();
        }
    }
    public void offBoarding(List<Passenger> passengers)
    {
        int droppedOffCount = 0;
        BusStop currentStop = stops.get(currentStopIndex);
        Iterator<Passenger> it = passengers.iterator();
        while (it.hasNext()) {
            Passenger p = it.next();
            if (p.getTarget() == currentStop) {
                it.remove();
                droppedOffCount++;
            }
        }

        if (droppedOffCount > 0) {
            int revenue = droppedOffCount * 5;
            Player.addMoney(revenue);
            System.out.println("Got off " + droppedOffCount + " passengers. Profit: " + revenue);
        }
    }

    @Override
    protected void onDestinationReached() {
        List<BusStop> stops = GameEngine.player.busStops;

        if (stops == null || stops.size() < 2) return;

        BusStop currentStop = stops.get(currentStopIndex);
        offBoarding(passengers);
        onBoarding(currentStop.getWaitingPassengers());
        Player.addMoney(passengers.size() * 2);
        System.out.println("Money added because of passengers: " + passengers.size() * 2);

        currentStopIndex = (currentStopIndex + 1) % stops.size();
        BusStop nextStop = stops.get(currentStopIndex);

        Map map = GameEngine.currentMap;
        currentStopIndex = (currentStopIndex + 1) % stops.size();
        this.startTile = map.getTile((int)this.gridX, (int)this.gridY);
        this.endTile = map.getTile(nextStop.getX(), nextStop.getY());
        this.path = map.findShortestPath(this.startTile, this.endTile);
    }
}
