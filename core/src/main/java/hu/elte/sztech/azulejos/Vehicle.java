package hu.elte.sztech.azulejos;


import java.util.List;

public abstract class Vehicle
{
    protected float gridX;
    protected float gridY;

    protected Tile startTile;
    protected Tile endTile;

    protected int directionX = 0;
    protected int directionY = 0;

    protected boolean firstMove = true;

    protected List<Tile> path;

    protected int currentLoad;

    protected VehicleStatus status;

    protected int price;
    protected boolean inRepair = false;
    protected float remainingRepairTime = 0;

    protected float speed;
    protected int maintenanceCost;

    protected int capacity;

    protected int age = 0;
    protected int repairCount = 0;


    public Vehicle(int gridX, int gridY)
    {
        this.gridX = gridX;
        this.gridY = gridY;
    }

    public void move(float delta, Map map)
    {
        if (path == null || path.isEmpty()) {
            if (startTile != null && endTile != null) {
                Tile temp = startTile;
                startTile = endTile;
                endTile = temp;
                path = map.findShortestPath(startTile, endTile);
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

        if (dist < speed * delta) {
            gridX = targetX;
            gridY = targetY;
            path.remove(0);
        } else {
            gridX += (dx / dist) * speed * delta;
            gridY += (dy / dist) * speed * delta;
        }
    }

    public void updateStatus()
    {
        // TODO
    }
}
