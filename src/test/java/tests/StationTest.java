package tests;

import vehicules_states.*;
import exceptions.*;
import stations.Station;
import vehicules.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class StationTest {

    private Station station;

    @BeforeEach
    public void init() {
        station = new Station(10);
    }

    /** Un vélo loué MAX_LOCATIONS fois : il est hors service. */
    private Vehicule outOfServiceBike() {
        Vehicule v = new ClassicBike();
        for (int i = 0; i < Vehicule.MAX_LOCATIONS; i++) {
            v.rent();
            v.park();
        }
        return v;
    }

    // ----- capacité et identifiant -----

    @Test
    public void testCapacityTooSmall() {
        assertThrows(IllegalArgumentException.class, () -> new Station(9));
    }

    @Test
    public void testCapacityTooBig() {
        assertThrows(IllegalArgumentException.class, () -> new Station(21));
    }

    @Test
    public void testCapacityLimitsAreAccepted() {
        assertEquals(10, new Station(10).getCapacity());
        assertEquals(20, new Station(20).getCapacity());
    }

    @Test
    public void testIdsAreUnique() {
        assertNotEquals(new Station(10).getId(), new Station(10).getId());
    }

    // ----- état de la station -----

    @Test
    public void testNewStationIsEmpty() {
        assertTrue(station.isEmpty());
        assertFalse(station.isFull());
        assertEquals(10, station.getNbEmptySpots());
    }

    @Test
    public void testAddVehicule() throws Exception {
        station.addVehicule(new ClassicBike());
        assertEquals(1, station.getNbOccupiedSpots());
        assertEquals(9, station.getNbEmptySpots());
        assertFalse(station.isEmpty());
    }

    @Test
    public void testFullStation() throws Exception {
        for (int i = 0; i < 10; i++) {
            station.addVehicule(new ClassicBike());
        }
        assertTrue(station.isFull());
    }

    @Test
    public void testCannotAddWhenFull() throws Exception {
        for (int i = 0; i < 10; i++) {
            station.addVehicule(new ClassicBike());
        }
        assertThrows(StationFullException.class, () -> station.addVehicule(new ClassicBike()));
    }

    // ----- retirer un véhicule -----

    @Test
    public void testTakeVehicule() throws Exception {
        Vehicule bike = new ClassicBike();
        station.addVehicule(bike);

        Vehicule taken = station.takeVehicule();

        assertSame(bike, taken);
        assertTrue(taken.getState() instanceof RentedState);
        assertTrue(station.isEmpty());
    }

    @Test
    public void testCannotTakeFromEmptyStation() {
        assertThrows(NoVehiculeException.class, () -> station.takeVehicule());
    }

    @Test
    public void testTakeSkipsOutOfServiceVehicule() throws Exception {
        Vehicule broken = outOfServiceBike();
        Vehicule good = new ClassicBike();
        station.addVehicule(broken);
        station.addVehicule(good);

        assertSame(good, station.takeVehicule());
        assertEquals(1, station.getNbOccupiedSpots()); // le vélo en panne est resté
    }

    @Test
    public void testCannotTakeWhenOnlyOutOfServiceVehicules() throws Exception {
        station.addVehicule(outOfServiceBike());
        assertThrows(NoVehiculeException.class, () -> station.takeVehicule());
    }

    // ----- rendre un véhicule -----

    @Test
    public void testReturnVehicule() throws Exception {
        station.addVehicule(new ClassicBike());
        Vehicule bike = station.takeVehicule();

        station.returnVehicule(bike);

        assertEquals(1, station.getNbOccupiedSpots());
        assertTrue(bike.getState() instanceof AvailableState);
        assertEquals(1, bike.getNbLocations());
    }

    @Test
    public void testCannotReturnToFullStation() throws Exception {
        station.addVehicule(new ClassicBike());
        Vehicule rented = station.takeVehicule();
        for (int i = 0; i < 10; i++) {
            station.addVehicule(new ClassicBike());
        }

        assertThrows(StationFullException.class, () -> station.returnVehicule(rented));
        assertTrue(rented.getState() instanceof RentedState); // rien n'a changé
    }

    @Test
    public void testReturnedVehiculeGoesOutOfServiceAfterMaxLocations() throws Exception {
        station.addVehicule(new ClassicBike());
        Vehicule bike = null;
        for (int i = 0; i < Vehicule.MAX_LOCATIONS; i++) {
            bike = station.takeVehicule();
            station.returnVehicule(bike);
        }

        assertTrue(bike.isOutOfService());
        assertEquals(1, station.getNbOccupiedSpots()); // il reste dans la station
        assertThrows(NoVehiculeException.class, () -> station.takeVehicule());
    }
}
