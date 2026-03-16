package hu.elte.sztech.azulejos;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;

import java.util.ArrayList;
import java.util.List;

public class Map
{
    private Tile[][] tiles;
    private int width, height;
    private List<City> cities = new ArrayList<>();
    private List<Facility> facilities = new ArrayList<>();
    private List<Forest> forests = new ArrayList<>();
    private List<Vehicle> vehicles = new ArrayList<>();

    private TiledMap tiledMap;
    private TiledMapTileLayer terrainLayer;
    private TiledMapTileLayer forestVisualLayer;
    private TiledMapTileLayer roadStaticLayer;


    public void load() {
        tiledMap = new TmxMapLoader().load("mainmap.tmx");

        terrainLayer = (TiledMapTileLayer) tiledMap.getLayers().get("TERRAIN");
        forestVisualLayer = (TiledMapTileLayer) tiledMap.getLayers().get("FOREST");
        roadStaticLayer = (TiledMapTileLayer) tiledMap.getLayers().get("ROAD_STATIC");

        width = terrainLayer.getWidth();
        height = terrainLayer.getHeight();
        tiles = new Tile[width][height];

        initTiles();
        loadObjects();

    }
    public Map(int width, int height)
    {
        this.width = width;
        this.height = height;
        tiles = new Tile[width][height];
    }

    public Tile getTile(int x, int y)
    {
        if (x >= 0 && x < width && y >= 0 && y < height)
        {
            return tiles[x][y];
        }
        return null;
    }

    public List<Tile> getNeighbors(Tile tile)
    {
        // TODO
        return new ArrayList<>();
    }

    public List<Tile> findShortestPath(BusStop from, BusStop to)
    {
        // TODO
        return new ArrayList<>();
    }
    public TiledMap getTiledMap() {
        return tiledMap;
    }
    public int getWidth() { return width; }
    public int getHeight() { return height; }

    private void initTiles() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                tiles[x][y] = new Tile(x, y, width, height);

                // isWater PROPERTY READING
                TiledMapTileLayer.Cell cell = terrainLayer.getCell(x, y);
                if (cell != null) {
                    MapProperties props = cell.getTile().getProperties();
                    boolean isWater = props.get("isWater", false, Boolean.class);
                    tiles[x][y].buildable = !isWater;
                }

                // ROAD_STATIC
                if (roadStaticLayer.getCell(x, y) != null) {
                    Road road = new Road();
                    road.isRemovable = false;
                    tiles[x][y].addLayer(road);
                }
            }
        }
    }

    private void loadObjects() {
        MapLayer objectLayer = tiledMap.getLayers().get("OBJECTS");

        for (MapObject obj : objectLayer.getObjects()) {
            MapProperties props = obj.getProperties();
            String objClass = props.get("type", String.class);

            if (objClass == null) continue;

            int x = (int)(props.get("x", Float.class) / GameEngine.TILE_SIZE);
            int y = (int)(props.get("y", Float.class) / GameEngine.TILE_SIZE);
            int w = (int)(props.get("width", Float.class) / GameEngine.TILE_SIZE);
            int h = (int)(props.get("height", Float.class) / GameEngine.TILE_SIZE);

            switch (objClass) {
                case "City":
                    City city = new City(x, y, w, h);
                    cities.add(city);
                    for (int tx = x; tx < x + w; tx++) {
                        for (int ty = y; ty < y + h; ty++) {
                            tiles[tx][ty].setOccupant(city);
                        }
                    }
                    break;

                case "Farm":
                    Farm farm = new Farm(x, y, w, h);
                    facilities.add(farm);
                    for (int tx = x; tx < x + w; tx++) {
                        for (int ty = y; ty < y + h; ty++) {
                            tiles[tx][ty].setOccupant(farm);
                        }
                    }
                    break;

                case "Mine":
                    Mine mine = new Mine(x, y, w, h);
                    facilities.add(mine);
                    for (int tx = x; tx < x + w; tx++) {
                        for (int ty = y; ty < y + h; ty++) {
                            tiles[tx][ty].setOccupant(mine);
                        }
                    }
                    break;

                case "Factory":
                    Factory factory = new Factory(x, y, w, h );
                    facilities.add(factory);
                    for (int tx = x; tx < x + w; tx++) {
                        for (int ty = y; ty < y + h; ty++) {
                            tiles[tx][ty].setOccupant(factory);
                        }
                    }
                    break;

                case "Forest":
                    boolean isRemovable = props.get("isRemovable", true, Boolean.class);
                    float fw = props.get("width", Float.class) / GameEngine.TILE_SIZE;
                    float fh = props.get("height", Float.class) / GameEngine.TILE_SIZE;

                    Forest forest = new Forest(x, y, w, h);
                    forest.isRemovable = isRemovable;
                    forest.treeCount = (int)(fw * fh); // FROM T
                    forest.removeCost = forest.treeCount * GameEngine.treeRemoveCost;

                    for (int tx = x; tx < x + (int)fw; tx++) {
                        for (int ty = y; ty < y + (int)fh; ty++) {
                            tiles[tx][ty].setOccupant(forest);
                        }
                    }
                    forests.add(forest);
                    break;
            }
        }
    }
}
