package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.core.Player;
import hu.elte.sztech.azulejos.worldmap.*;
import hu.elte.sztech.azulejos.worldmap.facilities.Farm;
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
        player.stock = 50; // kevesebb mint 150

        BusStop bs = new BusStop(1, 150);

        // tegyünk le roadot, hogy ne ezen akadjon el
        map.getTile(5, 5).addLayer(new Road());

        boolean result = player.buildBusStop(map, 5, 5, bs);
        assertFalse(result);
    }

    @Test
    void testBusStopPlacedSuccessfully() {
        map.getTile(5, 5).addLayer(new Road());
        map.getTile(6, 5).setOccupant(new City(6, 5, 1, 1)); // valid neighbor

        BusStop bs = new BusStop(1, 150);

        boolean result = player.buildBusStop(map, 5, 5, bs);
        assertTrue(result);
    }

    @Test
    void testBusStopOccupiesTwoTiles() {
        map.getTile(5, 5).addLayer(new Road());
        map.getTile(6, 5).setOccupant(new City(6, 5, 1, 1)); // valid neighbor

        BusStop bs = new BusStop(1, 150);
        player.buildBusStop(map, 5, 5, bs);

        assertEquals(bs, map.getTile(5, 5).getOccupant());
        assertEquals(bs, map.getTile(5, 6).getOccupant());
    }

    @Test
    void testBusStopPositionIsSetCorrectly() {
        map.getTile(5, 5).addLayer(new Road());
        map.getTile(6, 5).setOccupant(new City(6, 5, 1, 1)); // valid neighbor

        BusStop bs = new BusStop(1, 150);
        player.buildBusStop(map, 5, 5, bs);

        assertEquals(5, bs.getX());
        assertEquals(5, bs.getY());
    }

    @Test
    void testCannotPlaceBusStopWithoutValidNeighbor() {
        map.getTile(5, 5).addLayer(new Road());
        // no City, Facility or Forest neighbor

        BusStop bs = new BusStop(1, 150);
        boolean result = player.buildBusStop(map, 5, 5, bs);
        assertFalse(result);
    }

    @Test
    void testCanPlaceBusStopNextToFacility() {
        map.getTile(5, 5).addLayer(new Road());
        map.getTile(6, 5).setOccupant(new Farm(6, 5, 1, 1));

        BusStop bs = new BusStop(1, 150);
        boolean result = player.buildBusStop(map, 5, 5, bs);
        assertTrue(result);
    }

    @Test
    void testCanPlaceBusStopNextToForest() {
        map.getTile(5, 5).addLayer(new Road());
        Forest f = new Forest(6, 5, 1, 1);
        map.getTile(6, 5).setOccupant(f);

        BusStop bs = new BusStop(1, 150);
        boolean result = player.buildBusStop(map, 5, 5, bs);
        assertTrue(result);
    }

    @Test
    void testStockDeductedAfterBusStopPlacement() {
        map.getTile(5, 5).addLayer(new Road());
        map.getTile(6, 5).setOccupant(new City(6, 5, 1, 1));
        int before = player.stock;

        player.buildBusStop(map, 5, 5, new BusStop(1, 150));

        assertEquals(before - 150, player.stock);
    }

    @Test
    void testBusStopAddedToPlayerList() {
        map.getTile(5, 5).addLayer(new Road());
        map.getTile(6, 5).setOccupant(new City(6, 5, 1, 1));

        BusStop bs = new BusStop(1, 150);
        player.buildBusStop(map, 5, 5, bs);

        assertTrue(player.busStops.contains(bs));
    }
}
