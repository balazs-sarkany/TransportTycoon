package hu.elte.sztech.azulejos.core;

import com.badlogic.gdx.Game;
import hu.elte.sztech.azulejos.persistence.Database;
import hu.elte.sztech.azulejos.ui.FirstScreen;
import hu.elte.sztech.azulejos.ui.GameOverScreen;
import hu.elte.sztech.azulejos.ui.GameScreen;
import hu.elte.sztech.azulejos.worldmap.City;
import hu.elte.sztech.azulejos.worldmap.Map;
import hu.elte.sztech.azulejos.worldmap.Tile;
import hu.elte.sztech.azulejos.worldmap.facilities.Facility;
import hu.elte.sztech.azulejos.worldmap.facilities.Material;
import hu.elte.sztech.azulejos.worldmap.facilities.Materials;
import hu.elte.sztech.azulejos.worldmap.Forest;
import hu.elte.sztech.azulejos.vehicles.*;
import hu.elte.sztech.azulejos.worldmap.facilities.*;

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

        for (Facility facility : map.getFacilities()) {
            if (facility.spawnX == -1 || facility.spawnY == -1) continue;

            Vehicle vehicle;
            Materials mat = Materials.valueOf(facility.materialType);
            Material material = new Material(mat, mat.value, facility);
            if (facility instanceof Factory || facility instanceof Farm) {
                vehicle = new SmallTruck(material, facility, null);
            } else {
                vehicle = new BigTruck(material, facility, null);
            }

            vehicle.gridX = facility.spawnX;
            vehicle.gridY = facility.spawnY;
            vehicle.directionX = facility.spawnDirX;
            vehicle.directionY = facility.spawnDirY;
            vehicle.startTile = map.getTile(facility.spawnX, facility.spawnY);

            if (vehicle instanceof BigTruck) {
                System.out.println("BigTruck for facility: " + facility.getClass().getSimpleName() + " materialType: " + facility.materialType);
                Factory nearestFactory = map.findNearestFactory(vehicle.startTile, facility.materialType);
                System.out.println("Nearest factory found: " + (nearestFactory != null ? nearestFactory.getX() + ", " + nearestFactory.getY() : "null"));
                if (nearestFactory != null) {
                    vehicle.endTile = map.getTile(facility.arrivalX, facility.arrivalY);
                    ((BigTruck) vehicle).factoryTile = map.getTile(nearestFactory.arrivalX, nearestFactory.arrivalY);
                    ((BigTruck) vehicle).setDestinationFactory(nearestFactory);
                }
            } else {
                Tile nearestCity = map.findNearestCity(vehicle.startTile);
                if (nearestCity != null) {
                    vehicle.endTile = map.getTile(((SmallTruck)vehicle).a.arrivalX, ((SmallTruck)vehicle).a.arrivalY);
                    ((SmallTruck) vehicle).cityTile = nearestCity;
                    vehicle.arrivalTile = map.getTile(((SmallTruck)vehicle).a.arrivalX, ((SmallTruck)vehicle).a.arrivalY);
                }
            }

            if (vehicle.startTile != null && vehicle.endTile != null) {
                List<Tile> path = map.findShortestPath(vehicle.startTile, vehicle.endTile);
                if (!path.isEmpty()) {
                    vehicle.path = path;
                }
            }
            player.vehicles.add(vehicle);
        }

        for (Forest forest : map.getForests()) {
            if (forest.isRemovable) continue;
            if (forest.spawnX == -1 || forest.spawnY == -1) continue;

            Materials mat = Materials.valueOf(forest.materialType);
            Material material = new Material(mat, mat.value, null);
            BigTruck truck = new BigTruck(material, forest, null);
            truck.gridX = forest.spawnX;
            truck.gridY = forest.spawnY;
            truck.directionX = forest.spawnDirX;
            truck.directionY = forest.spawnDirY;
            truck.startTile = map.getTile(forest.spawnX, forest.spawnY);

            Factory nearestFactory = map.findNearestFactory(truck.startTile, forest.materialType);
            if (nearestFactory != null) {
                truck.endTile = map.getTile(forest.arrivalX, forest.arrivalY);
                truck.factoryTile = map.getTile(nearestFactory.arrivalX, nearestFactory.arrivalY);
                truck.setDestinationFactory(nearestFactory);
            }

            if (truck.startTile != null && truck.endTile != null) {
                List<Tile> path = map.findShortestPath(truck.startTile, truck.endTile);
                if (!path.isEmpty()) {
                    truck.path = path;
                }
            }
            truck.arrivalTile = map.getTile(forest.arrivalX, forest.arrivalY);
            // System.out.println("Forest object id: " + System.identityHashCode(forest));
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

    public void reset() {
        player = new Player();
        gameTimer = new Timer();
        map = new Map(100 * TILE_SIZE, 70 * TILE_SIZE);
        map.load();
        currentMap = map;
        for (Facility facility : map.getFacilities()) {
            if (facility.spawnX == -1 || facility.spawnY == -1) continue;

            Vehicle vehicle;
            Materials mat = Materials.valueOf(facility.materialType);
            Material material = new Material(mat, mat.value, facility);
            if (facility instanceof Factory || facility instanceof Farm) {
                vehicle = new SmallTruck(material, facility, null);
            } else {
                vehicle = new BigTruck(material, facility, null);
            }

            vehicle.gridX = facility.spawnX;
            vehicle.gridY = facility.spawnY;
            vehicle.directionX = facility.spawnDirX;
            vehicle.directionY = facility.spawnDirY;
            vehicle.startTile = map.getTile(facility.spawnX, facility.spawnY);

            if (vehicle instanceof BigTruck) {
                System.out.println("BigTruck for facility: " + facility.getClass().getSimpleName() + " materialType: " + facility.materialType);
                Factory nearestFactory = map.findNearestFactory(vehicle.startTile, facility.materialType);
                System.out.println("Nearest factory found: " + (nearestFactory != null ? nearestFactory.getX() + ", " + nearestFactory.getY() : "null"));
                if (nearestFactory != null) {
                    vehicle.endTile = map.getTile(facility.arrivalX, facility.arrivalY);
                    ((BigTruck) vehicle).factoryTile = map.getTile(nearestFactory.arrivalX, nearestFactory.arrivalY);
                    ((BigTruck) vehicle).setDestinationFactory(nearestFactory);
                }
            } else {
                Tile nearestCity = map.findNearestCity(vehicle.startTile);
                if (nearestCity != null) {
                    vehicle.endTile = map.getTile(((SmallTruck)vehicle).a.arrivalX, ((SmallTruck)vehicle).a.arrivalY);
                    ((SmallTruck) vehicle).cityTile = nearestCity;
                    vehicle.arrivalTile = map.getTile(((SmallTruck)vehicle).a.arrivalX, ((SmallTruck)vehicle).a.arrivalY);
                }
            }

            if (vehicle.startTile != null && vehicle.endTile != null) {
                List<Tile> path = map.findShortestPath(vehicle.startTile, vehicle.endTile);
                if (!path.isEmpty()) {
                    vehicle.path = path;
                }
            }
            player.vehicles.add(vehicle);
        }

        for (Forest forest : map.getForests()) {
            if (forest.isRemovable) continue;
            if (forest.spawnX == -1 || forest.spawnY == -1) continue;

            Materials mat = Materials.valueOf(forest.materialType);
            Material material = new Material(mat, mat.value, null);
            BigTruck truck = new BigTruck(material, forest, null);
            truck.gridX = forest.spawnX;
            truck.gridY = forest.spawnY;
            truck.directionX = forest.spawnDirX;
            truck.directionY = forest.spawnDirY;
            truck.startTile = map.getTile(forest.spawnX, forest.spawnY);

            Factory nearestFactory = map.findNearestFactory(truck.startTile, forest.materialType);
            if (nearestFactory != null) {
                truck.endTile = map.getTile(forest.arrivalX, forest.arrivalY);
                truck.factoryTile = map.getTile(nearestFactory.arrivalX, nearestFactory.arrivalY);
                truck.setDestinationFactory(nearestFactory);
            }

            if (truck.startTile != null && truck.endTile != null) {
                List<Tile> path = map.findShortestPath(truck.startTile, truck.endTile);
                if (!path.isEmpty()) {
                    truck.path = path;
                }
            }
            truck.arrivalTile = map.getTile(forest.arrivalX, forest.arrivalY);
            // System.out.println("Forest object id: " + System.identityHashCode(forest));
            player.vehicles.add(truck);
        }

        setScreen(new FirstScreen(this));
    }
    public void saveGame(){}

    public void loadGame(){}

    private void updateGame(){}

    public void gameOver(){setScreen(new GameOverScreen(this));}

    private void initializeEntities(){}

    public void changeSpeed(){}

    public Timer getGameTimer() { return gameTimer; }

    public Player getPlayer() {
        return player;
    }

    public Map getMap() { return map; }

}
