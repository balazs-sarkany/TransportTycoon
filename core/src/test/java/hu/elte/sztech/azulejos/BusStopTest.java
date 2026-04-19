package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.core.Player;
import hu.elte.sztech.azulejos.worldmap.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BusStopTest {

    private Map map;
    private Player player;

    @BeforeEach
    void setup() {
        map = new Map(20, 20);
        player = new Player();
    }

    @Test
    void testCannotPlaceBusStopIfTileNull() {
        BusStop bs = new BusStop(1, 150);
        boolean result = player.buildBusStop(map, -1, -1, bs);
        assertFalse(result);
    }

    @Test
    void testCannotPlaceBusStopIfNoRoad() {
        BusStop bs = new BusStop(1, 150);

        Tile t = map.getTile(5, 5);
        t.buildable = true; // de nincs ROAD layer

        boolean result = player.buildBusStop(map, 5, 5, bs);
        assertFalse(result);
    }

    @Test
    void testCannotPlaceBusStopIfAlreadyBusStopThere() {
        BusStop existing = new BusStop(1, 150);
        map.getTile(5, 5).setOccupant(existing);

        BusStop bs = new BusStop(2, 150);

        boolean result = player.buildBusStop(map, 5, 5, bs);
        assertFalse(result);
    }

    @Test
    void testCannotPlaceBusStopIfNotEnoughFunds() {
        Player.stock = 50; // kevesebb mint 150

        BusStop bs = new BusStop(1, 150);

        // tegyünk le roadot, hogy ne ezen akadjon el
        map.getTile(5, 5).addLayer(new Road());

        boolean result = player.buildBusStop(map, 5, 5, bs);
        assertFalse(result);
    }

    @Test
    void testBusStopPlacedSuccessfully() {
        Player.stock = 1000;

        map.getTile(5, 5).addLayer(new Road());

        BusStop bs = new BusStop(1, 150);

        boolean result = player.buildBusStop(map, 5, 5, bs);
        assertTrue(result);
    }

    @Test
    void testBusStopOccupiesTwoTiles() {
        Player.stock = 1000;

        map.getTile(5, 5).addLayer(new Road());

        BusStop bs = new BusStop(1, 150);

        player.buildBusStop(map, 5, 5, bs);

        Tile base = map.getTile(5, 5);
        Tile above = map.getTile(5, 6);

        assertEquals(bs, base.getOccupant());
        assertEquals(bs, above.getOccupant());
    }

    @Test
    void testBusStopPositionIsSetCorrectly() {
        Player.stock = 1000;

        map.getTile(5, 5).addLayer(new Road());

        BusStop bs = new BusStop(1, 150);

        player.buildBusStop(map, 5, 5, bs);

        assertEquals(5, bs.getX());
        assertEquals(5, bs.getY());
    }
}
