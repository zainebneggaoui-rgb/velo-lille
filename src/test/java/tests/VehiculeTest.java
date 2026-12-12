package tests;

import vehicules_states.*;
import vehicules.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class VehiculeTest {

    private Vehicule bike;

    @BeforeEach
    public void init() {
        bike = new ClassicBike();
    }

    /** Loue puis rend le véhicule n fois. */
    private void rentAndReturn(int n) {
        for (int i = 0; i < n; i++) {
            bike.rent();
            bike.park();
        }
    }

    @Test
    public void testCosts() {
        assertEquals(3.0, new ClassicBike().getCost(), 0.01);
        assertEquals(5.0, new ElectricBike().getCost(), 0.01);
    }

    @Test
    public void testNewVehiculeIsAvailable() {
        assertTrue(bike.getState() instanceof AvailableState);
        assertEquals(0, bike.getNbLocations());
    }

    @Test
    public void testRent() {
        bike.rent();
        assertTrue(bike.getState() instanceof RentedState);
    }

    @Test
    public void testCannotRentTwice() {
        bike.rent();
        assertThrows(IllegalStateException.class, () -> bike.rent());
    }

    @Test
    public void testParkAfterRent() {
        bike.rent();
        bike.park();
        assertTrue(bike.getState() instanceof AvailableState);
        assertEquals(1, bike.getNbLocations());
    }

    @Test
    public void testCannotParkIfNotRented() {
        assertThrows(IllegalStateException.class, () -> bike.park());
    }

    @Test
    public void testStillAvailableBeforeMaxLocations() {
        rentAndReturn(Vehicule.MAX_LOCATIONS - 1);
        assertTrue(bike.isAvailable());
    }

    @Test
    public void testOutOfServiceAfterMaxLocations() {
        rentAndReturn(Vehicule.MAX_LOCATIONS);
        assertTrue(bike.isOutOfService());
    }

    @Test
    public void testCannotRentWhenOutOfService() {
        rentAndReturn(Vehicule.MAX_LOCATIONS);
        assertThrows(IllegalStateException.class, () -> bike.rent());
    }

    @Test
    public void testRepair() {
        rentAndReturn(Vehicule.MAX_LOCATIONS);
        bike.repair();
        assertTrue(bike.isAvailable());
        assertEquals(0, bike.getNbLocations());
    }

    @Test
    public void testCannotRepairWorkingVehicule() {
        assertThrows(IllegalStateException.class, () -> bike.repair());
    }

    @Test
    public void testSteal() {
        bike.steal();
        assertTrue(bike.getState() instanceof StolenState);
    }

    @Test
    public void testCannotStealRentedVehicule() {
        bike.rent();
        assertThrows(IllegalStateException.class, () -> bike.steal());
    }

    @Test
    public void testStolenVehiculeCannotBeRented() {
        bike.steal();
        assertThrows(IllegalStateException.class, () -> bike.rent());
    }
}
