package hu.elte.sztech.azulejos.worldmap;

import java.awt.*;

public class SmallBridge extends Bridge {

    public SmallBridge() {
        this.cost = 100;
        this.maxLength = 1;
        this.speedLimit = 0.5f;
        this.isRemovable = true;
        this.maxChain = 5 * 1;
    }
}
