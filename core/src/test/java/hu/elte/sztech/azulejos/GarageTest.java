package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.core.Player;
import hu.elte.sztech.azulejos.worldmap.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class GarageTest {

    private Map map;
    private Player player;

    @BeforeEach
    void setup() {
        map = new Map(20, 20);
        player = new Player();
    }

    @Test
    void testCannotBuildGarageIfTileNull() {
        boolean result = player.buildRepairShop(map, -1, -1);
        assertFalse(result);
    }

    @Test
    void testCannotBuildGarageIfTileNotBuildable() {
        // a 6×5 terület egyik tile-ja nem buildable
        map.getTile(5, 5).buildable = false;

        boolean result = player.buildRepairShop(map, 5, 5);
        assertFalse(result);
    }

    @Test
    void testCannotBuildGarageIfTileOccupied() {
        Tile t = map.getTile(5, 5);
        t.setOccupant(new City(5, 5, 1, 1));

        boolean result = player.buildRepairShop(map, 5, 5);
        assertFalse(result);
    }

    @Test
    void testCannotBuildGarageIfNotEnoughFunds() {
        Player.stock = 100; // kevesebb mint 3000

        boolean result = player.buildRepairShop(map, 5, 5);
        assertFalse(result);
    }

    @Test
    void testGaragePlacedSuccessfully() {
        Player.stock = 10000;

        boolean result = player.buildRepairShop(map, 5, 5);

        assertTrue(result);
    }

    @Test
    void testGarageOccupiesTiles() {
        Player.stock = 10000;

        player.buildRepairShop(map, 5, 5);

        for (int x = 5; x < 11; x++) {
            for (int y = 5; y < 10; y++) {
                Tile t = map.getTile(x, y);
                assertNotNull(t.getOccupant());
                assertTrue(t.getOccupant() instanceof RepairShop);
            }
        }
    }

    @Test
    void testGarageMakesTilesNotBuildable() {
        Player.stock = 10000;

        player.buildRepairShop(map, 5, 5);

        for (int x = 5; x < 11; x++) {
            for (int y = 5; y < 10; y++) {
                assertFalse(map.getTile(x, y).buildable);
            }
        }
    }

    @Test
    void testGarageAddedToPlayerRepairShops() {
        Player.stock = 10000;

        int before = player.countRepairShops();
        player.buildRepairShop(map, 5, 5);
        int after = player.countRepairShops();

        assertEquals(before + 1, after);
    }
}
