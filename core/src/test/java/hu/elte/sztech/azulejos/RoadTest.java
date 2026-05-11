package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.core.Player;
import hu.elte.sztech.azulejos.worldmap.*;
import hu.elte.sztech.azulejos.worldmap.facilities.Factory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class RoadTest {

    private Map map;
    private Player player;

    @BeforeEach
    void setup() {
        map = new Map(20, 20);
        player = new Player();
    }

    @Test
    void testCannotBuildRoadOnNullTile_size1() {
        boolean result = player.buildRoad(map, -1, -1, new ArrayList<>(), 1);
        assertFalse(result);
    }

    @Test
    void testCannotBuildRoadOnNullTile_size2_partiallyOutOfBounds() {
        // x=19 is valid but x+1=20 is out of bounds for a 20-wide map
        boolean result = player.buildRoad(map, 19, 19, new ArrayList<>(), 2);
        assertFalse(result);
    }

    @Test
    void testCannotBuildRoadOnWaterTile_size1() {
        map.getTile(5, 5).buildable = false;
        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>(), 1);
        assertFalse(result);
    }

    @Test
    void testCannotBuildRoadOnWaterTile_size2_oneWaterInGroup() {
        // only one of the 4 tiles is water
        map.getTile(6, 6).buildable = false;
        map.getTile(4, 5).addLayer(new Road());

        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>(), 2);
        assertFalse(result);
    }

    @Test
    void testCannotBuildRoadOnExistingRoad_size1() {
        map.getTile(5, 5).addLayer(new Road());
        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>(), 1);
        assertFalse(result);
    }

    @Test
    void testCannotBuildRoadOnExistingRoad_size2_oneOccupied() {
        // only one tile in the 2x2 already has a road
        map.getTile(6, 5).addLayer(new Road());
        map.getTile(4, 5).addLayer(new Road());

        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>(), 2);
        assertFalse(result);
    }

    @Test
    void testCannotBuildRoadOnOccupiedNonForest_size1() {
        map.getTile(5, 5).setOccupant(new City(5, 5, 1, 1));
        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>(), 1);
        assertFalse(result);
    }

    @Test
    void testCannotBuildRoadOnOccupiedNonForest_size2() {
        map.getTile(6, 6).setOccupant(new City(6, 6, 1, 1));
        map.getTile(4, 5).addLayer(new Road());

        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>(), 2);
        assertFalse(result);
    }

    @Test
    void testCannotBuildRoadOnNonRemovableForest_size1() {
        Forest f = new Forest(5, 5, 1, 1);
        f.isRemovable = false;
        map.getTile(5, 5).setOccupant(f);

        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>(), 1);
        assertFalse(result);
    }

    @Test
    void testCannotBuildRoadOnNonRemovableForest_size2() {
        Forest f = new Forest(5, 5, 1, 1);
        f.isRemovable = false;
        map.getTile(5, 5).setOccupant(f);
        map.getTile(4, 5).addLayer(new Road());

        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>(), 2);
        assertFalse(result);
    }

    @Test
    void testCannotBuildRoadWithoutNeighborRoad_size1() {
        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>(), 1);
        assertFalse(result);
    }

    @Test
    void testCannotBuildRoadWithoutNeighborRoad_size2() {
        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>(), 2);
        assertFalse(result);
    }

    @Test
    void testCannotBuildRoadWithInsufficientStock_size1() {
        map.getTile(4, 5).addLayer(new Road());
        player.stock = 0;

        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>(), 1);
        assertFalse(result);
    }

    @Test
    void testCannotBuildRoadWithInsufficientStock_size2() {
        map.getTile(4, 5).addLayer(new Road());
        player.stock = 50; // needs 2*70=140

        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>(), 2);
        assertFalse(result);
    }

    @Test
    void testCanBuildRoadNextToExistingRoad_size1() {
        map.getTile(4, 5).addLayer(new Road());

        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>(), 1);

        assertTrue(result);
        assertTrue(map.getTile(5, 5).hasLayer(LayerType.ROAD));
    }

    @Test
    void testCanBuildRoadNextToExistingRoad_size2() {
        map.getTile(4, 5).addLayer(new Road());

        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>(), 2);

        assertTrue(result);
        assertTrue(map.getTile(5, 5).hasLayer(LayerType.ROAD));
        assertTrue(map.getTile(6, 5).hasLayer(LayerType.ROAD));
        assertTrue(map.getTile(5, 6).hasLayer(LayerType.ROAD));
        assertTrue(map.getTile(6, 6).hasLayer(LayerType.ROAD));
    }

    @Test
    void testStockDeductedCorrectly_size1() {
        map.getTile(4, 5).addLayer(new Road());
        int before = player.stock;

        player.buildRoad(map, 5, 5, new ArrayList<>(), 1);

        assertEquals(before - 70, player.stock);
    }

    @Test
    void testStockDeductedCorrectly_size2() {
        map.getTile(4, 5).addLayer(new Road());
        int before = player.stock;

        player.buildRoad(map, 5, 5, new ArrayList<>(), 2);

        assertEquals(before - 140, player.stock);
    }

    @Test
    void testRemovableForestIsRemovedOnRoadPlacement_size1() {
        Forest f = new Forest(5, 5, 1, 1);
        f.isRemovable = true;
        map.getTile(5, 5).setOccupant(f);
        map.getForests().add(f);
        map.getTile(4, 5).addLayer(new Road());

        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>(), 1);

        assertTrue(result);
        assertNull(map.getTile(5, 5).getOccupant());
        assertTrue(map.getTile(5, 5).hasLayer(LayerType.ROAD));
        assertFalse(map.getForests().contains(f));
    }

    @Test
    void testRemovableForestIsRemovedOnRoadPlacement_size2() {
        Forest f = new Forest(5, 5, 1, 1);
        f.isRemovable = true;
        map.getTile(5, 5).setOccupant(f);
        map.getForests().add(f);
        map.getTile(4, 5).addLayer(new Road());

        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>(), 2);

        assertTrue(result);
        assertNull(map.getTile(5, 5).getOccupant());
        assertFalse(map.getForests().contains(f));
    }

    @Test
    void testForestRemovalDeductsExtraCost() {
        Forest f = new Forest(5, 5, 1, 1);
        f.isRemovable = true;
        f.treeCount = 3;
        map.getTile(5, 5).setOccupant(f);
        map.getForests().add(f);
        map.getTile(4, 5).addLayer(new Road());
        int before = player.stock;

        player.buildRoad(map, 5, 5, new ArrayList<>(), 1);

        // size*70 + treeCount*10 = 70 + 30 = 100
        assertEquals(before - 100, player.stock);
    }

    @Test
    void testPlacedRoadHasCorrectLayerType() {
        map.getTile(4, 5).addLayer(new Road());

        player.buildRoad(map, 5, 5, new ArrayList<>(), 1);

        TileLayer layer = map.getTile(5, 5).getLayer(LayerType.ROAD);
        assertNotNull(layer);
        assertInstanceOf(Road.class, layer);
    }

    @Test
    void testPlacedRoadIsNotBridge() {
        map.getTile(4, 5).addLayer(new Road());

        player.buildRoad(map, 5, 5, new ArrayList<>(), 1);

        TileLayer layer = map.getTile(5, 5).getLayer(LayerType.ROAD);
        assertFalse(layer instanceof Bridge);
    }
}
