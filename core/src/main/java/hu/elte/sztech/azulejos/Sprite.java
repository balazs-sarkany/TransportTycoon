package hu.elte.sztech.azulejos;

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

    public Sprite(int x, int y, int w, int h, Image img) {
    }

    public void draw(Graphics g) {
    }

    public boolean collides(Sprite other) {
        return false;
    }

    public int getX() {
        return 0;
    }

    public int getY() {
        return 0;
    }

    public void setX(int x) {
    }

    public void setY(int y) {
    }

    public int getWidth() {
        return 0;
    }

    public int getHeight() {
        return 0;
    }

    public void setWidth() {
    }

    public void setHeight() {
    }

    public Tile[] getOccupiedTiles() {
        return null;
    }

    public boolean occupies(Tile tile) {
        return false;
    }
}
