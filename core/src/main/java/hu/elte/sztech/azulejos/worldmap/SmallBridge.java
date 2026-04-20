package hu.elte.sztech.azulejos.worldmap;

import java.awt.*;

public class SmallBridge extends Bridge {

    public SmallBridge() {
        this.cost = 100;
        this.maxLength = 1;
        this.speedLimit = 0;
        this.isRemovable = true;
    }
}
