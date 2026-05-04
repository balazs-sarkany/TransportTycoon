package hu.elte.sztech.azulejos.worldmap;

import java.awt.*;

public abstract class Bridge extends Road {

    public int cost;
    public int maxLength;

    @Override
    public void draw(java.awt.Graphics g) {
        g.setColor(new Color(139, 69, 19));
    }
}


