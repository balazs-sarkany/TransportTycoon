package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.core.TimeStat;
import hu.elte.sztech.azulejos.core.Timer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimerTest {

    private Timer timer;

    @BeforeEach
    void setup() {
        timer = new Timer();
    }

    @Test
    void testUpdatePausedDoesNothing() {
        timer.setStatus(TimeStat.PAUSED);
        timer.update(5f);
        assertEquals(0, timer.getTime());
    }

    @Test
    void testUpdateNormalSpeed() {
        timer.setStatus(TimeStat.NORMAL);
        timer.update(2f);
        assertEquals(2, timer.getTime());
    }

    @Test
    void testUpdateFast2x() {
        timer.setStatus(TimeStat.FAST_2X);
        timer.update(2f); // 2 * 2 = 4
        assertEquals(4, timer.getTime());
    }

    @Test
    void testUpdateFast4x() {
        timer.setStatus(TimeStat.FAST_4X);
        timer.update(2f); // 2 * 4 = 8
        assertEquals(8, timer.getTime());
    }

    @Test
    void testFormattedTimeZero() {
        assertEquals("00:00", timer.getFormattedTime());
    }

    @Test
    void testFormattedTimeUnderOneMinute() {
        timer.setStatus(TimeStat.NORMAL);
        timer.update(42f);
        assertEquals("00:42", timer.getFormattedTime());
    }

    @Test
    void testFormattedTimeExactlyOneMinute() {
        timer.setStatus(TimeStat.NORMAL);
        timer.update(60f);
        assertEquals("01:00", timer.getFormattedTime());
    }

    @Test
    void testFormattedTimeMultipleMinutes() {
        timer.setStatus(TimeStat.NORMAL);
        timer.update(125f); // 2:05
        assertEquals("02:05", timer.getFormattedTime());
    }

    @Test
    void testGetTimeCastsToLong() {
        timer.setStatus(TimeStat.NORMAL);
        timer.update(3.7f);
        assertEquals(3, timer.getTime());
    }

    @Test
    void testDefaultStatusIsPaused() {
        assertEquals(TimeStat.PAUSED, timer.getStatus());
    }

    @Test
    void testSetStatusChangesStatus() {
        timer.setStatus(TimeStat.FAST_4X);
        assertEquals(TimeStat.FAST_4X, timer.getStatus());
    }

    @Test
    void testResetClearsElapsedTime() {
        timer.setStatus(TimeStat.NORMAL);
        timer.update(10f);
        timer.reset();
        assertEquals(0, timer.getTime());
    }
}
