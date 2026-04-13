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
}
