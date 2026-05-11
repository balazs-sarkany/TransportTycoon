package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.core.Player;
import hu.elte.sztech.azulejos.worldmap.City;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CityTest {

    private City city;
    private Player player;

    @BeforeEach
    void setup() {
        city = new City(10, 20, 3, 4);
    }

    @Test
    void testConstructorSetsSpriteFields() {
        assertEquals(10, city.getX());
        assertEquals(20, city.getY());
        assertEquals(3, city.getWidth());
        assertEquals(4, city.getHeight());
    }

    @Test
    void testDefaultSpawnValues() {
        assertEquals(-1, city.spawnX);
        assertEquals(-1, city.spawnY);
        assertEquals(1, city.spawnDirX);
        assertEquals(0, city.spawnDirY);
    }

    @Test
    void testDefaultArrivalValues() {
        assertEquals(-1, city.arrivalX);
        assertEquals(-1, city.arrivalY);
    }

    @Test
    void testDefaultResourceValues() {
        assertEquals(0, city.productionValue);
        assertEquals(0, city.paperStock);
        assertEquals(0, city.vehiclePartsStock);
        assertNull(city.passengers);
    }

    @Test
    void testSpriteSettersWork() {
        city.setX(5);
        city.setY(6);
        city.setWidth(7);
        city.setHeight(8);

        assertEquals(5, city.getX());
        assertEquals(6, city.getY());
        assertEquals(7, city.getWidth());
        assertEquals(8, city.getHeight());
    }

    @Test
    void testPayAddsMoneyToPlayer() {
        player = new Player();
        player.stock = 0;

        // invoke pay() indirectly using reflection
        try {
            var method = City.class.getDeclaredMethod("pay", int.class);
            method.setAccessible(true);
            method.invoke(city, 100);
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }

        assertEquals(100, player.getFunds());
    }
}

