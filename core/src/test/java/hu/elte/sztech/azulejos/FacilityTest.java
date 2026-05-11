package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.core.TimeStat;
import hu.elte.sztech.azulejos.core.Timer;
import hu.elte.sztech.azulejos.worldmap.facilities.Facility;
import hu.elte.sztech.azulejos.worldmap.facilities.Factory;
import hu.elte.sztech.azulejos.worldmap.facilities.Farm;
import hu.elte.sztech.azulejos.worldmap.facilities.Mine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FacilityTest {

    private Facility facility;
    private Timer timer;

    @BeforeEach
    void setup() {
        facility = new Factory(0, 0, 1, 1); // Factory is simplest concrete Facility
        timer = new Timer();
    }

    @Test
    void testProduceDoesNothingWhenPaused() {
        timer.setStatus(TimeStat.PAUSED);
        facility.currentLoad = 0;

        facility.produce(1f, timer);

        assertEquals(0, facility.currentLoad);
    }

    @Test
    void testProduceNormalSpeed() {
        timer.setStatus(TimeStat.NORMAL);
        facility.productionInterval = 1f;
        facility.productionAmount = 5;

        facility.produce(1f, timer);

        assertEquals(5, facility.currentLoad);
    }

    @Test
    void testProduceFast2x() {
        timer.setStatus(TimeStat.FAST_2X);
        facility.productionInterval = 1f;
        facility.productionAmount = 5;

        facility.produce(0.5f, timer); // 0.5 * 2 = 1.0

        assertEquals(5, facility.currentLoad);
    }

    @Test
    void testProduceFast4x() {
        timer.setStatus(TimeStat.FAST_4X);
        facility.productionInterval = 1f;
        facility.productionAmount = 5;

        facility.produce(0.25f, timer); // 0.25 * 4 = 1.0

        assertEquals(5, facility.currentLoad);
    }

    @Test
    void testProductionDoesNotExceedCapacity() {
        facility.capacity = 10;
        facility.productionAmount = 6;
        facility.productionInterval = 1f;

        timer.setStatus(TimeStat.NORMAL);

        facility.produce(1f, timer); // +6
        facility.produce(1f, timer); // +6 → capped at 10

        assertEquals(10, facility.currentLoad);
    }

    @Test
    void testExtractMaterialsWhenEnoughAvailable() {
        facility.currentLoad = 20;
        int taken = facility.extractMaterials(5);

        assertEquals(5, taken);
        assertEquals(15, facility.currentLoad);
    }

    @Test
    void testExtractMaterialsWhenNotEnoughAvailable() {
        facility.currentLoad = 3;
        int taken = facility.extractMaterials(10);

        assertEquals(3, taken);
        assertEquals(0, facility.currentLoad);
    }

    @Test
    void testExtractMaterialsZeroWhenEmpty() {
        facility.currentLoad = 0;
        int taken = facility.extractMaterials(10);

        assertEquals(0, taken);
        assertEquals(0, facility.currentLoad);
    }

    @Test
    void testFarmConstructorSetsDefaults() {
        Farm f = new Farm(1, 2, 3, 4);

        assertEquals(4, f.productionAmount);
        assertEquals(60, f.capacity);
        assertEquals(1f, f.productionInterval);
    }

    @Test
    void testMineConstructorSetsDefaults() {
        Mine m = new Mine(1, 2, 3, 4);

        assertEquals(5, m.productionAmount);
        assertEquals(50, m.capacity);
        assertEquals(1f, m.productionInterval);
    }

}
