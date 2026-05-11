package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.worldmap.Sprite;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SpriteTest {

    @Test
    void testConstructorSetsFields() {
        Sprite s = new Sprite(10, 20, 30, 40);
        assertEquals(10, s.getX());
        assertEquals(20, s.getY());
        assertEquals(30, s.getWidth());
        assertEquals(40, s.getHeight());
    }

    @Test
    void testSettersModifyFields() {
        Sprite s = new Sprite(0, 0, 0, 0);

        s.setX(5);
        s.setY(6);
        s.setWidth(7);
        s.setHeight(8);

        assertEquals(5, s.getX());
        assertEquals(6, s.getY());
        assertEquals(7, s.getWidth());
        assertEquals(8, s.getHeight());
    }
}
