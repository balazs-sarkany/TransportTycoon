package hu.elte.sztech.azulejos;

public abstract class Vehicle
{
    protected int gridX;
    protected int gridY;

    protected int directionX;
    protected int directionY;

    protected int status;

    protected int price;
    protected boolean inRepair;

    protected int speed;
    protected int maintenanceCost;

    protected int capacity;
    protected int minimumAmount;

    protected int age;
    protected int repairCount;


    public Vehicle(int gridX, int gridY, int speed, int capacity)
    {
        this.gridX = gridX;
        this.gridY = gridY;
        this.speed = speed;
        this.capacity = capacity;
    }

    public void move()
    {
        // TODO
    }
    public void updateStatus()
    {
        // TODO
    }
}
