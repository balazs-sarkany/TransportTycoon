package hu.elte.sztech.azulejos.worldmap;

import java.awt.*;

public class MediumBridge extends Bridge {

    public MediumBridge() {
        this.cost = 250;
        this.maxLength = 2;   // 2×2
        this.speedLimit = 0;
        this.isRemovable = true;
    }
}
