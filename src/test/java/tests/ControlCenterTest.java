package tests;

import control.ControlCenter;
import vehicules.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ControlCenterTest {

    private ControlCenter center;
    private Vehicule bike;

    @BeforeEach
    public void init() {
        center = new ControlCenter();
        bike = new ClassicBike();
    }

    /** Un vélo loué MAX_LOCATIONS fois : il est hors service quand on le rend. */
    private Vehicule outOfServiceBike() {
        Vehicule v = new ClassicBike();
        for (int i = 0; i < Vehicule.MAX_LOCATIONS; i++) {
            v.rent();
            v.park();
        }
        return v;
    }

    @Test
    public void testStartsAtZero() {
        assertEquals(0, center.getNbRentals());
        assertEquals(0, center.getNbReturns());
        assertTrue(center.getVehiculesToRepair().isEmpty());
    }

    @Test
    public void testCountsRentals() {
        center.vehiculeTaken(bike);
        center.vehiculeTaken(bike);
        assertEquals(2, center.getNbRentals());
    }

    @Test
    public void testCountsReturns() {
        center.vehiculeReturned(bike);
        assertEquals(1, center.getNbReturns());
    }

    @Test
    public void testWorkingVehiculeIsNotSentToRepair() {
        center.vehiculeReturned(bike);
        assertTrue(center.getVehiculesToRepair().isEmpty());
    }

    @Test
    public void testOutOfServiceVehiculeIsNoted() {
        Vehicule broken = outOfServiceBike();
        center.vehiculeReturned(broken);
        assertEquals(1, center.getVehiculesToRepair().size());
        assertTrue(center.getVehiculesToRepair().contains(broken));
    }

    @Test
    public void testSendRepairerRepairsEverything() {
        Vehicule broken1 = outOfServiceBike();
        Vehicule broken2 = outOfServiceBike();
        center.vehiculeReturned(broken1);
        center.vehiculeReturned(broken2);

        int repaired = center.sendRepairer();

        assertEquals(2, repaired);
        assertTrue(broken1.isAvailable());
        assertTrue(broken2.isAvailable());
        assertTrue(center.getVehiculesToRepair().isEmpty());
    }

    @Test
    public void testSendRepairerWithNothingToRepair() {
        assertEquals(0, center.sendRepairer());
    }
}
