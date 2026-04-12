package hu.elte.sztech.azulejos.worldmap;

import java.awt.Graphics;
import java.awt.Image;

public class Sprite {

    protected int x;
    protected int y;
    protected int width;
    protected int height;
    protected Image image;
    protected int TILE_SIZE;
    protected Tile[] occupiedTiles;

    public Sprite(int x, int y, int w, int h) {
        this.x = x;
        this.y = y;
        this.width = w;
        this.height = h;
    }

    public void draw(Graphics g) {
        // majd később
    }

    public boolean collides(Sprite other) {
        return false; // majd később
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void setWidth(int w) {
        this.width = w;
    }

    public void setHeight(int h) {
        this.height = h;
    }

    public Tile[] getOccupiedTiles() {
        return occupiedTiles;
    }

    public boolean occupies(Tile tile) {
        return false; // majd később
    }
}
