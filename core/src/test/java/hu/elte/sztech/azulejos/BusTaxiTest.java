package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.core.GameEngine;
import hu.elte.sztech.azulejos.core.Player;
import hu.elte.sztech.azulejos.vehicles.*;
import hu.elte.sztech.azulejos.worldmap.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BusTaxiTest {

    private Map map;
    private BusStop stop1;
    private BusStop stop2;

    @BeforeEach
    void setup() {
        map = new Map(20, 20);
        GameEngine.currentMap = map;
        GameEngine.player = new Player();

        // set up two road tiles for stops
        map.getTile(2, 2).addLayer(new Road());
        map.getTile(5, 2).addLayer(new Road());

        stop1 = new BusStop(1, 150);
        stop1.setPosition(2, 2);

        stop2 = new BusStop(2, 150);
        stop2.setPosition(5, 2);
    }

    @AfterEach
    void teardown() {
        GameEngine.currentMap = null;
        GameEngine.player = null;
    }

    // ─── BUS DEFAULT VALUES ──────────────────────────────────────────────────

    @Test
    void testBusDefaultValues() {
        Bus bus = new Bus(0, 0);
        assertEquals(5.5f, bus.speed);
        assertEquals(40, bus.capacity);
        assertEquals(10, bus.maintenanceCost);
        assertEquals(1900, bus.price);
        assertEquals(12, bus.maxAge);
    }

    @Test
    void testBusInitialPassengersEmpty() {
        Bus bus = new Bus(0, 0);
        assertNotNull(bus.passengers);
        assertEquals(0, bus.passengers.size());
    }

    @Test
    void testBusInitialStopsEmpty() {
        Bus bus = new Bus(0, 0);
        assertNotNull(bus.stops);
        assertEquals(0, bus.stops.size());
    }

    @Test
    void testBusAgeStartsAtZero() {
        Bus bus = new Bus(0, 0);
        assertEquals(0, bus.age);
    }

    @Test
    void testBusNeedsRepairFalseInitially() {
        Bus bus = new Bus(0, 0);
        assertFalse(bus.needsRepair);
    }

    // ─── BUS ONBOARDING ─────────────────────────────────────────────────────

    @Test
    void testBusOnBoardingWithNoStops() {
        Bus bus = new Bus(0, 0);
        assertDoesNotThrow(() -> bus.onBoarding());
        assertEquals(0, bus.passengers.size());
    }

    @Test
    void testBusOnBoardingPicksUpWaitingPassengers() {
        Bus bus = new Bus(2, 2);
        bus.stops.add(stop1);
        bus.stops.add(stop2);

        stop1.getWaitingPassengers().add(new Passenger(stop1, stop2));
        stop1.getWaitingPassengers().add(new Passenger(stop1, stop2));

        bus.onBoarding();

        assertEquals(2, bus.passengers.size());
        assertEquals(0, stop1.getWaitingPassengers().size());
    }

    @Test
    void testBusOnBoardingDoesNotExceedCapacity() {
        Bus bus = new Bus(2, 2);
        bus.stops.add(stop1);
        bus.stops.add(stop2);
        bus.capacity = 2;

        for (int i = 0; i < 10; i++) {
            stop1.getWaitingPassengers().add(new Passenger(stop1, stop2));
        }

        bus.onBoarding();

        assertTrue(bus.passengers.size() <= 2);
    }

    @Test
    void testBusOnBoardingWithEmptyStop() {
        Bus bus = new Bus(2, 2);
        bus.stops.add(stop1);
        bus.stops.add(stop2);

        bus.onBoarding();

        assertEquals(0, bus.passengers.size());
    }

    @Test
    void testBusOnBoardingWithOnlyOneStop() {
        Bus bus = new Bus(2, 2);
        bus.stops.add(stop1);
        stop1.getWaitingPassengers().add(new Passenger(stop1, null));

        bus.onBoarding();
        // only one stop means no otherStops, passenger gets null target but still boards
        assertEquals(1, bus.passengers.size());
    }

    // ─── BUS OFFBOARDING ────────────────────────────────────────────────────

    @Test
    void testBusOffBoardingDropsOffCorrectPassengers() {
        Bus bus = new Bus(2, 2);
        bus.stops.add(stop1);
        bus.stops.add(stop2);

        Passenger p1 = new Passenger(stop2, stop1);
        Passenger p2 = new Passenger(stop2, stop2); // target is stop2, not stop1
        bus.passengers.add(p1);
        bus.passengers.add(p2);

        bus.offBoarding(); // currentStopIndex=0 → stop1

        // only p1 has target=stop1
        assertEquals(1, bus.passengers.size());
        assertSame(p2, bus.passengers.get(0));
    }

    @Test
    void testBusOffBoardingAddsRevenue() {
        Bus bus = new Bus(2, 2);
        bus.stops.add(stop1);
        bus.stops.add(stop2);

        Passenger p1 = new Passenger(stop2, stop1);
        Passenger p2 = new Passenger(stop2, stop1);
        bus.passengers.add(p1);
        bus.passengers.add(p2);

        int stockBefore = Player.stock;
        bus.offBoarding();

        assertEquals(stockBefore + 10, Player.stock); // 2 passengers * 5
    }

    @Test
    void testBusOffBoardingIncreasesAge() {
        Bus bus = new Bus(2, 2);
        bus.stops.add(stop1);
        bus.stops.add(stop2);

        bus.offBoarding();
        assertEquals(1, bus.age);
    }

    @Test
    void testBusNeedsRepairAfterMaxAge() {
        Bus bus = new Bus(2, 2);
        bus.stops.add(stop1);
        bus.stops.add(stop2);
        bus.age = bus.maxAge - 1;

        bus.offBoarding();

        assertTrue(bus.needsRepair);
    }

    @Test
    void testBusOffBoardingNoPassengersNoRevenue() {
        Bus bus = new Bus(2, 2);
        bus.stops.add(stop1);
        bus.stops.add(stop2);

        int stockBefore = Player.stock;
        bus.offBoarding();
        assertEquals(stockBefore, Player.stock);
    }

    // ─── BUS onDestinationReached ────────────────────────────────────────────

    @Test
    void testBusDoesNothingWhenInRepair() {
        Bus bus = new Bus(2, 2);
        bus.inRepair = true;
        bus.stops.add(stop1);
        bus.stops.add(stop2);
        bus.passengers.add(new Passenger(stop1, stop2));

        bus.onDestinationReached();

        assertEquals(1, bus.passengers.size()); // unchanged
    }

    @Test
    void testBusDoesNothingWithFewerThanTwoStops() {
        Bus bus = new Bus(2, 2);
        bus.stops.add(stop1);
        bus.passengers.add(new Passenger(stop1, stop2));

        assertDoesNotThrow(() -> bus.onDestinationReached());
        assertEquals(1, bus.passengers.size()); // unchanged
    }

    @Test
    void testBusDoesNothingWithNullStops() {
        Bus bus = new Bus(2, 2);
        bus.stops = null;
        assertDoesNotThrow(() -> bus.onDestinationReached());
    }

    // ─── TAXI DEFAULT VALUES ─────────────────────────────────────────────────

    @Test
    void testTaxiDefaultValues() {
        Taxi taxi = new Taxi(0, 0);
        assertEquals(8.5f, taxi.speed);
        assertEquals(4, taxi.capacity);
        assertEquals(8, taxi.maintenanceCost);
        assertEquals(1400, taxi.price);
        assertEquals(14, taxi.maxAge);
    }

    @Test
    void testTaxiInitialPassengersEmpty() {
        Taxi taxi = new Taxi(0, 0);
        assertNotNull(taxi.passengers);
        assertEquals(0, taxi.passengers.size());
    }

    @Test
    void testTaxiAgeStartsAtZero() {
        Taxi taxi = new Taxi(0, 0);
        assertEquals(0, taxi.age);
    }

    // ─── TAXI ONBOARDING ────────────────────────────────────────────────────

    @Test
    void testTaxiOnBoardingPicksUpPassengers() {
        Taxi taxi = new Taxi(2, 2);
        taxi.stops.add(stop1);
        taxi.stops.add(stop2);

        stop1.getWaitingPassengers().add(new Passenger(stop1, stop2));

        taxi.onBoarding();

        assertEquals(1, taxi.passengers.size());
    }

    @Test
    void testTaxiOnBoardingDoesNotExceedCapacity() {
        Taxi taxi = new Taxi(2, 2);
        taxi.stops.add(stop1);
        taxi.stops.add(stop2);

        for (int i = 0; i < 10; i++) {
            stop1.getWaitingPassengers().add(new Passenger(stop1, stop2));
        }

        taxi.onBoarding();

        assertTrue(taxi.passengers.size() <= taxi.capacity);
    }

    // ─── TAXI OFFBOARDING ───────────────────────────────────────────────────

    @Test
    void testTaxiOffBoardingDropsOffPassengers() {
        Taxi taxi = new Taxi(2, 2);
        taxi.stops.add(stop1);
        taxi.stops.add(stop2);

        Passenger p = new Passenger(stop2, stop1);
        taxi.passengers.add(p);

        taxi.offBoarding();

        assertEquals(0, taxi.passengers.size());
    }

    @Test
    void testTaxiOffBoardingAddsRevenue() {
        Taxi taxi = new Taxi(2, 2);
        taxi.stops.add(stop1);
        taxi.stops.add(stop2);

        Passenger p1 = new Passenger(stop2, stop1);
        Passenger p2 = new Passenger(stop2, stop1);
        taxi.passengers.add(p1);
        taxi.passengers.add(p2);

        int stockBefore = Player.stock;
        taxi.offBoarding();

        assertEquals(stockBefore + 16, Player.stock); // 2 passengers * 8
    }

    @Test
    void testTaxiNeedsRepairAfterMaxAge() {
        Taxi taxi = new Taxi(2, 2);
        taxi.stops.add(stop1);
        taxi.stops.add(stop2);
        taxi.age = taxi.maxAge - 1;

        taxi.offBoarding();

        assertTrue(taxi.needsRepair);
    }

    @Test
    void testTaxiDoesNothingWhenInRepair() {
        Taxi taxi = new Taxi(2, 2);
        taxi.inRepair = true;
        taxi.stops.add(stop1);
        taxi.stops.add(stop2);
        taxi.passengers.add(new Passenger(stop1, stop2));

        taxi.onDestinationReached();

        assertEquals(1, taxi.passengers.size());
    }

    @Test
    void testTaxiDoesNothingWithFewerThanTwoStops() {
        Taxi taxi = new Taxi(2, 2);
        taxi.stops.add(stop1);
        assertDoesNotThrow(() -> taxi.onDestinationReached());
    }

    // ─── PASSENGER ──────────────────────────────────────────────────────────

    @Test
    void testPassengerGetTarget() {
        Passenger p = new Passenger(stop1, stop2);
        assertSame(stop2, p.getTarget());
    }

    @Test
    void testPassengerSetTarget() {
        Passenger p = new Passenger(stop1, null);
        p.setTarget(stop2);
        assertSame(stop2, p.getTarget());
    }

    @Test
    void testPassengerNullTarget() {
        Passenger p = new Passenger(stop1, null);
        assertNull(p.getTarget());
    }

    // ─── BUSSTOP ────────────────────────────────────────────────────────────

    @Test
    void testBusStopInitialPassengersEmpty() {
        assertEquals(0, stop1.getWaitingPassengers().size());
    }

    @Test
    void testBusStopSetPosition() {
        stop1.setPosition(3, 4);
        assertEquals(3, stop1.getX());
        assertEquals(4, stop1.getY());
    }

    @Test
    void testBusStopSetVisualPosition() {
        stop1.setVisualPosition(7, 8);
        assertEquals(7, stop1.getVisualX());
        assertEquals(8, stop1.getVisualY());
    }

    @Test
    void testBusStopUpdateSpawnsPassengersAfterInterval() {
        List<BusStop> allStops = new ArrayList<>();
        allStops.add(stop1);
        allStops.add(stop2);

        // simulate time passing beyond SPAWN_INTERVAL (10f)
        stop1.update(11f, allStops);

        assertTrue(stop1.getWaitingPassengers().size() > 0);
    }

    @Test
    void testBusStopDoesNotSpawnWithOnlyOneStop() {
        List<BusStop> allStops = new ArrayList<>();
        allStops.add(stop1);

        stop1.update(11f, allStops);

        assertEquals(0, stop1.getWaitingPassengers().size());
    }

    @Test
    void testBusStopDoesNotSpawnWithNullStops() {
        stop1.update(11f, null);
        assertEquals(0, stop1.getWaitingPassengers().size());
    }

    @Test
    void testBusStopDoesNotSpawnBeforeInterval() {
        List<BusStop> allStops = new ArrayList<>();
        allStops.add(stop1);
        allStops.add(stop2);

        stop1.update(5f, allStops); // less than 10f

        assertEquals(0, stop1.getWaitingPassengers().size());
    }

    @Test
    void testBusStopDoesNotExceedMaxWaiting() {
        List<BusStop> allStops = new ArrayList<>();
        allStops.add(stop1);
        allStops.add(stop2);

        // spam updates to try to exceed MAX_WAITING (15)
        for (int i = 0; i < 100; i++) {
            stop1.update(11f, allStops);
        }

        assertTrue(stop1.getWaitingPassengers().size() <= 15);
    }

    // ─── VEHICLESTATUS ───────────────────────────────────────────────────────

    @Test
    void testVehicleStatusValues() {
        assertEquals(5, VehicleStatus.values().length);
        assertNotNull(VehicleStatus.valueOf("MOVING"));
        assertNotNull(VehicleStatus.valueOf("WAITING"));
        assertNotNull(VehicleStatus.valueOf("IN_REPAIR"));
        assertNotNull(VehicleStatus.valueOf("LOADING"));
        assertNotNull(VehicleStatus.valueOf("UNLOADING"));
    }
}
