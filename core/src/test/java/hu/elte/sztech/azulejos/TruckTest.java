package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.vehicles.*;
import hu.elte.sztech.azulejos.worldmap.*;
import hu.elte.sztech.azulejos.worldmap.facilities.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import hu.elte.sztech.azulejos.core.GameEngine;
import hu.elte.sztech.azulejos.core.Player;
import hu.elte.sztech.azulejos.worldmap.Map;

import static org.junit.jupiter.api.Assertions.*;

public class TruckTest {

    private Material woodMaterial;
    private Farm farm;

    @BeforeEach
    void setup() {
        woodMaterial = new Material(Materials.WOOD, 5, null);
        farm = new Farm(0, 0, 1, 1);
    }

    @Test
    void testBigTruckDefaultValues() {
        BigTruck truck = new BigTruck(null, null, null);
        assertEquals(4f, truck.speed);
        assertEquals(30, truck.capacity);
        assertEquals(15, truck.maintenanceCost);
        assertEquals(2100, truck.price);
        assertEquals(8, truck.maxAge);
    }

    @Test
    void testBigTruckInitialLoadIsZero() {
        BigTruck truck = new BigTruck(null, null, null);
        assertEquals(0, truck.currentLoad);
    }

    @Test
    void testBigTruckPositionFromSprite() {
        BigTruck truck = new BigTruck(null, farm, null);
        assertEquals(0f, truck.gridX);
        assertEquals(0f, truck.gridY);
    }

    @Test
    void testBigTruckPositionWhenFromIsNull() {
        BigTruck truck = new BigTruck(null, null, null);
        assertEquals(0f, truck.gridX);
        assertEquals(0f, truck.gridY);
    }

    @Test
    void testBigTruckSetDestinationFactory() {
        BigTruck truck = new BigTruck(null, null, null);
        Factory factory = new Factory(5, 5, 1, 1);
        truck.setDestinationFactory(factory);
        assertEquals(factory, truck.b);
    }

    @Test
    void testBigTruckAgeStartsAtZero() {
        BigTruck truck = new BigTruck(null, null, null);
        assertEquals(0, truck.age);
    }

    @Test
    void testBigTruckNeedsRepairFalseInitially() {
        BigTruck truck = new BigTruck(null, null, null);
        assertFalse(truck.needsRepair);
    }

    @Test
    void testBigTruckInRepairFalseInitially() {
        BigTruck truck = new BigTruck(null, null, null);
        assertFalse(truck.inRepair);
    }

    @Test
    void testBigTruckPickupFromFacility() {
        farm.currentLoad = 20;
        BigTruck truck = new BigTruck(woodMaterial, farm, null);
        truck.onDestinationReached(); // not headingToFactory → pickup
        assertEquals(20, truck.currentLoad);
    }

    @Test
    void testBigTruckPickupDoesNotExceedCapacity() {
        farm.currentLoad = 100;
        BigTruck truck = new BigTruck(woodMaterial, farm, null);
        truck.onDestinationReached();
        assertTrue(truck.currentLoad <= truck.capacity);
    }

    @Test
    void testBigTruckPickupFromEmptyFacility() {
        farm.currentLoad = 0;
        BigTruck truck = new BigTruck(woodMaterial, farm, null);
        truck.onDestinationReached();
        assertEquals(0, truck.currentLoad);
    }

    @Test
    void testBigTruckPickupFromNullSource() {
        BigTruck truck = new BigTruck(woodMaterial, null, null);
        assertDoesNotThrow(() -> truck.onDestinationReached());
        assertEquals(0, truck.currentLoad);
    }

    @Test
    void testBigTruckPickupFromForest() {
        Forest forest = new Forest(0, 0, 1, 1);
        forest.currentLoad = 20;
        BigTruck truck = new BigTruck(woodMaterial, forest, null);
        truck.onDestinationReached();
        assertEquals(20, truck.currentLoad);
        assertEquals(0, forest.currentLoad);
    }

    @Test
    void testBigTruckPickupFromForestDoesNotExceedCapacity() {
        Forest forest = new Forest(0, 0, 1, 1);
        forest.currentLoad = 100;
        BigTruck truck = new BigTruck(woodMaterial, forest, null);
        truck.onDestinationReached();
        assertTrue(truck.currentLoad <= truck.capacity);
        assertEquals(100 - truck.currentLoad, forest.currentLoad);
    }

    @Test
    void testBigTruckPickupFromEmptyForest() {
        Forest forest = new Forest(0, 0, 1, 1);
        forest.currentLoad = 0;
        BigTruck truck = new BigTruck(woodMaterial, forest, null);
        truck.onDestinationReached();
        assertEquals(0, truck.currentLoad);
    }

    @Test
    void testBigTruckUnloadToFactory() {
        farm.currentLoad = 20;
        Factory factory = new Factory(5, 5, 1, 1);
        BigTruck truck = new BigTruck(woodMaterial, farm, factory);
        truck.onDestinationReached(); // pickup
        assertTrue(truck.currentLoad > 0);
        truck.onDestinationReached(); // unload
        assertEquals(0, truck.currentLoad);
    }

    @Test
    void testBigTruckUnloadWithNoFactory() {
        farm.currentLoad = 10;
        BigTruck truck = new BigTruck(woodMaterial, farm, null);
        truck.onDestinationReached(); // pickup
        assertDoesNotThrow(() -> truck.onDestinationReached()); // unload with null factory
    }

    @Test
    void testBigTruckAgeIncreasesAfterUnload() {
        farm.currentLoad = 10;
        Factory factory = new Factory(5, 5, 1, 1);
        BigTruck truck = new BigTruck(woodMaterial, farm, factory);
        truck.onDestinationReached(); // pickup
        truck.onDestinationReached(); // unload → age++
        assertEquals(1, truck.age);
    }

    @Test
    void testBigTruckNeedsRepairAfterMaxAge() {
        farm.currentLoad = 10;
        Factory factory = new Factory(5, 5, 1, 1);
        BigTruck truck = new BigTruck(woodMaterial, farm, factory);
        truck.age = truck.maxAge - 1;

        // prevent NullPointerException in goToNearestRepairShop
        GameEngine.player = new Player();
        GameEngine.currentMap = new Map(20, 20);

        truck.onDestinationReached(); // pickup
        truck.onDestinationReached(); // unload → age = maxAge → needsRepair = true
        assertTrue(truck.needsRepair);
    }

    @Test
    void testBigTruckDoesNothingWhenInRepair() {
        BigTruck truck = new BigTruck(woodMaterial, farm, null);
        truck.inRepair = true;
        truck.currentLoad = 5;
        truck.onDestinationReached();
        assertEquals(5, truck.currentLoad);
    }

    @Test
    void testSmallTruckDefaultValues() {
        SmallTruck truck = new SmallTruck(null, null, null);
        assertEquals(7f, truck.speed);
        assertEquals(15, truck.capacity);
        assertEquals(8, truck.maintenanceCost);
        assertEquals(1700, truck.price);
        assertEquals(10, truck.maxAge);
    }

    @Test
    void testSmallTruckInitialLoadIsZero() {
        SmallTruck truck = new SmallTruck(null, null, null);
        assertEquals(0, truck.currentLoad);
    }

    @Test
    void testSmallTruckPositionFromFacility() {
        SmallTruck truck = new SmallTruck(null, farm, null);
        assertEquals(0f, truck.gridX);
        assertEquals(0f, truck.gridY);
    }

    @Test
    void testSmallTruckPositionWhenFromIsNull() {
        SmallTruck truck = new SmallTruck(null, null, null);
        assertEquals(0f, truck.gridX);
        assertEquals(0f, truck.gridY);
    }

    @Test
    void testSmallTruckAgeStartsAtZero() {
        SmallTruck truck = new SmallTruck(null, null, null);
        assertEquals(0, truck.age);
    }

    @Test
    void testSmallTruckNeedsRepairFalseInitially() {
        SmallTruck truck = new SmallTruck(null, null, null);
        assertFalse(truck.needsRepair);
    }

    @Test
    void testSmallTruckPickupFromFacility() {
        farm.currentLoad = 10;
        SmallTruck truck = new SmallTruck(woodMaterial, farm, null);
        truck.onDestinationReached();
        assertEquals(10, truck.currentLoad);
    }

    @Test
    void testSmallTruckPickupDoesNotExceedCapacity() {
        farm.currentLoad = 100;
        SmallTruck truck = new SmallTruck(woodMaterial, farm, null);
        truck.onDestinationReached();
        assertTrue(truck.currentLoad <= truck.capacity);
    }

    @Test
    void testSmallTruckPickupFromEmptyFacility() {
        farm.currentLoad = 0;
        SmallTruck truck = new SmallTruck(woodMaterial, farm, null);
        truck.onDestinationReached();
        assertEquals(0, truck.currentLoad);
    }

    @Test
    void testSmallTruckPickupFromNullFacility() {
        SmallTruck truck = new SmallTruck(woodMaterial, null, null);
        assertDoesNotThrow(() -> truck.onDestinationReached());
        assertEquals(0, truck.currentLoad);
    }

    @Test
    void testSmallTruckUnloadClearsLoad() {
        farm.currentLoad = 10;
        SmallTruck truck = new SmallTruck(woodMaterial, farm, null);
        truck.onDestinationReached(); // pickup
        truck.onDestinationReached(); // unload
        assertEquals(0, truck.currentLoad);
    }

    @Test
    void testSmallTruckUnloadAddsMoneyToPlayer() {
        farm.currentLoad = 10;
        SmallTruck truck = new SmallTruck(woodMaterial, farm, null);
        truck.onDestinationReached(); // pickup
        int stockBefore = hu.elte.sztech.azulejos.core.Player.stock;
        truck.onDestinationReached(); // unload → addMoney
        assertTrue(hu.elte.sztech.azulejos.core.Player.stock >= stockBefore);
    }

    @Test
    void testSmallTruckUnloadRevenueCalculation() {
        farm.currentLoad = 10;
        // material value = 5, truck picks up 10 → revenue = 50
        SmallTruck truck = new SmallTruck(woodMaterial, farm, null);
        truck.onDestinationReached(); // pickup → currentLoad = 10
        int stockBefore = hu.elte.sztech.azulejos.core.Player.stock;
        truck.onDestinationReached(); // unload → revenue = 10 * 5 = 50
        assertEquals(stockBefore + 50, hu.elte.sztech.azulejos.core.Player.stock);
    }

    @Test
    void testSmallTruckAgeIncreasesAfterUnload() {
        farm.currentLoad = 10;
        SmallTruck truck = new SmallTruck(woodMaterial, farm, null);
        truck.onDestinationReached(); // pickup
        truck.onDestinationReached(); // unload → age++
        assertEquals(1, truck.age);
    }

    @Test
    void testSmallTruckNeedsRepairAfterMaxAge() {
        farm.currentLoad = 10;
        SmallTruck truck = new SmallTruck(woodMaterial, farm, null);
        truck.age = truck.maxAge - 1;

        // prevent NullPointerException in goToNearestRepairShop
        GameEngine.player = new Player();
        GameEngine.currentMap = new Map(20, 20);

        truck.onDestinationReached(); // pickup
        truck.onDestinationReached(); // unload → age = maxAge → needsRepair = true
        assertTrue(truck.needsRepair);
    }

    @Test
    void testSmallTruckDoesNothingWhenInRepair() {
        SmallTruck truck = new SmallTruck(woodMaterial, farm, null);
        truck.inRepair = true;
        truck.currentLoad = 5;
        truck.onDestinationReached();
        assertEquals(5, truck.currentLoad);
    }

    @Test
    void testSellPriceAtAgeZero() {
        BigTruck truck = new BigTruck(null, null, null);
        // ratio = max(0.10, 0.60 - 0*0.05) = 0.60
        int expected = Math.max(1, Math.round(2100 * 0.60f));
        assertEquals(expected, truck.getSellPrice());
    }

    @Test
    void testSellPriceDecreasesWithAge() {
        BigTruck truck = new BigTruck(null, null, null);
        int priceAtZero = truck.getSellPrice();
        truck.age = 5;
        int priceAtFive = truck.getSellPrice();
        assertTrue(priceAtFive < priceAtZero);
    }

    @Test
    void testSellPriceNeverBelowMinimum() {
        BigTruck truck = new BigTruck(null, null, null);
        truck.age = 100; // very old
        assertTrue(truck.getSellPrice() >= 1);
    }

    @Test
    void testSellPriceFloorAt10Percent() {
        BigTruck truck = new BigTruck(null, null, null);
        truck.age = 100;
        // ratio = max(0.10, 0.60 - 100*0.05) → clamped to 0.10
        int expected = Math.max(1, Math.round(2100 * 0.10f));
        assertEquals(expected, truck.getSellPrice());
    }

    @Test
    void testSmallTruckSellPrice() {
        SmallTruck truck = new SmallTruck(null, null, null);
        int expected = Math.max(1, Math.round(1700 * 0.60f));
        assertEquals(expected, truck.getSellPrice());
    }
}
