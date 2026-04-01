package hu.elte.sztech.azulejos;

import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;

import java.util.ArrayList;
import java.util.List;

public class Player {
    protected static int stock;
    protected List<Vehicle> vehicles;
    protected List<RepairShop> repairShops;

    public Player() {
        this.stock = 10000;
        this.vehicles = new ArrayList<>();
        this.repairShops = new ArrayList<>();
    }

    public int getFunds() {
        return stock;
    }

    public void sellVehicle(Vehicle vehicle) {
        // TODO
    }

    public void buyVehicle(Vehicle vehicle) {
        // TODO
    }

    public void buildBridge(Bridge bridge) {
        // TODO, build hova?

    }

    public boolean buildRepairShop(Map map, int x, int y) {
        System.out.println("---- buildGarage(" + x + ", " + y + ") ----");

        int garageW = 6;
        int garageH = 5;
        int garageCost = 3000;

        // 1) Minden tile buildható és szabad legyen
        for (int tx = x; tx < x + garageW; tx++) {
            for (int ty = y; ty < y + garageH; ty++) {
                Tile tile = map.getTile(tx, ty);
                if (tile == null) {
                    System.out.println("Tile null at " + tx + "," + ty);
                    return false;
                }
                if (!tile.buildable) {
                    System.out.println("Not buildable at " + tx + "," + ty);
                    return false;
                }
                if (tile.isOccupied()) {
                    System.out.println("Occupied at " + tx + "," + ty);
                    return false;
                }
            }
        }

        // 2) Pénz ellenőrzése
        if (stock < garageCost) {
            System.out.println("Not enough funds");
            return false;
        }

        // 3) Vizuális elhelyezés — 6x5, alsó sort (row 5) kihagyjuk
        TiledMapTileLayer graphicsLayer = (TiledMapTileLayer)
            map.getTiledMap().getLayers().get("GRAPHICS");

        int firstGid = map.getGarageFirstGid();

        for (int row = 0; row < garageH; row++) {
            for (int col = 0; col < garageW; col++) {
                int tileId = firstGid + (garageH - 1 - row) * 6 + col;
                com.badlogic.gdx.maps.tiled.TiledMapTile t =
                    map.getTiledMap().getTileSets().getTile(tileId);
                if (t == null) continue;
                TiledMapTileLayer.Cell cell = new TiledMapTileLayer.Cell();
                cell.setTile(t);
                graphicsLayer.setCell(x + col, y + row, cell);
            }
        }
        RepairShop repsh = new RepairShop(x, y, garageW, garageH);
        repairShops.add(repsh);
        // 4) Tile-ok foglalása
        for (int tx = x; tx < x + garageW; tx++) {
            for (int ty = y; ty < y + garageH; ty++) {
                Tile tile = map.getTile(tx, ty);
                tile.setOccupant(repsh);
                tile.buildable = false;
            }
        }

        stock -= garageCost;
        System.out.println("Garage placed at " + x + "," + y);
        return true;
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

        if (stock < 50) {
            // TODO GAME OVER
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


    public void buildBusStop(BusStop busStop) {
        stock -= 150;
        // TODO
    }

    public static void addMoney(int amount) {
        stock += amount;
    }

    public int countRepairShops() {
        if (repairShops != null) {
            return repairShops.size();
        } else {
            return 0;
        }
    }
}
