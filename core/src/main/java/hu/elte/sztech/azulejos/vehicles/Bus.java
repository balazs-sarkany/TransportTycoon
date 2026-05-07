package hu.elte.sztech.azulejos.vehicles;

import hu.elte.sztech.azulejos.core.GameEngine;
import hu.elte.sztech.azulejos.core.Player;
import hu.elte.sztech.azulejos.ui.GameScreen;
import hu.elte.sztech.azulejos.worldmap.BusStop;
import hu.elte.sztech.azulejos.worldmap.Map;
import hu.elte.sztech.azulejos.worldmap.Sprite;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Bus extends Vehicle
{
    protected static final float DEFAULT_SPEED = 5.5f;
    protected static final int DEFAULT_CAPACITY = 40;
    protected static final int DEFAULT_MAINTENANCECOST = 10;

    protected List<Passenger> passengers;
    public List<BusStop> stops;

    private int currentStopIndex = 0;
    public Bus(int gridX, int gridY)
    {
        super(gridX, gridY);
        this.passengers = new ArrayList<>();
        this.stops = new ArrayList<>();
        this.speed = DEFAULT_SPEED;
        this.capacity = DEFAULT_CAPACITY;
        this.maintenanceCost = DEFAULT_MAINTENANCECOST;
        this.price = 1900;
    }

    public void onBoarding()
    {
        int spaceLeft = capacity - passengers.size();
        int boarded = Math.min(spaceLeft, 3);
        for (int i = 0; i < boarded; i++)
        {
            passengers.add(new Passenger(null, null));
        }
        System.out.println("Bus boarded " + boarded + " passengers.");
    }

    public void offBoarding()
    {
        int droppedOff = passengers.size() / 2;
        for (int i = 0; i < droppedOff; i++) {
            passengers.remove(0);
        }
        if (droppedOff > 0) {
            int revenue = droppedOff * 5;
            Player.addMoney(revenue);
            System.out.println("Bus dropped off " + droppedOff + " passengers. Profit: " + revenue);
        }
    }

    @Override
    protected void onDestinationReached() {
        if (stops == null || stops.size() < 2) return;

        offBoarding();
        onBoarding();

        currentStopIndex = (currentStopIndex + 1) % stops.size();
        Sprite nextStop = stops.get(currentStopIndex);

        Map map = GameEngine.currentMap;
        this.startTile = map.getTile((int)this.gridX, (int)this.gridY);
        this.endTile = map.getTile(nextStop.getX(), nextStop.getY());
        this.path = map.findShortestPath(this.startTile, this.endTile);
        if (this.path.isEmpty()) {
            this.path = map.findShortestPath(this.endTile, this.startTile);
            java.util.Collections.reverse(this.path);
        }
    }
}
