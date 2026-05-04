package hu.elte.sztech.azulejos.vehicles;


import hu.elte.sztech.azulejos.worldmap.Map;
import hu.elte.sztech.azulejos.worldmap.Tile;
import hu.elte.sztech.azulejos.worldmap.*;
import java.util.Collections;

import java.util.List;

public abstract class Vehicle
{
    public float gridX;
    public float gridY;

    public Tile startTile;
    public Tile endTile;

    public int directionX = 0;
    public int directionY = 0;

    public boolean firstMove = true;

    public List<Tile> path;

    public int currentLoad;

    public VehicleStatus status;

    public int price;
    public boolean inRepair = false;
    public float remainingRepairTime = 0;

    public float speed;
    public int maintenanceCost;

    public int capacity;

    public int age = 0;
    public int repairCount = 0;

    public Tile arrivalTile;

    protected float loadingTimer = 0f;
    protected static final float LOADING_DURATION = 2f;
    protected boolean isLoading = false;

    public Vehicle(int gridX, int gridY)
    {
        this.gridX = gridX;
        this.gridY = gridY;
    }

    public void move(float delta, Map map)
    {
        if (path == null || path.isEmpty()) {
            if (startTile != null && endTile != null) {
                if (!isLoading)
                {
                    isLoading = true;
                    loadingTimer = 0f;
                }

                loadingTimer += delta;

                if (loadingTimer >= LOADING_DURATION) {
                    isLoading = false;
                    loadingTimer = 0f;
                    onDestinationReached();

                    startTile = map.getTile((int)gridX, (int)gridY);

                    path = map.findShortestPath(startTile, endTile);
                    if (path.isEmpty()) {
                        path = map.findShortestPath(endTile, startTile);
                        Collections.reverse(path);
                    }
                }
            }
            return;
        }

        Tile target = path.get(0);

        float targetX = target.getX();
        float targetY = target.getY();

        float dx = targetX - gridX;
        float dy = targetY - gridY;
        float dist = (float) Math.sqrt(dx * dx + dy * dy);

        if (dx > 0) directionX = 1;
        else if (dx < 0) directionX = -1;
        else directionX = 0;

        if (dy > 0) directionY = 1;
        else if (dy < 0) directionY = -1;
        else directionY = 0;

        // Apply bridge speed multiplier
        float effectiveSpeed = speed * target.getSpeedMultiplier();

        if (dist < effectiveSpeed * delta) {
            gridX = targetX;
            gridY = targetY;
            path.remove(0);
        } else {
            gridX += (dx / dist) * effectiveSpeed * delta;
            gridY += (dy / dist) * effectiveSpeed * delta;
        }
    }

    public void updateStatus()
    {
        // TODO
    }
    protected void onDestinationReached() {
    }

    public int getSellPrice() {
        float ratio = Math.max(0.10f, 0.60f - age * 0.05f);
        return Math.max(1, Math.round(price * ratio));
    }

}
