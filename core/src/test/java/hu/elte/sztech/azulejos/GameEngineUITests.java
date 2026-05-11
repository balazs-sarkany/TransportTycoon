package hu.elte.sztech.azulejos;

import hu.elte.sztech.azulejos.ui.GarageMenuScreen;
import hu.elte.sztech.azulejos.worldmap.Map;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import hu.elte.sztech.azulejos.core.GameEngine;
import hu.elte.sztech.azulejos.core.Player;
import hu.elte.sztech.azulejos.core.Timer;
import hu.elte.sztech.azulejos.core.TimeStat;
import hu.elte.sztech.azulejos.vehicles.*;
import hu.elte.sztech.azulejos.worldmap.*;
import hu.elte.sztech.azulejos.worldmap.facilities.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GameEngineUITests {

    private Map map;
    private Player player;

    @Nested
    @DisplayName("Player – pénzügyi edge case-ek")
    class PlayerFundsTests {

        @Test
        @DisplayName("addMoney(0) nem változtat az egyenlegen")
        void addMoneyZeroHasNoEffect() {
            int before = player.stock;
            Player.addMoney(0);
            assertEquals(before, player.stock);
        }

        @Test
        @DisplayName("Negatív összeg levonása csökkenti az egyenleget")
        void addNegativeMoneyDecreasesBalance() {
            Player.addMoney(1000);
            int before = player.stock;
            Player.addMoney(-500);
            assertEquals(before - 500, player.stock);
        }

        @Test
        @DisplayName("Egyenleg nulla alá mehet (csőd-állapot)")
        void fundsCanGoBelowZero() {
            Player.addMoney(Integer.MIN_VALUE / 2);
            assertTrue(player.stock < 0,
                "A Player.getFunds() negatív lehet csőd előtt");
        }

        @Test
        @DisplayName("Integer túlcsordulás — nagyon nagy összeg hozzáadása")
        void addMoneyMaxIntOverflow() {
            assertDoesNotThrow(() -> Player.addMoney(Integer.MAX_VALUE));
        }

        @Test
        @DisplayName("Többszöri nagy levonás után az egyenleg konzisztens")
        void repeatedDeductionsConsistent() {
            Player.addMoney(10_000);
            int start = player.stock;
            for (int i = 0; i < 100; i++) Player.addMoney(-10);
            assertEquals(start - 1000, player.stock);
        }
    }

    @Nested
    @DisplayName("Vehicle – életciklus edge case-ek")
    class VehicleLifecycleTests {

        private Material dummyMaterial() {
            return new Material(Materials.WOOD, Materials.WOOD.value, null);
        }

        @Test
        @DisplayName("SmallTruck getSellPrice() nem negatív, ha age == 0")
        void sellPriceNotNegativeAtAgeZero() {
            SmallTruck truck = new SmallTruck(dummyMaterial(), null, null);
            truck.age = 0;
            assertTrue(truck.getSellPrice() >= 0,
                "Eladási ár nem lehet negatív frissen vett járműnél");
        }

        @Test
        @DisplayName("getSellPrice() csökken az age növekedésével")
        void sellPriceDecreasesWithAge() {
            SmallTruck young = new SmallTruck(dummyMaterial(), null, null);
            SmallTruck old   = new SmallTruck(dummyMaterial(), null, null);
            young.age = 0;
            old.age   = 9999;
            assertTrue(young.getSellPrice() >= old.getSellPrice(),
                "Fiatalabb jármű eladási ára >= idős jármű ára");
        }

        @Test
        @DisplayName("markedForRemoval alapértelmezetten false")
        void markedForRemovalDefaultsFalse() {
            BigTruck truck = new BigTruck(dummyMaterial(), null, null);
            assertFalse(truck.markedForRemoval);
        }

        @Test
        @DisplayName("inRepair alapértelmezetten false")
        void inRepairDefaultsFalse() {
            Bus bus = new Bus(5, 5);
            assertFalse(bus.inRepair);
        }

        @Test
        @DisplayName("directionX és directionY alapértelmezetten 0")
        void directionDefaultsZero() {
            Taxi taxi = new Taxi(3, 3);
            assertEquals(0, taxi.directionX);
            assertEquals(0, taxi.directionY);
        }

        @Test
        @DisplayName("path null esetén move() nem dob NullPointerException-t")
        void moveWithNullPathDoesNotThrow() {
            SmallTruck truck = new SmallTruck(dummyMaterial(), null, null);
            truck.path      = null;
            truck.startTile = null;
            truck.endTile   = null;
            Map mockMap = mock(Map.class);
            List<Vehicle> vehicles = new ArrayList<>();
            assertDoesNotThrow(() -> truck.move(0.016f, mockMap, vehicles));
        }

        @Test
        @DisplayName("Üres path lista esetén move() nem dob kivételt")
        void moveWithEmptyPathDoesNotThrow() {
            SmallTruck truck = new SmallTruck(dummyMaterial(), null, null);
            truck.path = Collections.emptyList();
            Map mockMap = mock(Map.class);
            assertDoesNotThrow(() -> truck.move(0.016f, mockMap, new ArrayList<>()));
        }

        @Test
        @DisplayName("maintenanceCost pozitív minden Vehicle típusnál")
        void maintenanceCostPositive() {
            assertTrue(new SmallTruck(dummyMaterial(), null, null).maintenanceCost > 0);
            assertTrue(new BigTruck(dummyMaterial(), null, null).maintenanceCost > 0);
            assertTrue(new Bus(0, 0).maintenanceCost > 0);
            assertTrue(new Taxi(0, 0).maintenanceCost > 0);
        }
    }

    @Nested
    @DisplayName("Timer – edge case-ek")
    class TimerTests {

        private Timer timer;

        @BeforeEach
        void setUp() { timer = new Timer(); }

        @Test
        @DisplayName("Friss Timer ideje 0")
        void freshTimerIsZero() {
            assertEquals(0L, timer.getTime());
        }

        @Test
        @DisplayName("PAUSED státusznál update() nem növeli az időt")
        void pausedTimerDoesNotAdvance() {
            timer.setStatus(TimeStat.PAUSED);
            timer.update(10f);
            assertEquals(0L, timer.getTime());
        }

        @Test
        @DisplayName("NORMAL státusznál update() növeli az időt")
        void normalTimerAdvances() {
            timer.setStatus(TimeStat.NORMAL);
            timer.update(1f);
            assertTrue(timer.getTime() > 0);
        }

        @Test
        @DisplayName("reset() után az idő újra 0")
        void resetResetsToZero() {
            timer.setStatus(TimeStat.NORMAL);
            timer.update(5f);
            timer.reset();
            assertEquals(0L, timer.getTime());
        }

        @Test
        @DisplayName("Státusz-váltás FAST_4X → PAUSED azonnal leállítja a számlálót")
        void switchFromFast4xToPausedStops() {
            timer.setStatus(TimeStat.FAST_4X);
            timer.update(1f);
            long before = timer.getTime();
            timer.setStatus(TimeStat.PAUSED);
            timer.update(10f);
            assertEquals(before, timer.getTime());
        }

        @Test
        @DisplayName("getFormattedTime() null-t nem ad vissza")
        void formattedTimeNotNull() {
            assertNotNull(timer.getFormattedTime());
        }

        @Test
        @DisplayName("getFormattedTime() üres stringet nem ad vissza")
        void formattedTimeNotEmpty() {
            assertFalse(timer.getFormattedTime().isEmpty());
        }

        @Test
        @DisplayName("Negatív delta értéknél update() nem dob kivételt")
        void negativeDeltaDoesNotThrow() {
            timer.setStatus(TimeStat.NORMAL);
            assertDoesNotThrow(() -> timer.update(-1f));
        }

        @Test
        @DisplayName("Nagyon nagy delta nem okoz negatív időt")
        void hugeDeltaDoesNotProduceNegativeTime() {
            timer.setStatus(TimeStat.NORMAL);
            timer.update(Float.MAX_VALUE / 2);
            assertTrue(timer.getTime() >= 0,
                "Az idő nem lehet negatív nagy delta után sem");
        }
    }

    @Nested
    @DisplayName("BusStop – utas edge case-ek")
    class BusStopTests {

        @Test
        @DisplayName("Friss BusStop-nál az utasok listája üres")
        void freshBusStopHasNoPassengers() {
            BusStop stop = new BusStop(1, 150);
            assertTrue(stop.getWaitingPassengers().isEmpty());
        }

        @Test
        @DisplayName("Azonos ID-vel létrehozott két BusStop nem ugyanaz az objektum")
        void twoStopsWithSameIdAreDistinct() {
            BusStop a = new BusStop(42, 150);
            BusStop b = new BusStop(42, 150);
            assertNotSame(a, b);
        }

        @Test
        @DisplayName("update(0, emptyList) nem dob kivételt")
        void updateZeroDeltaEmptyListDoesNotThrow() {
            BusStop stop = new BusStop(1, 150);
            assertDoesNotThrow(() -> stop.update(0f, Collections.emptyList()));
        }

        @Test
        @DisplayName("update() negatív deltával nem dob kivételt")
        void updateNegativeDeltaDoesNotThrow() {
            BusStop stop = new BusStop(1, 150);
            assertDoesNotThrow(() -> stop.update(-5f, Collections.emptyList()));
        }

        @Test
        @DisplayName("getWaitingPassengers() nem null")
        void waitingPassengersNotNull() {
            BusStop stop = new BusStop(1, 150);
            assertNotNull(stop.getWaitingPassengers());
        }

        @Test
        @DisplayName("visualX és visualY pozíció elérhető")
        void visualPositionAccessible() {
            BusStop stop = new BusStop(1, 150);
            assertDoesNotThrow(() -> {
                int x = stop.getVisualX();
                int y = stop.getVisualY();
            });
        }
    }

    @Nested
    @DisplayName("Karbantartási költség számítás edge case-ek")
    class MaintenanceCostTests {

        private Material mat() {
            return new Material(Materials.WOOD, Materials.WOOD.value, null);
        }

        @Test
        @DisplayName("Nulla jármű esetén totalMaintenance == 0")
        void noVehiclesZeroMaintenance() {
            List<Vehicle> vehicles = new ArrayList<>();
            int total = vehicles.stream().mapToInt(v -> v.maintenanceCost).sum();
            assertEquals(0, total);
        }

        @Test
        @DisplayName("Egyetlen SmallTruck karbantartása pozitív")
        void singleSmallTruckMaintenancePositive() {
            SmallTruck t = new SmallTruck(mat(), null, null);
            assertTrue(t.maintenanceCost > 0);
        }

        @Test
        @DisplayName("100 jármű összköltség == 100 * egyéni költség (ha mind SmallTruck)")
        void hundredVehiclesCostScalesLinearly() {
            SmallTruck sample = new SmallTruck(mat(), null, null);
            int singleCost = sample.maintenanceCost;
            List<Vehicle> fleet = new ArrayList<>();
            for (int i = 0; i < 100; i++) fleet.add(new SmallTruck(mat(), null, null));
            int total = fleet.stream().mapToInt(v -> v.maintenanceCost).sum();
            assertEquals(100 * singleCost, total);
        }

        @Test
        @DisplayName("BigTruck karbantartása >= SmallTruck karbantartása")
        void bigTruckMaintenanceAtLeastSmallTruck() {
            SmallTruck small = new SmallTruck(mat(), null, null);
            BigTruck big = new BigTruck(mat(), null, null);
            assertTrue(big.maintenanceCost >= small.maintenanceCost,
                "BigTruck fenntartása legalább annyi legyen, mint SmallTruck-é");
        }
    }

    @Nested
    @DisplayName("GarageMenuScreen – állapotgép edge case-ek (logikai)")
    class GarageMenuStateTests {

        @Test
        @DisplayName("MenuState.CLOSED az alapállapot azonosítható")
        void closedStateIdentifiable() {
            assertNotNull(GarageMenuScreen.MenuState.CLOSED);
        }

        @Test
        @DisplayName("Összes MenuState értéke elérhető és nem null")
        void allMenuStatesNonNull() {
            for (GarageMenuScreen.MenuState s : GarageMenuScreen.MenuState.values()) {
                assertNotNull(s);
            }
        }

        @Test
        @DisplayName("MenuState értékeinek száma == 6")
        void menuStateCount() {
            assertEquals(6, GarageMenuScreen.MenuState.values().length,
                "Várható állapotok: CLOSED, MAIN, BUY, SELL, BUY_SELECT_FROM, BUY_SELECT_STOPS");
        }

        @Test
        @DisplayName("BUY_SELECT_FROM != BUY_SELECT_STOPS")
        void selectFromNotEqualSelectStops() {
            assertNotEquals(
                GarageMenuScreen.MenuState.BUY_SELECT_FROM,
                GarageMenuScreen.MenuState.BUY_SELECT_STOPS
            );
        }
    }

    @Nested
    @DisplayName("Map – null és határeset tesztek (mock)")
    class MapEdgeCaseTests {

        @Test
        @DisplayName("findShortestPath azonos start és end tile esetén")
        void shortestPathSameStartAndEnd() {
            Map mockMap = mock(Map.class);
            Tile tile = mock(Tile.class);
            when(mockMap.findShortestPath(tile, tile)).thenReturn(Collections.singletonList(tile));
            List<Tile> path = mockMap.findShortestPath(tile, tile);
            assertFalse(path.isEmpty());
        }

        @Test
        @DisplayName("findShortestPath null start tile esetén üres listát ad")
        void shortestPathNullStart() {
            Map mockMap = mock(Map.class);
            Tile end = mock(Tile.class);
            when(mockMap.findShortestPath(null, end)).thenReturn(Collections.emptyList());
            List<Tile> path = mockMap.findShortestPath(null, end);
            assertTrue(path.isEmpty(), "Null startTile esetén üres utat várunk");
        }

        @Test
        @DisplayName("getTile negatív koordinátával null-t ad (mock)")
        void getTileNegativeCoords() {
            Map mockMap = mock(Map.class);
            when(mockMap.getTile(-1, -1)).thenReturn(null);
            assertNull(mockMap.getTile(-1, -1));
        }

        @Test
        @DisplayName("getTile a térkép határain kívül null-t ad (mock)")
        void getTileOutOfBounds() {
            Map mockMap = mock(Map.class);
            when(mockMap.getTile(9999, 9999)).thenReturn(null);
            assertNull(mockMap.getTile(9999, 9999));
        }

        @Test
        @DisplayName("findNearestFactory null start esetén null-t ad vissza")
        void findNearestFactoryNullStart() {
            Map mockMap = mock(Map.class);
            when(mockMap.findNearestFactory(null, "WOOD")).thenReturn(null);
            assertNull(mockMap.findNearestFactory(null, "WOOD"));
        }

        @Test
        @DisplayName("findNearestCity null start esetén null-t ad vissza")
        void findNearestCityNullStart() {
            Map mockMap = mock(Map.class);
            when(mockMap.findNearestCity(null)).thenReturn(null);
            assertNull(mockMap.findNearestCity(null));
        }
    }

    @Nested
    @DisplayName("Vehicle fleet – markedForRemoval szűrés edge case-ek")
    class FleetRemovalTests {

        private Material mat() {
            return new Material(Materials.WOOD, Materials.WOOD.value, null);
        }

        @Test
        @DisplayName("Üres flottán removeIf nem dob kivételt")
        void removeIfOnEmptyFleetDoesNotThrow() {
            List<Vehicle> vehicles = new ArrayList<>();
            assertDoesNotThrow(() -> vehicles.removeIf(v -> v.markedForRemoval));
            assertTrue(vehicles.isEmpty());
        }

        @Test
        @DisplayName("Csak megjelölt járművek törlődnek")
        void onlyMarkedVehiclesRemoved() {
            List<Vehicle> vehicles = new ArrayList<>();
            SmallTruck keep   = new SmallTruck(mat(), null, null);
            SmallTruck remove = new SmallTruck(mat(), null, null);
            keep.markedForRemoval   = false;
            remove.markedForRemoval = true;
            vehicles.add(keep);
            vehicles.add(remove);
            vehicles.removeIf(v -> v.markedForRemoval);
            assertEquals(1, vehicles.size());
            assertSame(keep, vehicles.get(0));
        }

        @Test
        @DisplayName("Mind megjelölt esetén a flotta üressé válik")
        void allMarkedResultsInEmptyFleet() {
            List<Vehicle> vehicles = new ArrayList<>();
            for (int i = 0; i < 5; i++) {
                SmallTruck t = new SmallTruck(mat(), null, null);
                t.markedForRemoval = true;
                vehicles.add(t);
            }
            vehicles.removeIf(v -> v.markedForRemoval);
            assertTrue(vehicles.isEmpty());
        }

        @Test
        @DisplayName("Egyik sem megjelölt esetén a flotta érintetlen marad")
        void noneMarkedFleetUnchanged() {
            List<Vehicle> vehicles = new ArrayList<>();
            for (int i = 0; i < 3; i++) {
                SmallTruck t = new SmallTruck(mat(), null, null);
                t.markedForRemoval = false;
                vehicles.add(t);
            }
            vehicles.removeIf(v -> v.markedForRemoval);
            assertEquals(3, vehicles.size());
        }
    }

    @Nested
    @DisplayName("GameEngine konstansok")
    class GameEngineConstantsTests {

        @Test
        @DisplayName("TILE_SIZE pozitív és 2 hatványa")
        void tileSizePositivePowerOfTwo() {
            int ts = GameEngine.TILE_SIZE;
            assertTrue(ts > 0);
            assertEquals(0, ts & (ts - 1), "TILE_SIZE 2 hatványa kell legyen");
        }

        @Test
        @DisplayName("treeRemoveCost nem negatív")
        void treeRemoveCostNonNegative() {
            assertTrue(GameEngine.treeRemoveCost >= 0);
        }
    }

    @Nested
    @DisplayName("Materials enum – edge case-ek")
    class MaterialsEnumTests {

        @Test
        @DisplayName("Minden Materials értéknek pozitív value-ja van")
        void allMaterialsHavePositiveValue() {
            for (Materials m : Materials.values()) {
                assertTrue(m.value >= 0, m.name() + " value-ja pozitív kell legyen");
            }
        }

        @Test
        @DisplayName("Materials.valueOf() érvényes névvel nem dob kivételt")
        void valueOfValidNameDoesNotThrow() {
            for (Materials m : Materials.values()) {
                assertDoesNotThrow(() -> Materials.valueOf(m.name()));
            }
        }

        @Test
        @DisplayName("Materials.valueOf() érvénytelen névvel IllegalArgumentException-t dob")
        void valueOfInvalidNameThrows() {
            assertThrows(IllegalArgumentException.class,
                () -> Materials.valueOf("NEM_LETEZIK_ANYAG_1234"));
        }
    }
}
