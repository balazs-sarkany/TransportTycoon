package hu.elte.sztech.azulejos;


import java.util.List;

public abstract class Vehicle
{
    protected float gridX;
    protected float gridY;

    protected int directionX;
    protected int directionY;

    protected List<Tile> path;

    protected int currentLoad;

    protected VehicleStatus status;

    protected int price;
    protected boolean inRepair = false;
    protected float remainingRepairTime = 0;

    protected float speed;
    protected int maintenanceCost;

    protected int capacity;
    // protected int minimumAmount;

    protected int age = 0;
    protected int repairCount = 0;


    public Vehicle(int gridX, int gridY)
    {
        this.gridX = gridX;
        this.gridY = gridY;
    }

    public void move(float delta, Map map)
    {
        int nextTileX = (int)(gridX + speed * delta + 2);
        if (map.getTile(nextTileX, (int)gridY) != null &&
            map.getTile(nextTileX, (int)gridY).hasLayer(LayerType.ROAD)) {
            gridX += speed * delta;
        }
    }
    public void updateStatus()
    {
        // TODO
    }
}
