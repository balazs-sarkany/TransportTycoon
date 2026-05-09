package hu.elte.sztech.azulejos.vehicles;

import hu.elte.sztech.azulejos.core.GameEngine;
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

    public boolean needsRepair = false;
    public int maxAge = 20;

    public boolean markedForRemoval = false;

    public RepairShop targetRepairShop = null;

    public Vehicle(int gridX, int gridY)
    {
        this.gridX = gridX;
        this.gridY = gridY;
    }

    public void move(float delta, Map map, List<Vehicle> vehicles)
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

                    if (needsRepair || targetRepairShop != null) return;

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

        Tile nextTile = path.get(0);
        for (Vehicle other : vehicles) {
            if (other == this) continue;
            if (other.inRepair) continue;
            if (other.directionX != directionX || other.directionY != directionY) continue;

            float distToOther = (float) Math.sqrt(
                Math.pow(other.gridX - gridX, 2) +
                    Math.pow(other.gridY - gridY, 2)
            );

            if (distToOther < 3.5f && distToOther > 0.1f) {
                float dotProduct = (other.gridX - gridX) * directionX + (other.gridY - gridY) * directionY;
                if (dotProduct <= 0) continue;

                if (other.isLoading) return;

                float otherEffectiveSpeed = other.speed * nextTile.getSpeedMultiplier();
                float dx2 = nextTile.getX() - gridX;
                float dy2 = nextTile.getY() - gridY;
                float dist2 = (float) Math.sqrt(dx2 * dx2 + dy2 * dy2);
                if (dist2 > 0.1f) {
                    gridX += (dx2 / dist2) * otherEffectiveSpeed * delta;
                    gridY += (dy2 / dist2) * otherEffectiveSpeed * delta;
                }
                return;
            }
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

    protected void goToNearestRepairShop(Map map) {
        List<RepairShop> shops = GameEngine.player.repairShops;
        if (shops == null || shops.isEmpty()) {
            // nincs garázs, eltűnik
            markedForRemoval = true;
            return;
        }

        Tile fromTile = map.getTile((int)gridX, (int)gridY);
        RepairShop nearest = null;
        List<Tile> shortestPath = null;

        for (hu.elte.sztech.azulejos.worldmap.RepairShop shop : shops) {
            // a garázs körüli tile-ok
            for (int dx = -1; dx <= shop.getWidth(); dx++) {
                for (int dy = -1; dy <= shop.getHeight(); dy++) {
                    // csak a szélső tile-ok
                    if (dx >= 0 && dx < shop.getWidth() && dy >= 0 && dy < shop.getHeight()) continue;
                    Tile shopTile = map.getTile(shop.getX() + dx, shop.getY() + dy);
                    if (shopTile == null) continue;
                    if (!shopTile.hasLayer(LayerType.ROAD)) continue;
                    List<Tile> path = map.findShortestPath(fromTile, shopTile);
                    if (!path.isEmpty()) {
                        if (shortestPath == null || path.size() < shortestPath.size()) {
                            shortestPath = path;
                            nearest = shop;
                        }
                    }
                }
            }
        }

        if (nearest == null) {
            // nincs elérhető garázs, eltűnik
            markedForRemoval = true;
        } else {
            this.path = shortestPath;
            this.endTile = map.getTile(nearest.getX(), nearest.getY());
            this.targetRepairShop = nearest;
        }
    }

}
