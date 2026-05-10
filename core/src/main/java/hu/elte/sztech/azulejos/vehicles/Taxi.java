package hu.elte.sztech.azulejos.vehicles;

import hu.elte.sztech.azulejos.core.GameEngine;
import hu.elte.sztech.azulejos.core.Player;
import hu.elte.sztech.azulejos.worldmap.BusStop;
import hu.elte.sztech.azulejos.worldmap.Map;
import hu.elte.sztech.azulejos.worldmap.Sprite;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Taxi extends Vehicle
{
    protected static final float DEFAULT_SPEED = 8.5f;
    protected static final int DEFAULT_CAPACITY = 4;
    protected static final int DEFAULT_MAINTENANCECOST = 8;

    protected List<Passenger> passengers;
    public List<BusStop> stops;

    private int currentStopIndex = 0;
    public Taxi(int gridX, int gridY)
    {
        super(gridX, gridY);
        this.passengers = new ArrayList<>();
        this.stops = new ArrayList<>();

        this.speed = DEFAULT_SPEED;
        this.capacity = DEFAULT_CAPACITY;
        this.maintenanceCost = DEFAULT_MAINTENANCECOST;
        this.price = 1400;
        this.maxAge = 14;
    }

    public void onBoarding() {
        if (stops == null || currentStopIndex >= stops.size()) return;
        BusStop currentStop = stops.get(currentStopIndex);
        List<Passenger> waiting = currentStop.getWaitingPassengers();
        Iterator<Passenger> it = waiting.iterator();
        int boarded = 0;
        List<BusStop> otherStops = new ArrayList<>(stops);
        otherStops.remove(currentStop);
        while (it.hasNext() && passengers.size() < capacity) {
            Passenger p = it.next();
            if (!otherStops.isEmpty()) {
                p.setTarget(otherStops.get(new java.util.Random().nextInt(otherStops.size())));
            }
            passengers.add(p);
            it.remove();
            boarded++;
        }
        if (boarded > 0) System.out.println("Bus boarded " + boarded + " passengers.");
    }


    public void offBoarding() {
        if (stops == null || currentStopIndex >= stops.size()) return;
        BusStop currentStop = stops.get(currentStopIndex);
        Iterator<Passenger> it = passengers.iterator();
        int droppedOff = 0;
        while (it.hasNext()) {
            Passenger p = it.next();
            if (p.getTarget() == currentStop) {
                it.remove();
                droppedOff++;
            }
        }
        if (droppedOff > 0) {
            int revenue = droppedOff * 8;
            Player.addMoney(revenue);
            System.out.println("Taxi dropped off " + droppedOff + " passengers. Profit: " + revenue);
        }
        age++;
        if (age >= maxAge) needsRepair = true;
    }

    /**
     * necessary checks when reaching destination, such as needing repair
     */
    @Override
    protected void onDestinationReached() {
        if (inRepair) return;
        if (targetRepairShop != null) {
            targetRepairShop.entersRepairShop(this);
            targetRepairShop = null;
            return;
        }

        if (needsRepair) {
            goToNearestRepairShop(GameEngine.currentMap);
            return;
        }

        if (stops == null || stops.size() < 2) return;

        offBoarding();
        onBoarding();

        if (needsRepair) {
            goToNearestRepairShop(GameEngine.currentMap);
            return;
        }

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
