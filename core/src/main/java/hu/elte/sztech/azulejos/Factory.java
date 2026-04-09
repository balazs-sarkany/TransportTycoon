package hu.elte.sztech.azulejos;

import java.awt.*;

public class Factory extends Facility {

    public Factory(int x, int y, int w, int h)
    {
        super(x, y, w, h);
        this.productionAmount = 6;
        this.capacity = 55;
        this.currentLoad = 0;
    }
}
