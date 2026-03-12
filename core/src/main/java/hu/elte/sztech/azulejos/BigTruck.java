package hu.elte.sztech.azulejos;

public class BigTruck extends Vehicle
{
    private Material material;
    private Facility a;
    private City b;

    public BigTruck(int gridX, int gridY, int speed, int capacity, Material material, Facility from, City to)
    {
        super(gridX, gridY, speed, capacity);
        this.material = material;
        this.a = from;
        this.b = to;
    }
}
