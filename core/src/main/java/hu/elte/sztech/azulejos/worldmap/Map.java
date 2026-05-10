package hu.elte.sztech.azulejos.worldmap;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.tiled.*;
import hu.elte.sztech.azulejos.worldmap.facilities.Mine;
import hu.elte.sztech.azulejos.vehicles.Vehicle;
import hu.elte.sztech.azulejos.core.GameEngine;
import hu.elte.sztech.azulejos.worldmap.facilities.Facility;
import hu.elte.sztech.azulejos.worldmap.facilities.Factory;
import hu.elte.sztech.azulejos.worldmap.facilities.Farm;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.Queue;
import java.util.LinkedList;
import java.util.Set;
import java.util.HashSet;
import java.util.HashMap;
import java.util.PriorityQueue;
import java.util.Comparator;

public class Map
{
    private Tile[][] tiles;
    private int width, height;
    private List<City> cities = new ArrayList<>();
    private List<Facility> facilities = new ArrayList<>();
    private List<Forest> forests = new CopyOnWriteArrayList<>();

    private TiledMap tiledMap;
    private TiledMapTileLayer terrainLayer;
    private TiledMapTileLayer forestVisualLayer;
    private TiledMapTileLayer roadStaticLayer;
    private TiledMapTile roadTile;
    private TiledMapTile bridgeTile;

    private TiledMapTileSet forestTileSet;
    private Set<Integer> waterTileIds = new HashSet<>();
    private Set<Integer> transitionTileIds = new HashSet<>();



    public void load() {
        tiledMap = new TmxMapLoader().load("mainmap.tmx");
        loadWaterTileIds();

        terrainLayer = (TiledMapTileLayer) tiledMap.getLayers().get("TERRAIN");
        forestVisualLayer = (TiledMapTileLayer) tiledMap.getLayers().get("FOREST");
        roadStaticLayer = (TiledMapTileLayer) tiledMap.getLayers().get("ROAD_STATIC");

        TiledMapTileSet tileset = tiledMap.getTileSets().getTileSet(2);
        roadTile = tileset.getTile(2526);

        forestTileSet = tiledMap.getTileSets().getTileSet(1);;

        bridgeTile = tileset.getTile(1096);

        width = terrainLayer.getWidth();
        height = terrainLayer.getHeight();
        tiles = new Tile[width][height];

        initTiles();
        loadObjects();

        /*System.out.println("=== LAYERS ===");
        for (MapLayer layer : tiledMap.getLayers()) {
            System.out.println(layer.getName() + " (" + layer.getClass().getSimpleName() + ")");
        }*/


    }

    public Map(int width, int height)
    {
        this.width = width;
        this.height = height;
        tiles = new Tile[width][height];

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                tiles[x][y] = new Tile(x, y, 16, 16);
                tiles[x][y].buildable = true; // default
            }
        }
    }


    public Tile getTile(int x, int y)
    {
        if (x >= 0 && x < width && y >= 0 && y < height)
        {
            return tiles[x][y];
        }
        return null;
    }

    public List<Tile> getNeighbors(Tile tile) {
        List<Tile> result = new ArrayList<>();
        int x = tile.getX();
        int y = tile.getY();

        Tile up    = getTile(x, y + 1);
        Tile down  = getTile(x, y - 1);
        Tile left  = getTile(x - 1, y);
        Tile right = getTile(x + 1, y);

        if (up != null)    result.add(up);
        if (down != null)  result.add(down);
        if (left != null)  result.add(left);
        if (right != null) result.add(right);

        return result;
    }


    // VEHICLES SHORTEST PATH BETWEEN FACILITIES AND CITIES
    public List<Tile> findShortestPath(Tile from, Tile to)
    {
        java.util.Map<Tile, Tile> cameFrom = new HashMap<>();
        java.util.Map<Tile, Float> gScore = new HashMap<>();
        PriorityQueue<Tile> open = new PriorityQueue<>(
            Comparator.comparingDouble(t -> gScore.getOrDefault(t, Float.MAX_VALUE) + heuristic(t, to))
        );

        gScore.put(from, 0f);
        open.add(from);

        while (!open.isEmpty()) {
            Tile current = open.poll();

            if (current == to) {
                return reconstructPath(cameFrom, current);
            }

            for (Tile neighbor : getNeighbors(current)) {
                if (!neighbor.hasLayer(LayerType.ROAD)) continue;

                float tentative = gScore.getOrDefault(current, Float.MAX_VALUE) + 1;

                if (tentative < gScore.getOrDefault(neighbor, Float.MAX_VALUE)) {
                    cameFrom.put(neighbor, current);
                    gScore.put(neighbor, tentative);
                    open.add(neighbor);
                }
            }
        }

        return new ArrayList<>();
    }

    /**
     * reconstructs the path they came to the target point
     * @param cameFrom
     * @param current
     * @return
     */
    private List<Tile> reconstructPath(java.util.Map<Tile, Tile> cameFrom, Tile current) {
        List<Tile> path = new ArrayList<>();
        while (cameFrom.containsKey(current)) {
            path.add(0, current);
            current = cameFrom.get(current);
        }
        path.add(0, current);
        return path;
    }

    private float heuristic(Tile a, Tile b) {
        return Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY());
    }

    public TiledMap getTiledMap() {
        return tiledMap;
    }
    public int getWidth() { return width; }
    public int getHeight() { return height; }

    /**
     * initializes the tiles, reads isWater property
     */
    private void initTiles() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                tiles[x][y] = new Tile(x, y, 16, 16);

                // isWater PROPERTY READING
                TiledMapTileLayer.Cell cell = terrainLayer.getCell(x, y);
                if (cell != null) {
                    boolean isWater = waterTileIds.contains(cell.getTile().getId());
                    boolean isTransition = transitionTileIds.contains(cell.getTile().getId());
                    tiles[x][y].buildable = !isWater && !isTransition;
                }

                // ROAD_STATIC
                TiledMapTileLayer.Cell roadCell = roadStaticLayer.getCell(x, y);

                if (roadCell != null) {
                    //System.out.println("ROAD_STATIC tile detected at " + x + "," + y +
                    //    " tileId=" + roadCell.getTile().getId());

                    Road road = new Road();
                    road.isRemovable = false;
                    tiles[x][y].addLayer(road);
                }

            }
        }
    }

    /**
     * loads the objects, spawn points
     */
    private void loadObjects() {
        MapLayer objectLayer = tiledMap.getLayers().get("OBJECTS");

        for (MapObject obj : objectLayer.getObjects()) {
            MapProperties props = obj.getProperties();
            String objClass = props.get("type", String.class);

            if (objClass == null) continue;

            int x = Math.round(props.get("x", Float.class) / GameEngine.TILE_SIZE);
            int y = Math.round(props.get("y", Float.class) / GameEngine.TILE_SIZE);
            int w = Math.round(props.get("width", Float.class) / GameEngine.TILE_SIZE);
            int h = Math.round(props.get("height", Float.class) / GameEngine.TILE_SIZE);

            switch (objClass) {
                case "City":
                    City city = new City(x, y, w, h);

                    // VEHICLE SPAWN POINTS
                    Integer spawnX = props.get("spawnX", Integer.class);
                    Integer spawnY = props.get("spawnY", Integer.class);
                    Integer spawnDirX = props.get("spawnDirX", Integer.class);
                    Integer spawnDirY = props.get("spawnDirY", Integer.class);
                    Integer arrivalX = props.get("arrivalX", Integer.class);
                    Integer arrivalY = props.get("arrivalY", Integer.class);

                    if (spawnX != null && spawnY != null) {
                        city.spawnX = spawnX;
                        city.spawnY = spawnY;
                    }

                    if (spawnDirX != null && spawnDirY != null) {
                        city.spawnDirX = spawnDirX;
                        city.spawnDirY = spawnDirY;
                    }

                    if (arrivalX != null && arrivalY != null) {
                        city.arrivalX = arrivalX;
                        city.arrivalY = arrivalY;
                    }


                    cities.add(city);
                    for (int tx = x; tx < x + w; tx++) {
                        for (int ty = y; ty < y + h; ty++) {
                            tiles[tx][ty].setOccupant(city);
                        }
                    }
                    break;

                case "Farm":
                    Farm farm = new Farm(x, y, w, h);

                    // VEHICLE SPAWN POINTS
                    Integer farmSpawnX = props.get("spawnX", Integer.class);
                    Integer farmSpawnY = props.get("spawnY", Integer.class);
                    Integer farmSpawnDirX = props.get("spawnDirX", Integer.class);
                    Integer farmSpawnDirY = props.get("spawnDirY", Integer.class);
                    Integer farmArrivalX = props.get("arrivalX", Integer.class);
                    Integer farmArrivalY = props.get("arrivalY", Integer.class);

                    if (farmSpawnX != null) farm.spawnX = farmSpawnX;
                    if (farmSpawnY != null) farm.spawnY = farmSpawnY;
                    if (farmSpawnDirX != null) farm.spawnDirX = farmSpawnDirX;
                    if (farmSpawnDirY != null) farm.spawnDirY = farmSpawnDirY;
                    if (farmArrivalX != null) farm.arrivalX = farmArrivalX;
                    if (farmArrivalY != null) farm.arrivalY = farmArrivalY;

                    String farmMaterialType = props.get("materialType", String.class);
                    if (farmMaterialType != null) farm.materialType = farmMaterialType;

                    facilities.add(farm);
                    for (int tx = x; tx < x + w; tx++) {
                        for (int ty = y; ty < y + h; ty++) {
                            tiles[tx][ty].setOccupant(farm);
                        }
                    }
                    break;

                case "Mine":
                    Mine mine = new Mine(x, y, w, h);

                    //VEHICLE SPAWN POINTS
                    Integer mineSpawnX = props.get("spawnX", Integer.class);
                    Integer mineSpawnY = props.get("spawnY", Integer.class);
                    Integer mineSpawnDirX = props.get("spawnDirX", Integer.class);
                    Integer mineSpawnDirY = props.get("spawnDirY", Integer.class);
                    Integer mineArrivalX = props.get("arrivalX", Integer.class);
                    Integer mineArrivalY = props.get("arrivalY", Integer.class);

                    if (mineSpawnX != null) mine.spawnX = mineSpawnX;
                    if (mineSpawnY != null) mine.spawnY = mineSpawnY;
                    if (mineSpawnDirX != null) mine.spawnDirX = mineSpawnDirX;
                    if (mineSpawnDirY != null) mine.spawnDirY = mineSpawnDirY;
                    if (mineArrivalX != null) mine.arrivalX = mineArrivalX;
                    if (mineArrivalY != null) mine.arrivalY = mineArrivalY;

                    String mineMaterialType = props.get("materialType", String.class);
                    if (mineMaterialType != null) mine.materialType = mineMaterialType;

                    facilities.add(mine);
                    for (int tx = x; tx < x + w; tx++) {
                        for (int ty = y; ty < y + h; ty++) {
                            tiles[tx][ty].setOccupant(mine);
                        }
                    }
                    break;

                case "Factory":
                    Factory factory = new Factory(x, y, w, h );

                    // VEHICLE SPAWN POINTS
                    Integer factorySpawnX = props.get("spawnX", Integer.class);
                    Integer factorySpawnY = props.get("spawnY", Integer.class);
                    Integer factorySpawnDirX = props.get("spawnDirX", Integer.class);
                    Integer factorySpawnDirY = props.get("spawnDirY", Integer.class);
                    Integer factoryArrivalX = props.get("arrivalX", Integer.class);
                    Integer factoryArrivalY = props.get("arrivalY", Integer.class);

                    if (factorySpawnX != null) factory.spawnX = factorySpawnX;
                    if (factorySpawnY != null) factory.spawnY = factorySpawnY;
                    if (factorySpawnDirX != null) factory.spawnDirX = factorySpawnDirX;
                    if (factorySpawnDirY != null) factory.spawnDirY = factorySpawnDirY;
                    if (factoryArrivalX != null) factory.arrivalX = factoryArrivalX;
                    if (factoryArrivalY != null) factory.arrivalY = factoryArrivalY;

                    String factoryMaterialType = props.get("materialType", String.class);
                    if (factoryMaterialType != null) factory.materialType = factoryMaterialType;

                    String factoryAcceptedMaterial = props.get("acceptedMaterial", String.class);
                    if (factoryAcceptedMaterial != null) factory.acceptedMaterial = factoryAcceptedMaterial;

                    facilities.add(factory);
                    for (int tx = x; tx < x + w; tx++) {
                        for (int ty = y; ty < y + h; ty++) {
                            tiles[tx][ty].setOccupant(factory);
                        }
                    }
                    break;

                case "Forest":
                    boolean isRemovable = props.get("isRemovable", true, Boolean.class);

                    Forest forest = new Forest(x, y, w, h);
                    forest.isRemovable = isRemovable;
                    forest.treeCount = 1;
                    forest.removeCost = forest.treeCount * GameEngine.treeRemoveCost;

                    // VEHICLE SPAWN POINTS
                    if (!isRemovable) {
                        Integer forestSpawnX = props.get("spawnX", Integer.class);
                        Integer forestSpawnY = props.get("spawnY", Integer.class);
                        Integer forestSpawnDirX = props.get("spawnDirX", Integer.class);
                        Integer forestSpawnDirY = props.get("spawnDirY", Integer.class);
                        Integer forestArrivalX = props.get("arrivalX", Integer.class);
                        Integer forestArrivalY = props.get("arrivalY", Integer.class);

                        if (forestSpawnX != null) forest.spawnX = forestSpawnX;
                        if (forestSpawnY != null) forest.spawnY = forestSpawnY;
                        if (forestSpawnDirX != null) forest.spawnDirX = forestSpawnDirX;
                        if (forestSpawnDirY != null) forest.spawnDirY = forestSpawnDirY;
                        if (forestArrivalX != null) forest.arrivalX = forestArrivalX;
                        if (forestArrivalY != null) forest.arrivalY = forestArrivalY;

                        String forestMaterialType = props.get("materialType", String.class);
                        if (forestMaterialType != null) forest.materialType = forestMaterialType;
                    }

                    for (int tx = x; tx < x + w; tx++) {
                        for (int ty = y; ty < y + h+ 1; ty++) {
                            tiles[tx][ty].setOccupant(forest);
                        }
                    }
                    forests.add(forest);
                    break;
            }
        }
    }

    public boolean hasNeighborRoad(Tile tile) {
        if (tile == null) return false;

        for (Tile n : getNeighbors(tile)) {
            System.out.println("Neighbor " + n.getX() + "," + n.getY() +
                " has ROAD = " + n.hasLayer(LayerType.ROAD));
            if (n != null && n.hasLayer(LayerType.ROAD)) {
                return true;
            }
        }
        return false;
    }

    public int countConnectedBridges(Tile startTile, Class<? extends Bridge> bridgeType) {
        Set<Tile> visited = new HashSet<>();
        Queue<Tile> queue = new LinkedList<>();

        for (Tile neighbor : getNeighbors(startTile)) {
            TileLayer layer = neighbor.getLayer(LayerType.ROAD);
            if (layer != null && bridgeType.isInstance(layer)) {
                queue.add(neighbor);
                visited.add(neighbor);
            }
        }

        while (!queue.isEmpty()) {
            Tile current = queue.poll();
            for (Tile neighbor : getNeighbors(current)) {
                if (!visited.contains(neighbor)) {
                    TileLayer layer = neighbor.getLayer(LayerType.ROAD);
                    if (layer != null && bridgeType.isInstance(layer)) {
                        visited.add(neighbor);
                        queue.add(neighbor);
                    }
                }
            }
        }

        return visited.size();
    }

    public List<Forest> getForests() {
        return forests;
    }

    public TiledMapTile getRoadTile() {
        return roadTile;
    }

    public TiledMapTile getBridgeTile() {
        return  bridgeTile;
    }

    public List<Facility> getFacilities()
    {
        return facilities;
    }

    public List<City> getCities()
    {
        return cities;
    }


    public void removeForestVisual(int x, int y) {
        if (forestVisualLayer == null) return;
        forestVisualLayer.setCell(x, y, null);
    }

    public void placeForestVisual(int x, int y) {
        // 2×3-as blokk
        int[][] ids = {
            {87, 88},
            {81, 82},
            {75, 76}
        };

        if (forestVisualLayer == null) return;

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 2; col++) {
                TiledMapTile tile = tiledMap.getTileSets().getTile(ids[row][col]);
                if (tile == null) continue;
                TiledMapTileLayer.Cell cell = new TiledMapTileLayer.Cell();
                cell.setTile(tile);
                forestVisualLayer.setCell(x + col, y + row, cell);
            }
        }
    }

    private void loadWaterTileIds() {
        try {
            com.badlogic.gdx.files.FileHandle file = com.badlogic.gdx.Gdx.files.internal("mainmap.tmx");
            javax.xml.parsers.DocumentBuilder db =
                javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder();
            org.w3c.dom.Document doc = db.parse(file.read());

            org.w3c.dom.NodeList wangTiles = doc.getElementsByTagName("wangtile");
            for (int i = 0; i < wangTiles.getLength(); i++) {
                org.w3c.dom.Element el = (org.w3c.dom.Element) wangTiles.item(i);
                String wangId = el.getAttribute("wangid");
                int tileId = Integer.parseInt(el.getAttribute("tileid"));

                int[] values = Arrays.stream(wangId.split(","))
                    .mapToInt(Integer::parseInt)
                    .toArray();

                boolean hasWater = false;
                boolean hasOther = false;

                for (int v : values) {
                    if (v == 1) hasWater = true;
                    if (v == 2 || v == 3) hasOther = true;
                }

                if (hasWater && !hasOther) {
                    waterTileIds.add(tileId + 1);
                } else if (hasWater && hasOther) {
                    transitionTileIds.add(tileId + 1);
                }
            }
        } catch (Exception e) {
            System.err.println("Wang water tile parse error: " + e.getMessage());
        }
    }
    public int getGarageFirstGid() {
        com.badlogic.gdx.maps.tiled.TiledMapTileSet smithySet =
            tiledMap.getTileSets().getTileSet("Smithy-TD-extruded");

        if (smithySet == null) {
            System.err.println("Smithy tileset NOT FOUND!");
            return -1;
        }

        return smithySet.getProperties().get("firstgid", Integer.class);
    }

    public int getBusStopFirstGid() {
        com.badlogic.gdx.maps.tiled.TiledMapTileSet bsicsSet =
            tiledMap.getTileSets().getTileSet(2);


        if (bsicsSet == null) {
            System.err.println("bsics tileset NOT FOUND!");
            return -1;
        }

        return bsicsSet.getProperties().get("firstgid", Integer.class);
    }

    public Factory findNearestFactory(Tile from, String materialType) {
        System.out.println("Looking for factory that accepts: " + materialType);
        Factory nearest = null;
        int shortestPath = Integer.MAX_VALUE;

        for (Facility f : facilities) {
            if (!(f instanceof Factory)) continue;
            System.out.println("Factory found, acceptedMaterial: '" + f.acceptedMaterial + "'");

            if (f.arrivalX == -1 || f.arrivalY == -1) continue;

            if (!f.acceptedMaterial.equals(materialType)) {
                System.out.println("Skipping factory - accepts: '" + f.acceptedMaterial + "' but need: '" + materialType + "'");
                continue;
            }

            System.out.println("Factory matches! arrivalX: " + f.arrivalX + " arrivalY: " + f.arrivalY);
            Tile to = getTile(f.arrivalX, f.arrivalY);
            System.out.println("Arrival tile: " + to);
            List<Tile> path = findShortestPath(from, to);
            System.out.println("Path size: " + path.size());

            if (!path.isEmpty() && path.size() < shortestPath) {
                shortestPath = path.size();
                nearest = (Factory) f;
            }
        }
        System.out.println("Nearest factory: " + nearest);
        return nearest;
    }

    public Tile findNearestCity(Tile from) {
        Tile nearest = null;
        int shortestPath = Integer.MAX_VALUE;

        for (City c : cities) {
            if (c.arrivalX == -1 || c.arrivalY == -1) continue;

            Tile to = getTile(c.arrivalX, c.arrivalY);
            List<Tile> path = findShortestPath(from, to);

            if (!path.isEmpty() && path.size() < shortestPath) {
                shortestPath = path.size();
                nearest = to;
            }
        }
        return nearest;
    }

    public TiledMapTileLayer getGraphicsLayer() {
        return (TiledMapTileLayer) tiledMap.getLayers().get("GRAPHICS");
    }
}
