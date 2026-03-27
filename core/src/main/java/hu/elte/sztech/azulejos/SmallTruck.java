package hu.elte.sztech.azulejos;

public class SmallTruck extends Vehicle
{
    protected static final float DEFAULT_SPEED = 1.5f;
    protected static final int DEFAULT_CAPACITY = 15;
    protected static final int DEFAULT_MAINTENANCECOST = 8;

    protected final Material material;
    protected Facility a;
    protected Facility b;

    public SmallTruck(int gridX, int gridY, Material material, Facility from, Facility to)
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
