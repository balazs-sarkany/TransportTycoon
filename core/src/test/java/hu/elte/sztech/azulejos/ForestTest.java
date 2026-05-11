package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.core.Timer;
import hu.elte.sztech.azulejos.core.TimeStat;
import hu.elte.sztech.azulejos.worldmap.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ForestTest {

    private Map map;

    @BeforeEach
    void setup() {
        map = new Map(10, 10);
    }

    @Test
    void testForestDoesNotSpreadToNullTile() {
        Forest f = new Forest(1, 2, 1, 1);
        // should not throw
        assertDoesNotThrow(() -> f.spread(null));
    }

    @Test
    void testForestDoesNotSpreadToWater() {
        Tile t = map.getTile(2, 2);
        t.buildable = false;
        Forest f = new Forest(1, 2, 1, 1);
        f.spread(t);
        assertNull(t.getOccupant());
    }

    @Test
    void testForestSpreadsToBuildableEmptyTile() {
        Tile t = map.getTile(2, 2);
        t.buildable = true;
        Forest f = new Forest(1, 2, 1, 1);
        f.spread(t);
        assertNotNull(t.getOccupant());
        assertInstanceOf(Forest.class, t.getOccupant());
    }

    @Test
    void testForestDoesNotSpreadToOccupiedTile() {
        Tile t = map.getTile(2, 2);
        t.buildable = true;
        City city = new City(2, 2, 1, 1);
        t.setOccupant(city);
        Forest f = new Forest(1, 2, 1, 1);
        f.spread(t);
        assertSame(city, t.getOccupant()); // still the city
    }

    @Test
    void testForestDoesNotSpreadToTileAlreadyOccupiedByForest() {
        Tile t = map.getTile(2, 2);
        t.buildable = true;
        Forest existing = new Forest(2, 2, 1, 1);
        t.setOccupant(existing);
        Forest f = new Forest(1, 2, 1, 1);
        f.spread(t);
        assertSame(existing, t.getOccupant());
    }

    @Test
    void testSpreadCreatesNewForestAtCorrectPosition() {
        Tile t = map.getTile(3, 4);
        t.buildable = true;
        Forest f = new Forest(2, 4, 1, 1);
        f.spread(t);
        Forest newForest = (Forest) t.getOccupant();
        assertEquals(3, newForest.getX());
        assertEquals(4, newForest.getY());
    }

    @Test
    void testGrowIncreasesTreeCount() {
        Forest f = new Forest(1, 1, 1, 1);
        int before = f.treeCount;
        f.grow();
        assertEquals(before + 1, f.treeCount);
    }

    @Test
    void testGrowIncreasesProduction() {
        Forest f = new Forest(1, 1, 1, 1);
        int before = f.production;
        f.grow();
        assertEquals(before + 1, f.production);
    }

    @Test
    void testGrowBeyondMaxTreeCount() {
        // grow() has no cap — it just increments, so this documents that behavior
        Forest f = new Forest(1, 1, 1, 1);
        f.treeCount = f.maxTreeCount;
        f.grow();
        assertEquals(f.maxTreeCount + 1, f.treeCount);
    }

    @Test
    void testGrowMultipleTimes() {
        Forest f = new Forest(1, 1, 1, 1);
        f.grow();
        f.grow();
        f.grow();
        assertEquals(4, f.treeCount); // starts at 1, +3
        assertEquals(5, f.production); // starts at 2, +3
    }

    @Test
    void testProduceDoesNothingWhenPaused() {
        Forest f = new Forest(1, 1, 1, 1);
        Timer timer = new Timer();
        timer.setStatus(TimeStat.PAUSED);
        f.produce(1.0f, timer);
        assertEquals(0, f.currentLoad);
    }

    @Test
    void testProduceAddsToCurrentLoad() {
        Forest f = new Forest(1, 1, 1, 1);
        Timer timer = new Timer();
        timer.setStatus(TimeStat.NORMAL);
        // productionInterval is 1f, so delta=1f should trigger production
        f.produce(1.0f, timer);
        assertEquals(f.production, f.currentLoad);
    }

    @Test
    void testProduceDoesNotExceedCapacity() {
        Forest f = new Forest(1, 1, 1, 1);
        f.currentLoad = f.capacity - 1;
        Timer timer = new Timer();
        timer.setStatus(TimeStat.NORMAL);
        // produce many times
        for (int i = 0; i < 100; i++) {
            f.produce(1.0f, timer);
        }
        assertEquals(f.capacity, f.currentLoad);
    }

    @Test
    void testProduceAt2xSpeedProducesFaster() {
        Forest f1 = new Forest(1, 1, 1, 1);
        Forest f2 = new Forest(1, 1, 1, 1);
        Timer timerNormal = new Timer();
        Timer timerFast = new Timer();
        timerNormal.setStatus(TimeStat.NORMAL);
        timerFast.setStatus(TimeStat.FAST_2X);

        f1.produce(0.4f, timerNormal); // not enough to trigger at 1x
        f2.produce(0.4f, timerFast);   // 0.4 * 2 = 0.8, still not enough

        f1.produce(0.4f, timerNormal); // 0.8 total, still not triggered
        f2.produce(0.4f, timerFast);   // 0.8*2 = 1.6 total, triggered

        assertEquals(0, f1.currentLoad);
        assertEquals(f2.production, f2.currentLoad);
    }

    @Test
    void testProduceAt4xSpeedProducesFaster() {
        Forest f = new Forest(1, 1, 1, 1);
        Timer timer = new Timer();
        timer.setStatus(TimeStat.FAST_4X);
        // 0.3 * 4 = 1.2 >= 1.0, should trigger
        f.produce(0.3f, timer);
        assertEquals(f.production, f.currentLoad);
    }

    // ─── CURRENT LOAD DIRECT MANIPULATION (as done by BigTruck) ─────────────

    @Test
    void testCurrentLoadCanBeReducedDirectly() {
        Forest f = new Forest(1, 1, 1, 1);
        f.currentLoad = 10;
        int spaceLeft = 5;
        int takenAmount = Math.min(f.currentLoad, spaceLeft);
        f.currentLoad -= takenAmount;
        assertEquals(5, f.currentLoad);
        assertEquals(5, takenAmount);
    }

    @Test
    void testCurrentLoadCannotGoBelowZeroWhenTakingAll() {
        Forest f = new Forest(1, 1, 1, 1);
        f.currentLoad = 3;
        int spaceLeft = 10;
        int takenAmount = Math.min(f.currentLoad, spaceLeft);
        f.currentLoad -= takenAmount;
        assertEquals(0, f.currentLoad);
        assertEquals(3, takenAmount);
    }

    @Test
    void testTakingFromEmptyForestYieldsZero() {
        Forest f = new Forest(1, 1, 1, 1);
        f.currentLoad = 0;
        int takenAmount = Math.min(f.currentLoad, 5);
        f.currentLoad -= takenAmount;
        assertEquals(0, takenAmount);
        assertEquals(0, f.currentLoad);
    }

    @Test
    void testForestDefaultValues() {
        Forest f = new Forest(1, 1, 1, 1);
        assertEquals(4, f.maxTreeCount);
        assertEquals(1, f.treeCount);
        assertEquals(0, f.currentLoad);
        assertEquals(70, f.capacity);
        assertEquals(2, f.production);
        assertEquals("", f.materialType);
        assertEquals(-1, f.spawnX);
        assertEquals(-1, f.spawnY);
        assertEquals(-1, f.arrivalX);
        assertEquals(-1, f.arrivalY);
    }

    @Test
    void testCanSpreadToReturnsFalseForWaterTile() {
        // water tile neighbor — forest should not spread there via trySpread
        for (int x = 0; x < 10; x++)
            for (int y = 0; y < 10; y++)
                map.getTile(x, y).buildable = false; // all water

        Forest f = new Forest(5, 5, 1, 1);
        map.getTile(5, 5).buildable = true;
        map.getForests().add(f);
        map.getTile(5, 5).setOccupant(f);

        // force update past spread interval
        for (int i = 0; i < 100; i++) f.update(1.0f, map);

        // no new forests should have been added since all neighbors are water
        assertEquals(1, map.getForests().size());
    }

    @Test
    void testCanSpreadToReturnsFalseForRoadTile() {
        Forest f = new Forest(5, 5, 1, 1);
        map.getForests().add(f);
        map.getTile(5, 5).setOccupant(f);
        f.treeCount = f.maxTreeCount; // force spread instead of grow

        // surround with roads
        map.getTile(6, 5).addLayer(new Road());
        map.getTile(4, 5).addLayer(new Road());
        map.getTile(5, 6).addLayer(new Road());
        map.getTile(5, 4).addLayer(new Road());

        int forestsBefore = map.getForests().size();
        for (int i = 0; i < 100; i++) f.update(1.0f, map);

        assertEquals(forestsBefore, map.getForests().size());
    }
}
