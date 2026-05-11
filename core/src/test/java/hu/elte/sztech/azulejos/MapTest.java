package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.worldmap.*;
import hu.elte.sztech.azulejos.worldmap.facilities.Factory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class MapTest {

    private Map map;

    @BeforeEach
    void setup() {
        map = new Map(20, 20);
    }

    @Test
    void testMapDimensions() {
        assertEquals(20, map.getWidth());
        assertEquals(20, map.getHeight());
    }

    @Test
    void testAllTilesInitialized() {
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                assertNotNull(map.getTile(x, y));
            }
        }
    }

    @Test
    void testAllTilesBuildableByDefault() {
        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                assertTrue(map.getTile(x, y).buildable);
            }
        }
    }

    @Test
    void testGetTileInBounds() {
        assertNotNull(map.getTile(0, 0));
        assertNotNull(map.getTile(19, 19));
        assertNotNull(map.getTile(10, 10));
    }

    @Test
    void testGetTileOutOfBounds() {
        assertNull(map.getTile(-1, 0));
        assertNull(map.getTile(0, -1));
        assertNull(map.getTile(20, 0));
        assertNull(map.getTile(0, 20));
        assertNull(map.getTile(-1, -1));
        assertNull(map.getTile(100, 100));
    }

    @Test
    void testGetTileReturnsCorrectPosition() {
        Tile t = map.getTile(5, 7);
        assertEquals(5, t.getX());
        assertEquals(7, t.getY());
    }

    @Test
    void testGetNeighborsCenterTileHasFour() {
        Tile t = map.getTile(5, 5);
        List<Tile> neighbors = map.getNeighbors(t);
        assertEquals(4, neighbors.size());
    }

    @Test
    void testGetNeighborsCornerTileHasTwo() {
        Tile t = map.getTile(0, 0);
        List<Tile> neighbors = map.getNeighbors(t);
        assertEquals(2, neighbors.size());
    }

    @Test
    void testGetNeighborsEdgeTileHasThree() {
        Tile t = map.getTile(0, 5); // left edge
        List<Tile> neighbors = map.getNeighbors(t);
        assertEquals(3, neighbors.size());
    }

    @Test
    void testGetNeighborsContainsCorrectTiles() {
        Tile t = map.getTile(5, 5);
        List<Tile> neighbors = map.getNeighbors(t);
        assertTrue(neighbors.contains(map.getTile(5, 6))); // up
        assertTrue(neighbors.contains(map.getTile(5, 4))); // down
        assertTrue(neighbors.contains(map.getTile(4, 5))); // left
        assertTrue(neighbors.contains(map.getTile(6, 5))); // right
    }

    @Test
    void testHasNeighborRoadReturnsFalseWhenNoRoads() {
        Tile t = map.getTile(5, 5);
        assertFalse(map.hasNeighborRoad(t));
    }

    @Test
    void testHasNeighborRoadReturnsTrueWhenNeighborHasRoad() {
        map.getTile(4, 5).addLayer(new Road());
        assertTrue(map.hasNeighborRoad(map.getTile(5, 5)));
    }

    @Test
    void testHasNeighborRoadReturnsFalseForNull() {
        assertFalse(map.hasNeighborRoad(null));
    }

    @Test
    void testHasNeighborRoadOnlyChecksDirectNeighbors() {
        // road is 2 tiles away, not a direct neighbor
        map.getTile(3, 5).addLayer(new Road());
        assertFalse(map.hasNeighborRoad(map.getTile(5, 5)));
    }

    @Test
    void testCountConnectedBridgesZeroWhenNoBridges() {
        Tile t = map.getTile(5, 5);
        assertEquals(0, map.countConnectedBridges(t, SmallBridge.class));
    }

    @Test
    void testCountConnectedBridgesCountsOneBridge() {
        map.getTile(4, 5).addLayer(new SmallBridge());
        assertEquals(1, map.countConnectedBridges(map.getTile(5, 5), SmallBridge.class));
    }

    @Test
    void testCountConnectedBridgesCountsChain() {
        map.getTile(4, 5).addLayer(new SmallBridge());
        map.getTile(3, 5).addLayer(new SmallBridge());
        map.getTile(2, 5).addLayer(new SmallBridge());
        assertEquals(3, map.countConnectedBridges(map.getTile(5, 5), SmallBridge.class));
    }

    @Test
    void testCountConnectedBridgesDoesNotCountDifferentType() {
        map.getTile(4, 5).addLayer(new MediumBridge());
        assertEquals(0, map.countConnectedBridges(map.getTile(5, 5), SmallBridge.class));
    }

    @Test
    void testCountConnectedBridgesDoesNotCountPlainRoad() {
        map.getTile(4, 5).addLayer(new Road());
        assertEquals(0, map.countConnectedBridges(map.getTile(5, 5), SmallBridge.class));
    }

    @Test
    void testPathExistsBetweenConnectedRoads() {
        Tile start = placeRoad(1, 1);
        placeRoad(2, 1);
        Tile end = placeRoad(3, 1);

        List<Tile> path = map.findShortestPath(start, end);

        assertFalse(path.isEmpty());
        assertEquals(start, path.get(0));
        assertEquals(end, path.get(path.size() - 1));
        assertEquals(3, path.size());
    }

    @Test
    void testNoPathIfRoadsNotConnected() {
        Tile start = placeRoad(1, 1);
        Tile end = placeRoad(5, 5);

        List<Tile> path = map.findShortestPath(start, end);

        assertTrue(path.isEmpty());
    }

    @Test
    void testPathOnlyUsesRoadTiles() {
        Tile start = placeRoad(1, 1);
        placeRoad(2, 1);
        Tile end = placeRoad(3, 1);

        List<Tile> path = map.findShortestPath(start, end);

        for (Tile t : path) {
            assertTrue(t.hasLayer(LayerType.ROAD));
        }
    }

    @Test
    void testPathEmptyIfStartNotRoad() {
        Tile start = map.getTile(1, 1);
        Tile end = placeRoad(3, 1);

        assertTrue(map.findShortestPath(start, end).isEmpty());
    }

    @Test
    void testPathEmptyIfEndNotRoad() {
        Tile start = placeRoad(1, 1);
        Tile end = map.getTile(5, 5);

        assertTrue(map.findShortestPath(start, end).isEmpty());
    }

    @Test
    void testShortestPathCorrectLength() {
        Tile start = placeRoad(1, 1);
        placeRoad(2, 1);
        placeRoad(3, 1);
        Tile end = placeRoad(4, 1);

        List<Tile> path = map.findShortestPath(start, end);

        assertEquals(4, path.size());
        assertEquals(start, path.get(0));
        assertEquals(end, path.get(path.size() - 1));
    }

    @Test
    void testPathStartEqualsEnd() {
        Tile start = placeRoad(5, 5);
        List<Tile> path = map.findShortestPath(start, start);
        // path to itself should contain just the start tile
        assertFalse(path.isEmpty());
        assertEquals(start, path.get(0));
    }

    @Test
    void testPathChoosesShorterRoute() {
        // two routes: short (3 tiles) and long (5 tiles)
        Tile start = placeRoad(1, 1);
        // short route: 1,1 → 2,1 → 3,1
        placeRoad(2, 1);
        Tile end = placeRoad(3, 1);
        // long detour: 1,1 → 1,2 → 2,2 → 3,2 → 3,1
        placeRoad(1, 2);
        placeRoad(2, 2);
        placeRoad(3, 2);

        List<Tile> path = map.findShortestPath(start, end);

        assertEquals(3, path.size()); // takes the short route
    }

    @Test
    void testPathOccupiedTilesAreStillTraversable() {
        // pathfinding does not block on occupied tiles — documents current behavior
        Tile start = placeRoad(1, 1);
        Tile mid = placeRoad(2, 1);
        Tile end = placeRoad(3, 1);
        mid.setOccupant(new City(2, 1, 1, 1));

        List<Tile> path = map.findShortestPath(start, end);

        assertFalse(path.isEmpty());
    }

    @Test
    void testConnectedRoadsHavePath() {
        Tile a = placeRoad(1, 1);
        placeRoad(2, 1);
        Tile b = placeRoad(3, 1);

        List<Tile> path = map.findShortestPath(a, b);
        assertFalse(path.isEmpty());
    }

    @Test
    void testDisconnectedRoadsHaveNoPath() {
        Tile a = placeRoad(1, 1);
        Tile b = placeRoad(5, 5);

        List<Tile> path = map.findShortestPath(a, b);
        assertTrue(path.isEmpty());
    }

    @Test
    void testFindNearestFactoryReturnsNullWhenNoFactories() {
        Tile from = placeRoad(1, 1);
        assertNull(map.findNearestFactory(from, "WOOD"));
    }

    @Test
    void testFindNearestFactoryReturnsNullWhenMaterialDoesNotMatch() {
        Tile from = placeRoad(1, 1);
        placeRoad(2, 1);
        placeRoad(3, 1);

        Factory factory = new Factory(4, 1, 1, 1);
        factory.acceptedMaterial = "IRON";
        factory.arrivalX = 3;
        factory.arrivalY = 1;
        map.getFacilities().add(factory);

        assertNull(map.findNearestFactory(from, "WOOD"));
    }

    @Test
    void testFindNearestFactoryReturnsMatchingFactory() {
        Tile from = placeRoad(1, 1);
        placeRoad(2, 1);
        placeRoad(3, 1);

        Factory factory = new Factory(4, 1, 1, 1);
        factory.acceptedMaterial = "WOOD";
        factory.arrivalX = 3;
        factory.arrivalY = 1;
        map.getFacilities().add(factory);

        Factory result = map.findNearestFactory(from, "WOOD");
        assertNotNull(result);
        assertEquals(factory, result);
    }

    @Test
    void testFindNearestFactorySkipsFactoryWithNoArrival() {
        Tile from = placeRoad(1, 1);

        Factory factory = new Factory(4, 1, 1, 1);
        factory.acceptedMaterial = "WOOD";
        // arrivalX/Y stay at -1
        map.getFacilities().add(factory);

        assertNull(map.findNearestFactory(from, "WOOD"));
    }

    @Test
    void testFindNearestCityReturnsNullWhenNoCities() {
        Tile from = placeRoad(1, 1);
        assertNull(map.findNearestCity(from));
    }

    @Test
    void testFindNearestCityReturnsNullWhenNoArrivalSet() {
        Tile from = placeRoad(1, 1);
        City city = new City(5, 5, 1, 1);
        // arrivalX/Y stay -1
        map.getCities().add(city);
        assertNull(map.findNearestCity(from));
    }

    @Test
    void testFindNearestCityReturnsConnectedCity() {
        Tile from = placeRoad(1, 1);
        placeRoad(2, 1);
        placeRoad(3, 1);

        City city = new City(4, 1, 1, 1);
        city.arrivalX = 3;
        city.arrivalY = 1;
        map.getCities().add(city);

        Tile result = map.findNearestCity(from);
        assertNotNull(result);
        assertEquals(3, result.getX());
        assertEquals(1, result.getY());
    }

    @Test
    void testGetForestsInitiallyEmpty() {
        assertTrue(map.getForests().isEmpty());
    }

    @Test
    void testForestCanBeAddedAndRetrieved() {
        Forest f = new Forest(3, 3, 1, 1);
        map.getForests().add(f);
        assertEquals(1, map.getForests().size());
        assertSame(f, map.getForests().get(0));
    }

    @Test
    void testForestCanBeRemoved() {
        Forest f = new Forest(3, 3, 1, 1);
        map.getForests().add(f);
        map.getForests().remove(f);
        assertTrue(map.getForests().isEmpty());
    }

    @Test
    void testRemoveForestVisualDoesNotThrowWhenNoTiledMap() {
        // forestVisualLayer is null in test mode → should just return
        assertDoesNotThrow(() -> map.removeForestVisual(5, 5));
    }

    private Tile placeRoad(int x, int y) {
        Tile t = map.getTile(x, y);
        t.addLayer(new Road());
        return t;
    }
}
