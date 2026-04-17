package hu.elte.sztech.azulejos.worldmap.facilities;

public enum Materials {
    WOOD(0),
    IRON(0),
    MEAT(8),
    PAPER(10),
    VEHICLE_PARTS(13);

    public final int value;

    Materials(int value) {
        this.value = value;
    }
}
