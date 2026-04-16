package hu.elte.sztech.azulejos.core;

import com.badlogic.gdx.Game;
import hu.elte.sztech.azulejos.persistence.Database;
import hu.elte.sztech.azulejos.ui.FirstScreen;
import hu.elte.sztech.azulejos.ui.GameScreen;
import hu.elte.sztech.azulejos.vehicles.BigTruck;
import hu.elte.sztech.azulejos.vehicles.Vehicle;
import hu.elte.sztech.azulejos.worldmap.City;
import hu.elte.sztech.azulejos.worldmap.Map;
import hu.elte.sztech.azulejos.worldmap.Tile;
import hu.elte.sztech.azulejos.worldmap.facilities.Facility;
import hu.elte.sztech.azulejos.worldmap.facilities.Material;
import hu.elte.sztech.azulejos.worldmap.facilities.Materials;
import hu.elte.sztech.azulejos.worldmap.Forest;

import java.util.List;


/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class GameEngine extends Game {
    public static final int TILE_SIZE = 16;
    public static final int treeRemoveCost = 2;

    public static Map currentMap;
    @Override
    public void create() {
        map = new Map(100*TILE_SIZE, 70*TILE_SIZE);
        map.load();
        currentMap = map;
        player = new Player();

        City firstCity = null;
        for (City c : map.getCities()) {
            if (c.spawnX != -1 && c.spawnY != -1) {
                firstCity = c;
                break;
            }
        }

        for (Facility facility : map.getFacilities()) {
            if (facility.spawnX == -1 || facility.spawnY == -1) continue;

            Material material = new Material(Materials.WOOD, 10, facility);
            BigTruck truck = new BigTruck(material, facility, firstCity);
            truck.gridX = facility.spawnX;
            truck.gridY = facility.spawnY;
            truck.directionX = facility.spawnDirX;
            truck.directionY = facility.spawnDirY;
            truck.startTile = map.getTile(facility.spawnX, facility.spawnY);
            truck.endTile = map.getTile(facility.arrivalX, facility.arrivalY);

            List<Tile> path = map.findShortestPath(truck.startTile, truck.endTile);
            if (!path.isEmpty()) {
                truck.path = path;
            }

            player.vehicles.add(truck);
        }

        for (Forest forest : map.getForests()) {
            if (forest.isRemovable) continue;
            if (forest.spawnX == -1 || forest.spawnY == -1) continue;

            Material material = new Material(Materials.WOOD, 10, null);
            BigTruck truck = new BigTruck(material, null, firstCity);
            truck.gridX = forest.spawnX;
            truck.gridY = forest.spawnY;
            truck.directionX = forest.spawnDirX;
            truck.directionY = forest.spawnDirY;
            truck.startTile = map.getTile(forest.spawnX, forest.spawnY);
            truck.endTile = map.getTile(forest.arrivalX, forest.arrivalY);

            List<Tile> path = map.findShortestPath(truck.startTile, truck.endTile);
            if (!path.isEmpty()) {
                truck.path = path;
            }

            player.vehicles.add(truck);
        }

        for (City city : map.getCities()) {
            if (city.spawnX == -1 || city.spawnY == -1) continue;

            BigTruck truck = new BigTruck(null, null, city);
            truck.gridX = city.spawnX;
            truck.gridY = city.spawnY;
            truck.directionX = city.spawnDirX;
            truck.directionY = city.spawnDirY;
            truck.startTile = map.getTile(city.spawnX, city.spawnY);
            truck.endTile = null;
            player.vehicles.add(truck);
            System.out.println("vehicle dirX: " + truck.directionX + " dirY: " + truck.directionY);
            System.out.println("City spawnDirX: " + city.spawnDirX + " spawnDirY: " + city.spawnDirY);
        }


        setScreen(new FirstScreen(this));
    }

    public static Player player;
    private Timer gameTimer = new Timer();
    private FirstScreen firstScreen;
    private Database database;
    private Map map;
    private boolean isGameOver;
    private List<Vehicle> vehicles;
    private GameScreen gameScreen;
    private int WINDOW_WIDTH;
    private int WINDOW_HEIGHT;

    public void newGame(){}

    public void saveGame(){}

    public void loadGame(){}

    private void updateGame(){}

    private void gameOver(){}

    private void initializeEntities(){}

    public void changeSpeed(){}

    public Timer getGameTimer() { return gameTimer; }

    public Player getPlayer() {
        return player;
    }

}
