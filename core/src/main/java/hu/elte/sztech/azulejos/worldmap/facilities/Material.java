package hu.elte.sztech.azulejos.worldmap.facilities;

import hu.elte.sztech.azulejos.worldmap.Sprite;

public class Material {

    public int value;
    public Sprite location;

    private Materials type;

    public Material(Materials type, int value, Sprite location) {
        this.type = type;
        this.value = value;
        this.location = location;
    }

    public Materials getType() {
        return type;
    }
}
