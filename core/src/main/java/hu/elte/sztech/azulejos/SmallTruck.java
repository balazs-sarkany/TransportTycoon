package hu.elte.sztech.azulejos;

public class SmallTruck extends Vehicle
{
    private Material material;
    private Facility a;
    private Facility b;

    public SmallTruck(int gridX, int gridY, int speed, int capacity, Material material, Facility from, Facility to)
    {
        super(gridX, gridY, speed, capacity);
        this.material = material;
        this.a = from;
        this.b = to;
    }

    private void pickup(int sum)
    {
        // TODO
    }
    private void unload(int sum)
    {
        // TODO
    }
}
