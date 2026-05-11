package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.core.Player;
import hu.elte.sztech.azulejos.worldmap.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class BridgeTest {

    private Map map;
    private Player player;

    @BeforeEach
    void setup() {
        map = new Map(20, 20);
        player = new Player();
        // bridges require water tiles (buildable = false)
    }

    @Test
    void testCannotBuildBridgeOnNullTile() {
        boolean result = player.buildBridge(map, -1, -1, new ArrayList<>(), new SmallBridge());
        assertFalse(result);
    }

    @Test
    void testCannotBuildBridgePartiallyOutOfBounds_medium() {
        // MediumBridge has maxLength=2, so x=19 means x+1=20 is out of bounds
        setWater(19, 19);
        boolean result = player.buildBridge(map, 19, 19, new ArrayList<>(), new MediumBridge());
        assertFalse(result);
    }

    @Test
    void testCannotBuildBridgeOnBuildableTile_small() {
        // default tiles are buildable=true, bridge requires buildable=false (water)
        map.getTile(4, 5).addLayer(new Road());
        boolean result = player.buildBridge(map, 5, 5, new ArrayList<>(), new SmallBridge());
        assertFalse(result);
    }

    @Test
    void testCannotBuildBridgeOnMixedTiles_medium() {
        // one of the 2x2 tiles is not water
        setWater(5, 5);
        setWater(6, 5);
        setWater(5, 6);
        // 6,6 stays buildable=true
        map.getTile(4, 5).addLayer(new Road());

        boolean result = player.buildBridge(map, 5, 5, new ArrayList<>(), new MediumBridge());
        assertFalse(result);
    }

    @Test
    void testCannotBuildBridgeOnOccupiedTile() {
        setWater(5, 5);
        map.getTile(5, 5).setOccupant(new City(5, 5, 1, 1));
        map.getTile(4, 5).addLayer(new Road());

        boolean result = player.buildBridge(map, 5, 5, new ArrayList<>(), new SmallBridge());
        assertFalse(result);
    }

    @Test
    void testCannotBuildBridgeOnTileWithExistingRoad() {
        setWater(5, 5);
        map.getTile(5, 5).addLayer(new Road());
        map.getTile(4, 5).addLayer(new Road());

        boolean result = player.buildBridge(map, 5, 5, new ArrayList<>(), new SmallBridge());
        assertFalse(result);
    }

    @Test
    void testCannotBuildBridgeWithoutNeighborRoad() {
        setWater(5, 5);
        boolean result = player.buildBridge(map, 5, 5, new ArrayList<>(), new SmallBridge());
        assertFalse(result);
    }

    @Test
    void testCanBuildSmallBridgeNextToRoad() {
        setWater(5, 5);
        map.getTile(4, 5).addLayer(new Road());

        boolean result = player.buildBridge(map, 5, 5, new ArrayList<>(), new SmallBridge());
        assertTrue(result);
        assertTrue(map.getTile(5, 5).hasLayer(LayerType.ROAD));
    }

    @Test
    void testCannotBuildSmallBridgeNextToMediumBridge() {
        setWater(5, 5);
        setWater(6, 5);
        setWater(7, 5);

        // place a medium bridge at 6,5
        map.getTile(5, 5).addLayer(new Road()); // plain road as neighbor first
        MediumBridge mb = new MediumBridge();
        setWater(6, 5);
        setWater(6, 6);
        setWater(7, 5);
        setWater(7, 6);
        map.getTile(6, 5).addLayer(mb);

        // now try placing small bridge next to it
        setWater(5, 5);
        map.getTile(5, 5).buildable = false;

        boolean result = player.buildBridge(map, 5, 5, new ArrayList<>(), new SmallBridge());
        assertFalse(result);
    }

    @Test
    void testCanBuildSmallBridgeNextToSameTypeBridge() {
        setWater(5, 5);
        setWater(6, 5);
        map.getTile(4, 5).addLayer(new Road());

        // place first small bridge
        SmallBridge sb1 = new SmallBridge();
        map.getTile(5, 5).addLayer(sb1);

        // place second small bridge next to it
        map.getTile(4, 6).addLayer(new Road()); // ensure neighbor road exists too
        boolean result = player.buildBridge(map, 6, 5, new ArrayList<>(), new SmallBridge());
        assertTrue(result);
    }

    @Test
    void testSmallBridgeChainLimitReached() {
        // place 5 small bridges in a row, 6th should fail
        map.getTile(0, 5).addLayer(new Road());

        for (int i = 1; i <= 5; i++) {
            setWater(i, 5);
            map.getTile(i, 5).addLayer(new SmallBridge());
        }

        setWater(6, 5);
        boolean result = player.buildBridge(map, 6, 5, new ArrayList<>(), new SmallBridge());
        assertFalse(result);
    }

    @Test
    void testSmallBridgeChainLimitNotReachedAt4() {
        // 4 small bridges placed, 5th should still succeed
        map.getTile(0, 5).addLayer(new Road());

        for (int i = 1; i <= 4; i++) {
            setWater(i, 5);
            map.getTile(i, 5).addLayer(new SmallBridge());
        }

        setWater(5, 5);
        boolean result = player.buildBridge(map, 5, 5, new ArrayList<>(), new SmallBridge());
        assertTrue(result);
    }

    @Test
    void testCannotBuildBridgeWithInsufficientStock() {
        setWater(5, 5);
        map.getTile(4, 5).addLayer(new Road());
        player.stock = 0;

        boolean result = player.buildBridge(map, 5, 5, new ArrayList<>(), new SmallBridge());
        assertFalse(result);
    }

    @Test
    void testStockDeductedAfterBridgePlacement() {
        setWater(5, 5);
        map.getTile(4, 5).addLayer(new Road());
        int before = player.stock;
        SmallBridge sb = new SmallBridge();

        player.buildBridge(map, 5, 5, new ArrayList<>(), sb);

        assertEquals(before - sb.cost, player.stock);
    }

    @Test
    void testBridgeLayerIsCorrectType() {
        setWater(5, 5);
        map.getTile(4, 5).addLayer(new Road());

        player.buildBridge(map, 5, 5, new ArrayList<>(), new SmallBridge());

        TileLayer layer = map.getTile(5, 5).getLayer(LayerType.ROAD);
        assertNotNull(layer);
        assertInstanceOf(SmallBridge.class, layer);
    }

    @Test
    void testMediumBridgePlacesAllFourTiles() {
        setWater(5, 5); setWater(6, 5);
        setWater(5, 6); setWater(6, 6);
        map.getTile(4, 5).addLayer(new Road());

        boolean result = player.buildBridge(map, 5, 5, new ArrayList<>(), new MediumBridge());

        assertTrue(result);
        assertTrue(map.getTile(5, 5).hasLayer(LayerType.ROAD));
        assertTrue(map.getTile(6, 5).hasLayer(LayerType.ROAD));
        assertTrue(map.getTile(5, 6).hasLayer(LayerType.ROAD));
        assertTrue(map.getTile(6, 6).hasLayer(LayerType.ROAD));
    }

    @Test
    void testLargeBridgePlacesAllNineTiles() {
        for (int dx = 0; dx < 3; dx++)
            for (int dy = 0; dy < 3; dy++)
                setWater(5 + dx, 5 + dy);
        map.getTile(4, 5).addLayer(new Road());

        boolean result = player.buildBridge(map, 5, 5, new ArrayList<>(), new LargeBridge());

        assertTrue(result);
        for (int dx = 0; dx < 3; dx++)
            for (int dy = 0; dy < 3; dy++)
                assertTrue(map.getTile(5 + dx, 5 + dy).hasLayer(LayerType.ROAD));
    }

    @Test
    void testBridgeSpeedLimitIsCorrect_small() {
        setWater(5, 5);
        map.getTile(4, 5).addLayer(new Road());
        player.buildBridge(map, 5, 5, new ArrayList<>(), new SmallBridge());

        TileLayer layer = map.getTile(5, 5).getLayer(LayerType.ROAD);
        assertEquals(0.5f, ((Road) layer).speedLimit);
    }

    @Test
    void testBridgeSpeedLimitIsCorrect_large() {
        for (int dx = 0; dx < 3; dx++)
            for (int dy = 0; dy < 3; dy++)
                setWater(5 + dx, 5 + dy);
        map.getTile(4, 5).addLayer(new Road());
        player.buildBridge(map, 5, 5, new ArrayList<>(), new LargeBridge());

        TileLayer layer = map.getTile(5, 5).getLayer(LayerType.ROAD);
        assertEquals(2.0f, ((Road) layer).speedLimit);
    }

    private void setWater(int x, int y) {
        map.getTile(x, y).buildable = false;
    }
}
