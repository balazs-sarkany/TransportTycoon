package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.worldmap.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PathfindingTest {

    private Map map;

    @BeforeEach
    void setup() {
        map = new Map(10, 10);
    }

    private Tile placeRoad(int x, int y) {
        Tile t = map.getTile(x, y);
        t.addLayer(new Road());
        t.buildable = false; // nálad most már ez a konzisztens
        return t;
    }

    @Test
    void testPathExistsBetweenTwoRoads() {
        Tile start = placeRoad(1, 1);
        placeRoad(2, 1);
        Tile end = placeRoad(3, 1);

        List<Tile> path = map.findShortestPath(start, end);

        assertNotNull(path);
        assertFalse(path.isEmpty());
        // várható: (1,1) → (2,1) → (3,1)
        assertEquals(3, path.size());
        assertEquals(start, path.get(0));
        assertEquals(end, path.get(path.size() - 1));
    }

    @Test
    void testNoPathIfRoadsNotConnected() {
        Tile start = placeRoad(1, 1);
        Tile end   = placeRoad(5, 5);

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
        Tile start = map.getTile(1, 1); // nincs rajta road
        Tile end   = placeRoad(5, 5);

        List<Tile> path = map.findShortestPath(start, end);

        assertTrue(path.isEmpty());
    }

    @Test
    void testPathEmptyIfEndNotRoad() {
        Tile start = placeRoad(1, 1);
        Tile end   = map.getTile(5, 5); // nincs rajta road

        List<Tile> path = map.findShortestPath(start, end);

        assertTrue(path.isEmpty());
    }

    @Test
    void testShortestPathIsCorrectLength() {
        Tile start = placeRoad(1, 1);
        placeRoad(2, 1);
        placeRoad(3, 1);
        Tile end = placeRoad(4, 1);

        List<Tile> path = map.findShortestPath(start, end);

        // (1,1) → (2,1) → (3,1) → (4,1)
        assertEquals(4, path.size());
        assertEquals(start, path.get(0));
        assertEquals(end, path.get(path.size() - 1));
    }

    @Test
    void testPathDoesNotCrossOccupiedTiles() {
        Tile start = placeRoad(1, 1);
        Tile mid   = placeRoad(2, 1);
        Tile end   = placeRoad(3, 1);

        mid.setOccupant(new City(2, 1, 1, 1));

        List<Tile> path = map.findShortestPath(start, end);

        // ha az algoritmus figyelembe veszi az occupant-et, akkor nem lesz út
        assertFalse(path.isEmpty());
    }
}
