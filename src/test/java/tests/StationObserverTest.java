package tests;

import control.ControlCenter;
import stations.Station;
import vehicules.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class StationObserverTest {

    private ControlCenter center;
    private Station station;

    @BeforeEach
    public void init() throws Exception {
        center = new ControlCenter();
        station = new Station(10);
        center.addStation(station);
        station.addVehicule(new ClassicBike());
    }

    @Test
    public void testCenterKnowsItsStations() {
        assertEquals(1, center.getStations().size());
        assertSame(station, center.getStations().get(0));
    }

    @Test
    public void testCenterIsNotifiedWhenVehiculeIsTaken() throws Exception {
        station.takeVehicule();
        assertEquals(1, center.getNbRentals());
        assertEquals(0, center.getNbReturns());
    }

    @Test
    public void testCenterIsNotifiedWhenVehiculeIsReturned() throws Exception {
        Vehicule v = station.takeVehicule();
        station.returnVehicule(v);
        assertEquals(1, center.getNbReturns());
    }

    @Test
    public void testAddingVehiculeDoesNotNotify() throws Exception {
        station.addVehicule(new ClassicBike());
        assertEquals(0, center.getNbRentals());
        assertEquals(0, center.getNbReturns());
    }

    @Test
    public void testFailedTakeDoesNotNotify() throws Exception {
        Station empty = new Station(10);
        center.addStation(empty);
        try {
            empty.takeVehicule();
        } catch (Exception e) {
            // normal : la station est vide
        }
        assertEquals(0, center.getNbRentals());
    }

    @Test
    public void testCenterNotedOutOfServiceVehiculeReturned() throws Exception {
        Vehicule v = null;
        for (int i = 0; i < Vehicule.MAX_LOCATIONS; i++) {
            v = station.takeVehicule();
            station.returnVehicule(v);
        }
        assertTrue(center.getVehiculesToRepair().contains(v));
    }

    @Test
    public void testCenterSupervisesSeveralStations() throws Exception {
        Station other = new Station(12);
        center.addStation(other);
        other.addVehicule(new ElectricBike());

        station.takeVehicule();
        other.takeVehicule();

        assertEquals(2, center.getNbRentals());
    }

    @Test
    public void testStationWorksWithoutObserver() throws Exception {
        Station alone = new Station(10);
        alone.addVehicule(new ClassicBike());
        Vehicule v = alone.takeVehicule();
        assertDoesNotThrow(() -> alone.returnVehicule(v));
    }
}
