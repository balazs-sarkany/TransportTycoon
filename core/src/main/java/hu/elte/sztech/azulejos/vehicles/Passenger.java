package hu.elte.sztech.azulejos.vehicles;

import hu.elte.sztech.azulejos.worldmap.BusStop;

public class Passenger {

    private BusStop currentStop;
    private BusStop target;

    public Passenger(BusStop currentStop, BusStop target) {
        this.currentStop = currentStop;
        this.target = target;
    }

    public BusStop getCurrentStop() {
        return currentStop;
    }

    public BusStop getTarget() {
        return target;
    }

    public void setCurrentStop(BusStop stop) {
        this.currentStop = stop;
    }

    public boolean reachedDestination(BusStop stop) {
        return stop == target;
    }

    public void setTarget(BusStop target) { this.target = target; }
}
