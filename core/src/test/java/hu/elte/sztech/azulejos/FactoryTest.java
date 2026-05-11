package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.worldmap.facilities.Factory;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FactoryTest {

    @Test
    void testConstructorSetsDefaults() {
        Factory f = new Factory(1, 2, 3, 4);

        assertEquals(6, f.productionAmount);
        assertEquals(55, f.capacity);
        assertEquals(0, f.currentLoad);
    }

    @Test
    void testReceiveMaterialsNormal() {
        Factory f = new Factory(0, 0, 1, 1);
        f.receiveMaterials(10);

        assertEquals(10, f.currentLoad);
    }

    @Test
    void testReceiveMaterialsCapsAtCapacity() {
        Factory f = new Factory(0, 0, 1, 1);
        f.receiveMaterials(1000);

        assertEquals(55, f.currentLoad);
    }
}

