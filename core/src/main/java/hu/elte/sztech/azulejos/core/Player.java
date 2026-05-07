package hu.elte.sztech.azulejos.core;

import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import hu.elte.sztech.azulejos.vehicles.Vehicle;
import hu.elte.sztech.azulejos.worldmap.*;
import hu.elte.sztech.azulejos.vehicles.*;
import hu.elte.sztech.azulejos.worldmap.facilities.*;

import java.util.ArrayList;
import java.util.List;

public class Player {
    public static int stock;
    public List<Vehicle> vehicles;
    public List<RepairShop> repairShops;
    public List<BusStop> busStops;

    public Player() {
        stock = 10000;
        this.vehicles = new ArrayList<>();
        this.repairShops = new ArrayList<>();
        this.busStops = new ArrayList<>();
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

        if (map.getTiledMap() != null && map.getGraphicsLayer() != null) {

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
        }

        RepairShop repsh = new RepairShop(x, y, garageW, garageH, map);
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

    public boolean buildRoad(Map map, int x, int y, List<Vehicle> vehicles) {
        System.out.println("roadTile = " + map.getRoadTile());
        System.out.println("tiledMap = " + map.getTiledMap());

        if (map.getTiledMap() != null) {
            System.out.println("roadLayer = " + map.getTiledMap().getLayers().get("ROAD"));
        }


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

        if (!tile.buildable) {
            System.out.println("Tile is Water!");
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
        System.out.println("Placing road...");
        Road road = new Road();
        road.layerType = LayerType.valueOf("ROAD");
        tile.addLayer(road);

        if (map.getTiledMap() != null && map.getRoadTile() != null) {
            TiledMapTileLayer roadLayer = (TiledMapTileLayer) map.getTiledMap().getLayers().get("ROAD");
            TiledMapTileLayer.Cell cell = new TiledMapTileLayer.Cell();
            cell.setTile(map.getRoadTile());
            roadLayer.setCell(x, y, cell);

            TiledMapTileLayer forestLayer = (TiledMapTileLayer) map.getTiledMap().getLayers().get("FOREST");
            forestLayer.setCell(x, y, null);

//            TiledMapTileLayer graphicsLayer = (TiledMapTileLayer) map.getTiledMap().getLayers().get("GRAPHICS");
//            graphicsLayer.setCell(x, y, null);

            TiledMapTileLayer terrainLayer = (TiledMapTileLayer) map.getTiledMap().getLayers().get("TERRAIN");
            terrainLayer.setCell(x, y, null);
        }



        // VEHICLE shortest path finding after placing a road
        for (Vehicle v : vehicles) {
            if (v.path != null && !v.path.isEmpty()) continue;
            System.out.println("Vehicle endTile: " + (v.endTile != null ? v.endTile.getX() + ", " + v.endTile.getY() : "null"));
            System.out.println("Vehicle startTile: " + (v.startTile != null ? v.startTile.getX() + ", " + v.startTile.getY() : "null"));

            Tile fromTile = map.getTile((int)v.gridX, (int)v.gridY);

            if (fromTile == null) continue;

            if (v instanceof BigTruck) {
                BigTruck truck = (BigTruck) v;
                String materialType = truck.material != null ? truck.material.getType().name() : null;
                System.out.println("BigTruck materialType: " + materialType);
                if (materialType == null) continue;
                Factory nearestFactory = map.findNearestFactory(fromTile, materialType);
                System.out.println("nearestFactory: " + (nearestFactory != null ? nearestFactory.getX() + ", " + nearestFactory.getY() : "null"));
                if (nearestFactory != null) {
                    if (truck.a instanceof Facility)
                    {
                        Facility f = (Facility) truck.a;
                        v.endTile = map.getTile(f.arrivalX, f.arrivalY);
                        if (v.arrivalTile == null) v.arrivalTile = map.getTile(f.arrivalX, f.arrivalY);
                    }
                    else if (truck.a instanceof Forest)
                    {
                        Forest f = (Forest) truck.a;
                        v.endTile = map.getTile(f.arrivalX, f.arrivalY);
                        if (v.arrivalTile == null) v.arrivalTile = map.getTile(f.arrivalX, f.arrivalY);
                    }
                    truck.factoryTile = map.getTile(nearestFactory.arrivalX, nearestFactory.arrivalY);
                    truck.setDestinationFactory(nearestFactory);
                }
            } else if (v instanceof SmallTruck) {
                SmallTruck st = (SmallTruck) v;
                Tile nearestCity = map.findNearestCity(fromTile);
                if (nearestCity != null) {
                    st.cityTile = nearestCity;

                    if (st.a != null)
                    {
                        v.endTile = map.getTile(st.a.arrivalX, st.a.arrivalY);
                        if (v.arrivalTile == null) v.arrivalTile = map.getTile(st.a.arrivalX, st.a.arrivalY);
                    }
                }
            }


            if (v.endTile == null) continue;

            List<Tile> newPath = map.findShortestPath(fromTile, v.endTile);
            if (!newPath.isEmpty()) {
                v.path = newPath;
                // System.out.println("arrivalTile after buildRoad: " + (v.arrivalTile != null ? v.arrivalTile.getX() + ", " + v.arrivalTile.getY() : "null"));
                v.startTile = fromTile;
            }
        }


        System.out.println("Road placed successfully!");
        stock -= (50 + ftreecount * 10);
        return true;
    }

    public boolean buildBridge(Map map, int x, int y, List<Vehicle> vehicles, Bridge bridge) {

        int size = bridge.maxLength; // 1, 2 vagy 3

        System.out.println("---- buildBridge(" + x + ", " + y + ") size=" + size + " ----");

        // 1) Minden tile ellenőrzése
        for (int dx = 0; dx < size; dx++) {
            for (int dy = 0; dy < size; dy++) {

                Tile t = map.getTile(x + dx, y + dy);
                if (t == null) {
                    System.out.println("Tile out of bounds");
                    return false;
                }

                if (t.buildable) {
                    System.out.println("Tile " + (x+dx) + "," + (y+dy) + " is NOT water");
                    return false;
                }

                if (t.isOccupied()) {
                    System.out.println("Tile " + (x+dx) + "," + (y+dy) + " is occupied");
                    return false;
                }

                if (t.hasLayer(LayerType.ROAD)) {
                    System.out.println("Tile " + (x+dx) + "," + (y+dy) + " already has road");
                    return false;
                }
            }
        }

        // 2) Szomszédos út ellenőrzése az ÖSSZES tile-ra
        boolean hasNeighbor = false;

        for (int dx = 0; dx < size; dx++) {
            for (int dy = 0; dy < size; dy++) {

                Tile t = map.getTile(x + dx, y + dy);
                if (map.hasNeighborRoad(t)) {
                    hasNeighbor = true;
                }
            }
        }

        if (!hasNeighbor) {
            System.out.println("No neighbor road for ANY tile → cannot build");
            return false;
        }

        // 3) Stock ellenőrzés
        if (stock < bridge.cost) {
            System.out.println("Not enough stock");
            return false;
        }

        // 4) Lerakás
        System.out.println("Placing bridge...");

        for (int dx = 0; dx < size; dx++) {
            for (int dy = 0; dy < size; dy++) {

                Tile t = map.getTile(x + dx, y + dy);
                t.addLayer(bridge);

                // TiledMap frissítés
                if (map.getTiledMap() != null && map.getBridgeTile() != null) {
                    TiledMapTileLayer roadLayer = (TiledMapTileLayer) map.getTiledMap().getLayers().get("BRIDGE");
                    TiledMapTileLayer.Cell cell = new TiledMapTileLayer.Cell();
                    cell.setTile(map.getBridgeTile());
                    roadLayer.setCell(x + dx, y + dy, cell);

                    TiledMapTileLayer forestLayer = (TiledMapTileLayer) map.getTiledMap().getLayers().get("FOREST");
                    forestLayer.setCell(x + dx, y + dy, null);

                    TiledMapTileLayer terrainLayer = (TiledMapTileLayer) map.getTiledMap().getLayers().get("TERRAIN");
                    terrainLayer.setCell(x + dx, y + dy, null);
                }
            }
        }



        // VEHICLE shortest path finding after placing a road
        for (Vehicle v : vehicles) {
            if (v.path != null && !v.path.isEmpty()) continue;
            System.out.println("Vehicle endTile: " + (v.endTile != null ? v.endTile.getX() + ", " + v.endTile.getY() : "null"));
            System.out.println("Vehicle startTile: " + (v.startTile != null ? v.startTile.getX() + ", " + v.startTile.getY() : "null"));

            Tile fromTile = map.getTile((int)v.gridX, (int)v.gridY);

            if (fromTile == null) continue;

            if (v instanceof BigTruck) {
                BigTruck truck = (BigTruck) v;
                String materialType = truck.material != null ? truck.material.getType().name() : null;
                System.out.println("BigTruck materialType: " + materialType);
                if (materialType == null) continue;
                Factory nearestFactory = map.findNearestFactory(fromTile, materialType);
                System.out.println("nearestFactory: " + (nearestFactory != null ? nearestFactory.getX() + ", " + nearestFactory.getY() : "null"));
                if (nearestFactory != null) {
                    if (truck.a instanceof Facility)
                    {
                        Facility f = (Facility) truck.a;
                        v.endTile = map.getTile(f.arrivalX, f.arrivalY);
                        if (v.arrivalTile == null) v.arrivalTile = map.getTile(f.arrivalX, f.arrivalY);
                    }
                    else if (truck.a instanceof Forest)
                    {
                        Forest f = (Forest) truck.a;
                        v.endTile = map.getTile(f.arrivalX, f.arrivalY);
                        if (v.arrivalTile == null) v.arrivalTile = map.getTile(f.arrivalX, f.arrivalY);
                    }
                    truck.factoryTile = map.getTile(nearestFactory.arrivalX, nearestFactory.arrivalY);
                    truck.setDestinationFactory(nearestFactory);
                }
            } else if (v instanceof SmallTruck) {
                SmallTruck st = (SmallTruck) v;
                Tile nearestCity = map.findNearestCity(fromTile);
                if (nearestCity != null) {
                    st.cityTile = nearestCity;

                    if (st.a != null)
                    {
                        v.endTile = map.getTile(st.a.arrivalX, st.a.arrivalY);
                        if (v.arrivalTile == null) v.arrivalTile = map.getTile(st.a.arrivalX, st.a.arrivalY);
                    }
                }
            }

            if (v.endTile == null) continue;

            List<Tile> newPath = map.findShortestPath(fromTile, v.endTile);
            if (!newPath.isEmpty()) {
                v.path = newPath;
                // System.out.println("arrivalTile after buildRoad: " + (v.arrivalTile != null ? v.arrivalTile.getX() + ", " + v.arrivalTile.getY() : "null"));
                v.startTile = fromTile;
            }
        }

        System.out.println("Bridge placed successfully!");
        stock -= (bridge.cost);
        return true;
    }

    public boolean buildBusStop(Map map, int x, int y, BusStop busStop) {
        System.out.println("---- buildBusStop(" + x + ", " + y + ") ----");

        Tile tile = map.getTile(x, y);
        if (tile == null) {
            System.out.println("Tile is null");
            return false;
        }

        if (!tile.hasLayer(LayerType.ROAD)) {
            System.out.println("No road on this tile → cannot place bus stop");
            return false;
        }

        if (tile.isOccupied() && tile.getOccupant() instanceof BusStop) {
            System.out.println("BusStop already placed here");
            return false;
        }

        if (stock < 150) {
            System.out.println("Not enough funds for bus stop");
            return false;
        }

        boolean hasValidNeighbor = false;
        for (Tile neighbor : map.getNeighbors(tile)) {
            if (neighbor.isOccupied()) {
                Sprite occ = neighbor.getOccupant();
                if (occ instanceof City || occ instanceof Facility || occ instanceof Forest) {
                    hasValidNeighbor = true;
                    break;
                }
            }
        }
        if (!hasValidNeighbor) {
            System.out.println("No valid neighbor for bus stop");
            return false;
        }

        boolean roadBelow = hasRoadNeighbor(map, x, y - 1);
        boolean roadAbove = hasRoadNeighbor(map, x, y + 1);
        boolean roadRight = hasRoadNeighbor(map, x + 1, y);
        boolean roadLeft  = hasRoadNeighbor(map, x - 1, y);
        boolean roadSide  = roadRight || roadLeft;

        int vx2, vy2;
        if (roadAbove && roadBelow) {
            vx2 = roadLeft ? x + 1 : x - 1;
            vy2 = y;
        } else if (roadAbove && roadSide) {
            vx2 = x;
            vy2 = y - 1;
        } else if (roadBelow && roadSide) {
            vx2 = x;
            vy2 = y + 1;
        } else if (roadAbove) {
            vx2 = roadLeft ? x + 1 : x - 1;
            vy2 = y;
        } else if (roadBelow) {
            vx2 = x;
            vy2 = y + 1;
        } else {
            vx2 = x;
            vy2 = y - 1;
        }

        if (map.getTiledMap() != null && map.getGraphicsLayer() != null) {

            int firstGid = map.getBusStopFirstGid();
            if (firstGid == -1) {
                System.err.println("bsics tileset not found, cannot place visual");
                return false;
            }

            int columns     = 64;
            int col         = 26;
            int rowBottom   = 29;
            int rowTop      = 30;

            int localIdBottom = rowBottom * columns + col;
            int localIdTop    = rowTop    * columns + col;

            com.badlogic.gdx.maps.tiled.TiledMapTile visualBottom =
                map.getTiledMap().getTileSets().getTile(firstGid + localIdBottom);
            com.badlogic.gdx.maps.tiled.TiledMapTile visualTop =
                map.getTiledMap().getTileSets().getTile(firstGid + localIdTop);

            TiledMapTileLayer busStopLayer = (TiledMapTileLayer) map.getTiledMap().getLayers().get("BUS_STOP");

            if (visualBottom != null) {
                TiledMapTileLayer.Cell cellBot = new TiledMapTileLayer.Cell();
                cellBot.setTile(visualBottom);
                busStopLayer.setCell(vx2, vy2 + 1, cellBot);
            } else {
                System.err.println("BusStop bottom tile not found (gid=" + (firstGid + localIdBottom) + ")");
            }

            if (visualTop != null) {
                TiledMapTileLayer.Cell cellTop = new TiledMapTileLayer.Cell();
                cellTop.setTile(visualTop);
                busStopLayer.setCell(vx2, vy2, cellTop);
            } else {
                System.err.println("BusStop top tile not found (gid=" + (firstGid + localIdTop) + ")");
            }
        }

        busStop.setPosition(x, y);
        busStop.setVisualPosition(vx2, vy2);
        tile.setOccupant(busStop);
        Tile tileAbove = map.getTile(x, y + 1);
        if (tileAbove != null) tileAbove.setOccupant(busStop);
        Tile visualTileBot = map.getTile(vx2, vy2);
        if (visualTileBot != null) visualTileBot.setOccupant(busStop);
        stock -= 150;

        this.busStops.add(busStop);
        return true;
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

    private boolean hasRoadNeighbor(Map map, int x, int y) {
        Tile t = map.getTile(x, y);
        return t != null && t.hasLayer(LayerType.ROAD);
    }
}
