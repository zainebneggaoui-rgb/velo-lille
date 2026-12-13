package tests;

import vehicules_states.*;
import control.User;
import exceptions.*;
import stations.Station;
import vehicules.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    private Station station;
    private User user;

    @BeforeEach
    public void init() throws Exception {
        station = new Station(10);
        station.addVehicule(new ClassicBike()); // coûte 3
        user = new User("Alice", 10);
    }

    // ----- argent -----

    @Test
    public void testNewUser() {
        assertEquals("Alice", user.getFullName());
        assertEquals(10.0, user.getAccountBalance(), 0.01);
        assertFalse(user.hasVehicule());
    }

    @Test
    public void testIdsAreUnique() {
        assertNotEquals(new User("A", 0).getId(), new User("B", 0).getId());
    }

    @Test
    public void testAddFunds() {
        user.addFunds(5);
        assertEquals(15.0, user.getAccountBalance(), 0.01);
    }

    @Test
    public void testAddNegativeFundsFails() {
        assertThrows(IllegalArgumentException.class, () -> user.addFunds(-1));
        assertThrows(IllegalArgumentException.class, () -> user.addFunds(0));
    }

    @Test
    public void testCanAfford() {
        assertTrue(user.canAfford(new ClassicBike()));
        assertFalse(new User("Pauvre", 2).canAfford(new ClassicBike()));
    }

    // ----- louer -----

    @Test
    public void testRentVehicule() throws Exception {
        user.rentVehicule(station);

        assertTrue(user.hasVehicule());
        assertTrue(user.getVehicule().getState() instanceof RentedState);
        assertEquals(7.0, user.getAccountBalance(), 0.01); // 10 - 3
        assertTrue(station.isEmpty());
    }

    @Test
    public void testRentWithExactAmount() throws Exception {
        User exact = new User("Exact", 3);
        exact.rentVehicule(station);
        assertEquals(0.0, exact.getAccountBalance(), 0.01);
    }

    @Test
    public void testElectricBikeCostsMore() throws Exception {
        Station s = new Station(10);
        s.addVehicule(new ElectricBike()); // coûte 5
        user.rentVehicule(s);
        assertEquals(5.0, user.getAccountBalance(), 0.01);
    }

    @Test
    public void testCannotRentWithoutEnoughMoney() {
        User poor = new User("Pauvre", 2);

        assertThrows(CannotAffordVehiculeException.class, () -> poor.rentVehicule(station));

        assertFalse(poor.hasVehicule());
        assertEquals(2.0, poor.getAccountBalance(), 0.01);
    }

    @Test
    public void testRefusedRentalLeavesVehiculeInStation() {
        User poor = new User("Pauvre", 2);
        try {
            poor.rentVehicule(station);
        } catch (Exception e) {
            // normal : pas assez d'argent
        }
        Vehicule v = station.getFirstAvailableVehicule();
        assertNotNull(v);
        assertTrue(v.getState() instanceof AvailableState);
        assertEquals(0, v.getNbLocations()); // un refus ne compte pas comme une location
    }

    @Test
    public void testCannotRentTwo() throws Exception {
        station.addVehicule(new ClassicBike());
        user.rentVehicule(station);
        assertThrows(AlreadyHasVehiculeException.class, () -> user.rentVehicule(station));
    }

    @Test
    public void testCannotRentFromEmptyStation() {
        Station empty = new Station(10);
        assertThrows(NoVehiculeException.class, () -> user.rentVehicule(empty));
    }

    // ----- rendre -----

    @Test
    public void testReturnVehicule() throws Exception {
        user.rentVehicule(station);
        user.returnVehicule(station);

        assertFalse(user.hasVehicule());
        assertEquals(1, station.getNbOccupiedSpots());
    }

    @Test
    public void testCannotReturnWithoutVehicule() {
        assertThrows(NoVehiculeException.class, () -> user.returnVehicule(station));
    }

    @Test
    public void testUserKeepsVehiculeIfStationIsFull() throws Exception {
        user.rentVehicule(station);
        Station full = new Station(10);
        for (int i = 0; i < 10; i++) {
            full.addVehicule(new ClassicBike());
        }

        assertThrows(StationFullException.class, () -> user.returnVehicule(full));

        assertTrue(user.hasVehicule());
        assertTrue(user.getVehicule().getState() instanceof RentedState);
    }

    @Test
    public void testCanRentAgainAfterReturning() throws Exception {
        user.rentVehicule(station);
        user.returnVehicule(station);
        user.rentVehicule(station);
        assertTrue(user.hasVehicule());
        assertEquals(4.0, user.getAccountBalance(), 0.01); // 10 - 3 - 3
    }
}
