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

        if (firstCity != null && !map.getFacilities().isEmpty()) {
            Facility facility = map.getFacilities().get(0);
            Material material = new Material(Materials.WOOD, 10, facility);
            BigTruck truck = new BigTruck(material, facility, firstCity);
            truck.gridX = firstCity.spawnX;
            truck.gridY = firstCity.spawnY;
            truck.directionX = firstCity.spawnDirX;
            truck.directionY = firstCity.spawnDirY;
            Tile startTile = map.getTile(firstCity.spawnX, firstCity.spawnY);
            Tile endTile   = map.getTile(facility.getX(), facility.getY());
            truck.startTile = startTile;
            truck.endTile   = endTile;
            truck.path      = map.findShortestPath(startTile, endTile);
            player.vehicles.add(truck);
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
