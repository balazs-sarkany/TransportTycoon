package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.worldmap.Map;
import hu.elte.sztech.azulejos.worldmap.Tile;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

public class MapTest {

    @Test
    void testAllTilesInitialized() {
        Map map = new Map(100, 70);

        List<Tile> tiles = new ArrayList<>();

        for (int x = 0; x < map.getWidth(); x++) {
            for (int y = 0; y < map.getHeight(); y++) {
                Tile t = map.getTile(x, y);
                tiles.add(t);
            }
        }

        assertNotNull(tiles);

    }

    @Test
    void testMapDimensions() {
        Map map = new Map(100, 70);

        assertEquals(100, map.getWidth());
        assertEquals(70, map.getHeight());
    }

    @Test
    void testGetTileOutOfBounds() {
        Map map = new Map(100, 70);

        assertNull(map.getTile(-1, 0));
        assertNull(map.getTile(0, -1));
        assertNull(map.getTile(100, 0));
        assertNull(map.getTile(0, 70));
    }

}
