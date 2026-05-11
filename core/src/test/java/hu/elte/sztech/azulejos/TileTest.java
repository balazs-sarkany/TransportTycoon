package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.worldmap.*;
import org.junit.jupiter.api.Test;

import java.awt.*;

import static org.junit.jupiter.api.Assertions.*;

public class TileTest {

    // Dummy layer for testing TileLayer
    static class DummyLayer extends TileLayer {
        DummyLayer(LayerType type) {
            this.layerType = type;
        }

        @Override
        public void draw(Graphics g) {
            // no-op
        }
    }

    @Test
    void testTileConstructorInitializesFields() {
        Tile t = new Tile(5, 7, 16, 16);

        assertEquals(5, t.getX());
        assertEquals(7, t.getY());
        assertEquals(16, t.getWidth());
        assertEquals(16, t.getHeight());

        assertFalse(t.isOccupied());
        assertNull(t.getOccupant());
        assertFalse(t.hasLayer(LayerType.ROAD));
    }

    @Test
    void testAddLayerAddsNewLayer() {
        Tile t = new Tile(0, 0, 1, 1);
        Road r = new Road();

        t.addLayer(r);

        assertTrue(t.hasLayer(LayerType.ROAD));
        assertEquals(r, t.getLayer(LayerType.ROAD));
    }

    @Test
    void testAddLayerDoesNotAddNull() {
        Tile t = new Tile(0, 0, 1, 1);

        t.addLayer(null);

        assertFalse(t.hasLayer(LayerType.ROAD));
    }

    @Test
    void testAddLayerDoesNotAddDuplicateLayerType() {
        Tile t = new Tile(0, 0, 1, 1);
        Road r1 = new Road();
        Road r2 = new Road();

        t.addLayer(r1);
        t.addLayer(r2); // same layerType → ignored

        assertTrue(t.hasLayer(LayerType.ROAD));
        assertEquals(r1, t.getLayer(LayerType.ROAD));
    }

    @Test
    void testAddLayerAllowsDifferentLayerTypes() {
        Tile t = new Tile(0, 0, 1, 1);

        t.addLayer(new Road());
        t.addLayer(new SmallBridge()); // different type

        assertTrue(t.hasLayer(LayerType.ROAD));
    }

    @Test
    void testGetLayerReturnsNullIfNotPresent() {
        Tile t = new Tile(0, 0, 1, 1);
        assertNull(t.getLayer(LayerType.BRIDGE));
    }

    @Test
    void testHasLayerWorksCorrectly() {
        Tile t = new Tile(0, 0, 1, 1);
        assertFalse(t.hasLayer(LayerType.ROAD));

        t.addLayer(new Road());
        assertTrue(t.hasLayer(LayerType.ROAD));
    }

    @Test
    void testOccupantInitiallyNull() {
        Tile t = new Tile(0, 0, 1, 1);
        assertFalse(t.isOccupied());
        assertNull(t.getOccupant());
    }

    @Test
    void testSetOccupant() {
        Tile t = new Tile(0, 0, 1, 1);
        Sprite s = new Sprite(1, 2, 3, 4);

        t.setOccupant(s);

        assertTrue(t.isOccupied());
        assertEquals(s, t.getOccupant());
    }

    @Test
    void testSetOccupantCanSetBackToNull() {
        Tile t = new Tile(0, 0, 1, 1);
        Sprite s = new Sprite(1, 2, 3, 4);

        t.setOccupant(s);
        t.setOccupant(null);

        assertFalse(t.isOccupied());
        assertNull(t.getOccupant());
    }

    @Test
    void testGetSpeedMultiplierReturns1IfNoRoad() {
        Tile t = new Tile(0, 0, 1, 1);
        assertEquals(1.0f, t.getSpeedMultiplier());
    }

    @Test
    void testGetSpeedMultiplierReturnsRoadSpeedLimit() {
        Tile t = new Tile(0, 0, 1, 1);
        Road r = new Road();
        r.speedLimit = 0.5f;

        t.addLayer(r);

        assertEquals(0.5f, t.getSpeedMultiplier());
    }

    @Test
    void testGetSpeedMultiplierIgnoresNonRoadLayers() {
        Tile t = new Tile(0, 0, 1, 1);
        t.addLayer(new SmallBridge()); // not a Road

        assertNotEquals(1.0f, t.getSpeedMultiplier());
        assertEquals(0.5f, t.getSpeedMultiplier());
    }

    @Test
    void testTileLayerGetLayerType() {
        DummyLayer layer = new DummyLayer(LayerType.ROAD);
        assertEquals(LayerType.ROAD, layer.getLayerType());
    }

    @Test
    void testTileLayerDrawDoesNotThrow() {
        DummyLayer layer = new DummyLayer(LayerType.ROAD);

        assertDoesNotThrow(() -> layer.draw(null));
    }
}
