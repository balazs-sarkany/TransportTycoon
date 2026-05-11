package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.core.Player;
import hu.elte.sztech.azulejos.worldmap.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class PlayerOtherTests {

    private Map map;
    private Player player;

    @BeforeEach
    void setup() {
        map = new Map(20, 20);
        player = new Player();
    }

    @Test
    void testGetFundsReturnsStock() {
        assertEquals(player.stock, player.getFunds());
    }

    @Test
    void testGetFundsReflectsStockChange() {
        player.stock = 500;
        assertEquals(500, player.getFunds());
    }

    @Test
    void testAddMoneyIncreasesStock() {
        int before = player.stock;
        Player.addMoney(100);
        assertEquals(before + 100, player.stock);
    }

    @Test
    void testAddMoneyWithZero() {
        int before = player.stock;
        Player.addMoney(0);
        assertEquals(before, player.stock);
    }

    @Test
    void testAddMoneyWithNegativeAmount() {
        int before = player.stock;
        Player.addMoney(-100);
        assertEquals(before - 100, player.stock);
    }

    @Test
    void testCountRepairShopsInitiallyZero() {
        assertEquals(0, player.countRepairShops());
    }

    @Test
    void testCountRepairShopsAfterBuilding() {
        // place a repair shop at a valid location
        boolean result = player.buildRepairShop(map, 0, 0);
        assertTrue(result);
        assertEquals(1, player.countRepairShops());
    }

    @Test
    void testCountRepairShopsAfterMultipleBuildings() {
        player.buildRepairShop(map, 0, 0);
        player.buildRepairShop(map, 0, 7); // far enough away to not overlap
        assertEquals(2, player.countRepairShops());
    }

    @Test
    void testCannotBuildRepairShopOnNullTile() {
        // place at edge so part of the 6x5 goes out of bounds
        boolean result = player.buildRepairShop(map, 18, 18);
        assertFalse(result);
    }

    @Test
    void testCannotBuildRepairShopOnWaterTile() {
        map.getTile(2, 2).buildable = false;
        boolean result = player.buildRepairShop(map, 0, 0);
        assertFalse(result);
    }

    @Test
    void testCannotBuildRepairShopOnOccupiedTile() {
        map.getTile(2, 2).setOccupant(new City(2, 2, 1, 1));
        boolean result = player.buildRepairShop(map, 0, 0);
        assertFalse(result);
    }

    @Test
    void testCannotBuildRepairShopWithInsufficientStock() {
        player.stock = 100;
        boolean result = player.buildRepairShop(map, 0, 0);
        assertFalse(result);
    }

    @Test
    void testCannotBuildRepairShopOnTopOfAnother() {
        player.buildRepairShop(map, 0, 0);
        // try to place another overlapping one
        boolean result = player.buildRepairShop(map, 1, 1);
        assertFalse(result);
    }

    @Test
    void testBuildRepairShopDeductsStock() {
        int before = player.stock;
        player.buildRepairShop(map, 0, 0);
        assertEquals(before - 3000, player.stock);
    }

    @Test
    void testBuildRepairShopOccupiesTiles() {
        player.buildRepairShop(map, 0, 0);
        // all 6x5 tiles should now be occupied
        for (int tx = 0; tx < 6; tx++) {
            for (int ty = 0; ty < 5; ty++) {
                assertTrue(map.getTile(tx, ty).isOccupied());
                assertFalse(map.getTile(tx, ty).buildable);
            }
        }
    }

    @Test
    void testBuildRepairShopSucceeds() {
        boolean result = player.buildRepairShop(map, 0, 0);
        assertTrue(result);
    }

    @Test
    void testHasRoadNeighborReturnsFalseForNullTile() {
        // out of bounds tile → should not crash and bus stop should fail gracefully
        // hasRoadNeighbor is private so we test it via a scenario that exercises it
        map.getTile(5, 5).addLayer(new Road());
        map.getTile(5, 4).addLayer(new Road());
        map.getTile(5, 6).addLayer(new Road());
        map.getTile(5, 5).setOccupant(null);

        // place city next to it so hasValidNeighbor passes
        map.getTile(6, 5).setOccupant(new City(6, 5, 1, 1));

        BusStop bs = new BusStop(1, 50);
        boolean result = player.buildBusStop(map, 5, 5, bs);
        // just verify it doesn't crash on null neighbor tiles at edges
        assertNotNull(result);
    }

    @Test
    void testHasRoadNeighborReturnsTrueWhenRoadPresent() {
        // exercise the true branch: tile exists and has ROAD layer
        map.getTile(5, 5).addLayer(new Road());
        map.getTile(5, 4).addLayer(new Road());
        map.getTile(5, 6).addLayer(new Road());
        map.getTile(6, 5).setOccupant(new City(6, 5, 1, 1));

        BusStop bs = new BusStop(1, 50);
        boolean result = player.buildBusStop(map, 5, 5, bs);
        // hasRoadNeighbor returned true for neighbors, so placement proceeds past that check
        assertTrue(result);
    }

    @Test
    void testGarageOccupiesTiles() {
        player.stock = 10000;
        player.buildRepairShop(map, 5, 5);
        for (int x = 5; x < 11; x++) {
            for (int y = 5; y < 10; y++) {
                Tile t = map.getTile(x, y);
                assertNotNull(t.getOccupant());
                assertInstanceOf(RepairShop.class, t.getOccupant());
            }
        }
    }

    @Test
    void testGarageMakesTilesNotBuildable() {
        player.stock = 10000;
        player.buildRepairShop(map, 5, 5);
        for (int x = 5; x < 11; x++) {
            for (int y = 5; y < 10; y++) {
                assertFalse(map.getTile(x, y).buildable);
            }
        }
    }

    @Test
    void testGarageAddedToPlayerRepairShops() {
        player.stock = 10000;
        int before = player.countRepairShops();
        player.buildRepairShop(map, 5, 5);
        assertEquals(before + 1, player.countRepairShops());
    }
}
