package tests;

import stations.Spot;
import vehicules.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class SpotTest {

    private Spot spot;

    @BeforeEach
    public void init() {
        spot = new Spot();
    }

    @Test
    public void testNewSpotIsEmpty() {
        assertFalse(spot.isTaken());
        assertNull(spot.getVehicule());
    }

    @Test
    public void testPark() {
        Vehicule bike = new ClassicBike();
        spot.park(bike);
        assertTrue(spot.isTaken());
        assertSame(bike, spot.getVehicule());
    }

    @Test
    public void testCannotParkInTakenSpot() {
        spot.park(new ClassicBike());
        assertThrows(IllegalStateException.class, () -> spot.park(new ClassicBike()));
    }

    @Test
    public void testRemove() {
        Vehicule bike = new ClassicBike();
        spot.park(bike);
        assertSame(bike, spot.remove());
        assertFalse(spot.isTaken());
    }

    @Test
    public void testCannotRemoveFromEmptySpot() {
        assertThrows(IllegalStateException.class, () -> spot.remove());
    }
}
