package hu.elte.sztech.azulejos.worldmap.facilities;

public class Farm extends Facility {

    public Farm(int x, int y, int w, int h)
    {
        super(x, y, w, h);
        this.productionAmount = 5;
        this.capacity = 60;
        this.currentLoad = 0;
        this.productionInterval = 1f;
        this.productionAmount = 4;
    }
}
