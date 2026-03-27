package hu.elte.sztech.azulejos;

public class BigTruck extends Vehicle
{
    protected static final float DEFAULT_SPEED = 0.8f;
    protected static final int DEFAULT_CAPACITY = 30;
    protected static final int DEFAULT_MAINTENANCECOST = 15;

    protected final Material material;
    protected Facility a;
    protected City b;

    public BigTruck(int gridX, int gridY, Material material, Facility from, City to)
    {
        super(gridX, gridY);
        this.material = material;
        this.a = from;
        this.b = to;

        this.speed = DEFAULT_SPEED;
        this.capacity = DEFAULT_CAPACITY;
        this.maintenanceCost = DEFAULT_MAINTENANCECOST;
    }
    private void pickup(int amount)
    {
        // TODO
    }
    private void unload(int amount)
    {
        // TODO
    }
}

