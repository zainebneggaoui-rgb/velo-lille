package tests;

import vehicules.*;
import vehicules_states.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Ce que chaque état autorise ou refuse. */
public class VehiculeStateTest {

    private Vehicule bike;

    @BeforeEach
    public void init() {
        bike = new ClassicBike();
    }

    private void makeOutOfService() {
        for (int i = 0; i < Vehicule.MAX_LOCATIONS; i++) {
            bike.rent();
            bike.park();
        }
    }

    // ----- AvailableState -----

    @Test
    public void testNewVehiculeStartsAvailable() {
        assertTrue(bike.getState() instanceof AvailableState);
    }

    @Test
    public void testAvailableCannotBePark() {
        assertThrows(IllegalStateException.class, () -> bike.park());
    }

    @Test
    public void testAvailableCannotBeRepaired() {
        assertThrows(IllegalStateException.class, () -> bike.repair());
    }

    // ----- RentedState -----

    @Test
    public void testRentedCannotBeRepaired() {
        bike.rent();
        assertThrows(IllegalStateException.class, () -> bike.repair());
    }

    @Test
    public void testRentedCannotBeStolen() {
        bike.rent();
        assertThrows(IllegalStateException.class, () -> bike.steal());
    }

    @Test
    public void testParkGoesBackToAvailable() {
        bike.rent();
        bike.park();
        assertTrue(bike.getState() instanceof AvailableState);
    }

    @Test
    public void testLastParkGoesToOutOfService() {
        makeOutOfService();
        assertTrue(bike.getState() instanceof OutOfServiceState);
    }

    // ----- OutOfServiceState -----

    @Test
    public void testOutOfServiceCannotBeRented() {
        makeOutOfService();
        assertThrows(IllegalStateException.class, () -> bike.rent());
    }

    @Test
    public void testOutOfServiceCannotBeStolen() {
        makeOutOfService();
        assertThrows(IllegalStateException.class, () -> bike.steal());
    }

    @Test
    public void testRepairGoesBackToAvailable() {
        makeOutOfService();
        bike.repair();
        assertTrue(bike.getState() instanceof AvailableState);
        assertEquals(0, bike.getNbLocations());
    }

    // ----- StolenState -----

    @Test
    public void testStolenAcceptsNothing() {
        bike.steal();
        assertThrows(IllegalStateException.class, () -> bike.rent());
        assertThrows(IllegalStateException.class, () -> bike.park());
        assertThrows(IllegalStateException.class, () -> bike.repair());
        assertThrows(IllegalStateException.class, () -> bike.steal());
    }
}
