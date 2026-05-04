package hu.elte.sztech.azulejos.worldmap;

import hu.elte.sztech.azulejos.vehicles.Passenger;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BusStop extends Sprite {

    public int id;
    public int cost;

    // A vizuális bottom tile koordinátái (ide kerül a passenger ikon)
    private int visualX;
    private int visualY;

    // --- Passenger spawn ---
    private static final float SPAWN_INTERVAL = 10f;
    private static final int   MAX_SPAWN       = 5;
    private static final int   MAX_WAITING      = 15;
    private float spawnTimer = 0f;
    private static final Random rng = new Random();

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
        // alapértelmezés, felülírja setVisualPosition ha meghívják
        this.visualX = x;
        this.visualY = y;
    }

    /**
     * Beállítja hova kerüljön a passenger ikon.
     * buildBusStop-ban hívandó, vx2/vy2 a visual sprite koordinátája.
     * A bottom tile = vx2, vy2+1 (mert vy2-re kerül a top, vy2+1-re a bottom).
     */
    public void setVisualPosition(int vx2, int vy2) {
        this.visualX = vx2;
        this.visualY = vy2;
    }

    public int getVisualX() { return visualX; }
    public int getVisualY() { return visualY; }

    public void update(float delta, List<BusStop> allStops) {
        spawnTimer += delta;
        if (spawnTimer >= SPAWN_INTERVAL) {
            spawnTimer = 0f;
            spawnPassengers(allStops);
        }
    }

    private void spawnPassengers(List<BusStop> allStops) {
        if (allStops == null || allStops.size() < 2) return;

        int free = MAX_WAITING - passengersWaiting.size();
        if (free <= 0) return;
        int count = Math.min(rng.nextInt(MAX_SPAWN) + 1, free); // 1..5, de max amit befogad
        for (int i = 0; i < count; i++) {
            BusStop target;
            int attempts = 0;
            do {
                target = allStops.get(rng.nextInt(allStops.size()));
                attempts++;
            } while (target == this && attempts < 10);

            if (target == this) continue;

            passengersWaiting.add(new Passenger(this, target));
        }
        System.out.println("BusStop #" + id + ": +" + count + " utas, összesen: " + passengersWaiting.size());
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

    public List<Passenger> getWaitingPassengers() {
        return passengersWaiting;
    }

    public int getX() { return x; }
    public int getY() { return y; }
}
