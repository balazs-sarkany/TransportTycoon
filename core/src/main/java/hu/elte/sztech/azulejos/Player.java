package hu.elte.sztech.azulejos;

import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;

import java.util.ArrayList;
import java.util.List;

public class Player
{
    protected static int stock;
    protected List<Vehicle> vehicles;

    public Player()
    {
        this.stock = 10000;
        this.vehicles = new ArrayList<>();
    }

    public int getFunds(){
        return stock;
    }

    public void sellVehicle(Vehicle vehicle)
    {
        // TODO
    }

    public void buyVehicle(Vehicle vehicle)
    {
        // TODO
    }

    public void buildBridge(Bridge bridge)
    {
        // TODO, build hova?

    }

    public void buildRepairShop(RepairShop rs)
    {
        stock -= 3000;
        // TODO
    }

    public boolean buildRoad(Map map, int x, int y) {
        System.out.println("roadTile = " + map.getRoadTile());
        System.out.println("tiledMap = " + map.getTiledMap());
        System.out.println("roadLayer = " + map.getTiledMap().getLayers().get("ROAD"));

        System.out.println("---- buildRoad(" + x + ", " + y + ") ----");

        Tile tile = map.getTile(x, y);
        if (tile == null) {
            System.out.println("Tile is null");
            return false;
        }
        System.out.println("Tile OK");

        if (tile.hasLayer(LayerType.ROAD)) {
            System.out.println("Already has road");
            return false;
        }

        // 1) Foglaltság ellenőrzése
        int ftreecount = 0;
        if (tile.isOccupied()) {
            System.out.println("Tile is occupied by: " + tile.getOccupant().getClass().getSimpleName());

            Sprite occ = tile.getOccupant();

            if (!(occ instanceof Forest)) {
                System.out.println("Occupant is NOT Forest → cannot build");
                return false;
            }

            Forest f = (Forest) occ;
            System.out.println("Forest removable = " + f.isRemovable);

            if (!f.isRemovable) {
                System.out.println("Forest NOT removable → cannot build");
                return false;
            }
            ftreecount = f.treeCount;

            for (int tx = f.getX(); tx < f.getX() + f.getWidth(); tx++) {
                for (int ty = f.getY(); ty < f.getY() + f.getHeight(); ty++) {
                    Tile t = map.getTile(tx, ty);
                    if (t != null) t.setOccupant(null); // ← minden tile-t töröl
                    map.removeForestVisual(tx, ty);
                }
            }
            //debug
            System.out.println("Forest x=" + f.getX() + " y=" + f.getY() +
                " w=" + f.getWidth() + " h=" + f.getHeight());

            for (int tx = f.getX(); tx < f.getX() + f.getWidth(); tx++) {
                for (int ty = f.getY(); ty < f.getY() + f.getHeight(); ty++) {
                    System.out.println("Removing tile " + tx + "," + ty);
                    Tile t = map.getTile(tx, ty);
                    if (t != null) t.setOccupant(null);
                    map.removeForestVisual(tx, ty);
                }
            }
            System.out.println("Removing forest...");
            // tile.setOccupant(null);
            map.getForests().remove(f);
        } else {
            System.out.println("Tile is NOT occupied");
        }

        // 2) Szomszédos út ellenőrzése
        boolean hasRoad = map.hasNeighborRoad(tile);
        System.out.println("Has neighbor road = " + hasRoad);

        if (!hasRoad) {
            System.out.println("No neighbor road → cannot build");
            return false;
        }

        // 3) Lerakjuk az utat
        // ITT VAN VALAMI GEBASZ AMI MIATT FELE RAKJA A GRAPHICS LAYERNEK
        System.out.println("Placing road...");
        Road road = new Road();
        tile.addLayer(road);

        TiledMapTileLayer roadLayer = (TiledMapTileLayer) map.getTiledMap().getLayers().get("ROAD");
        TiledMapTileLayer.Cell cell = new TiledMapTileLayer.Cell();
        cell.setTile(map.getRoadTile());
        roadLayer.setCell(x, y, cell);

        tile.addLayer(new Road());

        TiledMapTileLayer forestLayer = (TiledMapTileLayer) map.getTiledMap().getLayers().get("FOREST");
        forestLayer.setCell(x, y, null);

        TiledMapTileLayer graphicsLayer = (TiledMapTileLayer) map.getTiledMap().getLayers().get("GRAPHICS");
        graphicsLayer.setCell(x, y, null);

        TiledMapTileLayer terrainLayer = (TiledMapTileLayer) map.getTiledMap().getLayers().get("TERRAIN");
        terrainLayer.setCell(x, y, null);


        System.out.println("Road placed successfully!");
        stock -= (50 + ftreecount * 10);
        return true;
    }



    public void buildBusStop(BusStop busStop)
    {
        stock -= 150;
        // TODO
    }

    public static void addMoney(int amount) {
        stock += amount;
    }
}
