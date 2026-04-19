package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.worldmap.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ForestTest {

    @Test
    void testForestDoesNotSpreadToWater() {
        Map map = new Map(5, 5);
        Tile t = map.getTile(2, 2);
        t.buildable = false;

        Forest f = new Forest(1, 2, 1, 1);

        f.spread(t);

        assertNull(t.getOccupant());
    }

    @Test
    void testForestSpreadsToBuildableTile() {
        Map map = new Map(5, 5);
        Tile t = map.getTile(2, 2);
        t.buildable = true;

        Forest f = new Forest(1, 2, 1, 1);

        f.spread(t);

        assertNotNull(t.getOccupant());
        assertTrue(t.getOccupant() instanceof Forest);
    }

    @Test
    void testForestDoesNotSpreadToOccupiedTile() {
        Map map = new Map(5, 5);
        Tile t = map.getTile(2, 2);
        t.buildable = true;
        t.setOccupant(new City(2, 2, 1, 1));

        Forest f = new Forest(1, 2, 1, 1);

        f.spread(t);

        assertTrue(t.getOccupant() instanceof City);
    }

    @Test
    void testForestDoesNotSpreadToRoad() {
        Map map = new Map(5, 5);
        Tile t = map.getTile(2, 2);
        t.addLayer(new Road());
        t.buildable = false;

        Forest f = new Forest(1, 2, 1, 1);

        f.spread(t);

        assertTrue(t.hasLayer(LayerType.ROAD));
        assertNull(t.getOccupant());
    }

    @Test
    void testForestGrowIncreasesTreeCount() {
        Forest f = new Forest(1, 1, 1, 1);
        int before = f.treeCount;

        f.grow();

        assertEquals(before + 1, f.treeCount);
    }

    @Test
    void testForestSpreadCreatesNewForestInMap() {
        Map map = new Map(5, 5);
        Tile t = map.getTile(2, 2);
        t.buildable = true;

        Forest f = new Forest(1, 2, 1, 1);

        f.spread(t);

        assertNotNull(t.getOccupant());
        assertTrue(t.getOccupant() instanceof Forest);
    }
}
