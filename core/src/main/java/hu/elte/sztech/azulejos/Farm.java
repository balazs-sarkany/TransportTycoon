package hu.elte.sztech.azulejos;

import java.awt.*;

public class Farm extends Facility {

    public Farm(int x, int y, int w, int h)
    {
        super(x, y, w, h);
        this.productionAmount = 5;
        this.capacity = 60;
        this.currentLoad = 0;
    }
}
