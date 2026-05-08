package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.core.Player;
import hu.elte.sztech.azulejos.worldmap.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class RoadTest {

//    @Test
//    void testCannotBuildRoadOnNullTile() {
//        Map map = new Map(10, 10);
//        Player player = new Player();
//
//        boolean result = player.buildRoad(map, -1, -1, new ArrayList<>());
//        assertFalse(result);
//    }
//
//    @Test
//    void testCannotBuildRoadOnExistingRoad() {
//        Map map = new Map(10, 10);
//        Player player = new Player();
//
//        Tile t = map.getTile(5, 5);
//        t.addLayer(new Road());
//
//        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>());
//        assertFalse(result);
//    }
//
//    @Test
//    void testCannotBuildRoadOnOccupiedNonForest() {
//        Map map = new Map(10, 10);
//        Player player = new Player();
//
//        Tile t = map.getTile(5, 5);
//        t.setOccupant(new City(5, 5, 1, 1)); // bármilyen nem-forest occupant
//
//        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>());
//        assertFalse(result);
//    }
//
//    @Test
//    void testCannotBuildRoadOnNonRemovableForest() {
//        Map map = new Map(10, 10);
//        Player player = new Player();
//
//        Forest f = new Forest(5, 5, 1, 1);
//        f.isRemovable = false;
//
//        Tile t = map.getTile(5, 5);
//        t.setOccupant(f);
//
//        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>());
//        assertFalse(result);
//    }
//
//    @Test
//    void testCannotBuildRoadWithoutNeighborRoad() {
//        Map map = new Map(10, 10);
//        Player player = new Player();
//
//        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>());
//        assertFalse(result);
//    }
//
//    @Test
//    void testCanBuildRoadNextToExistingRoad() {
//        Map map = new Map(10, 10);
//        Player player = new Player();
//
//        // existing road at (4,5)
//        map.getTile(4, 5).addLayer(new Road());
//
//        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>());
//
//        assertTrue(result);
//        assertTrue(map.getTile(5, 5).hasLayer(LayerType.ROAD));
//    }
//
//    @Test
//    void testForestIsRemovedWhenRemovable() {
//        Map map = new Map(10, 10);
//        Player player = new Player();
//
//        Forest f = new Forest(5, 5, 1, 1);
//        f.isRemovable = true;
//
//        Tile t = map.getTile(5, 5);
//        t.setOccupant(f);
//
//        // existing road next to it
//        map.getTile(4, 5).addLayer(new Road());
//
//        boolean result = player.buildRoad(map, 5, 5, new ArrayList<>());
//
//        assertTrue(result);
//        assertNull(map.getTile(5, 5).getOccupant());
//        assertTrue(map.getTile(5, 5).hasLayer(LayerType.ROAD));
//    }
}
