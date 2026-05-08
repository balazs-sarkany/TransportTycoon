package hu.elte.sztech.azulejos.worldmap;

import java.awt.*;

public class LargeBridge extends Bridge {

    public LargeBridge() {
        this.cost = 400;
        this.maxLength = 3;   // 3×3
        this.speedLimit = 2f;
        this.isRemovable = true;
        this.maxChain = 3 * 9;
    }
}
