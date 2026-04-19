package hu.elte.sztech.azulejos.worldmap.facilities;

public class Factory extends Facility {

    public Factory(int x, int y, int w, int h)
    {
        super(x, y, w, h);
        this.productionAmount = 6;
        this.capacity = 55;
        this.currentLoad = 0;
    }

    public void receiveMaterials(int amount) {
        this.currentLoad += amount;
        if (this.currentLoad > this.capacity) this.currentLoad = this.capacity;
    }
}
