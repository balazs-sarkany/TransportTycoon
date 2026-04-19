package hu.elte.sztech.azulejos.worldmap.facilities;

public class Mine extends Facility {

    public Mine(int x, int y, int w, int h)
    {
        super(x, y, w, h);
        this.productionAmount = 4;
        this.capacity = 50;
        this.currentLoad = 0;
        this.productionInterval = 1f;
        this.productionAmount = 5;
    }
}
