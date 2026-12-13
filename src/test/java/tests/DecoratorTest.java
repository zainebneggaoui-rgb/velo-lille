package tests;

import accessories.*;
import control.User;
import stations.Station;
import vehicules.*;
import vehicules_states.*;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DecoratorTest {

    // ----- le prix -----

    @Test
    public void testBasketCost() {
        Vehicule bike = new BasketDecorator(new ClassicBike());
        assertEquals(3.5, bike.getCost(), 0.01);
    }

    @Test
    public void testLuggageRackCost() {
        Vehicule bike = new LuggageRackDecorator(new ClassicBike());
        assertEquals(4.5, bike.getCost(), 0.01);
    }

    @Test
    public void testBasketAndLuggageRackCost() {
        Vehicule bike = new BasketDecorator(new LuggageRackDecorator(new ClassicBike()));
        assertEquals(5.0, bike.getCost(), 0.01); // 3 + 1,5 + 0,5
    }

    @Test
    public void testAccessoriesWorkOnElectricBike() {
        Vehicule bike = new BasketDecorator(new ElectricBike());
        assertEquals(5.5, bike.getCost(), 0.01); // 5 + 0,5
    }

    @Test
    public void testSimpleBikeCostsLessThanBikeWithBasket() {
        assertTrue(new ClassicBike().getCost() < new BasketDecorator(new ClassicBike()).getCost());
    }

    @Test
    public void testOrderOfAccessoriesDoesNotChangeCost() {
        Vehicule a = new BasketDecorator(new LuggageRackDecorator(new ClassicBike()));
        Vehicule b = new LuggageRackDecorator(new BasketDecorator(new ClassicBike()));
        assertEquals(a.getCost(), b.getCost(), 0.01);
    }

    // ----- le véhicule décoré se comporte comme le véhicule -----

    @Test
    public void testDecoratedVehiculeStartsAvailable() {
        Vehicule bike = new BasketDecorator(new ClassicBike());
        assertTrue(bike.isAvailable());
        assertTrue(bike.getState() instanceof AvailableState);
    }

    @Test
    public void testRentAndPark() {
        Vehicule bike = new BasketDecorator(new ClassicBike());

        bike.rent();
        assertTrue(bike.getState() instanceof RentedState);
        assertFalse(bike.isAvailable());

        bike.park();
        assertTrue(bike.getState() instanceof AvailableState);
        assertEquals(1, bike.getNbLocations());
    }

    @Test
    public void testDecoratedVehiculeGoesOutOfService() {
        Vehicule bike = new BasketDecorator(new LuggageRackDecorator(new ClassicBike()));
        for (int i = 0; i < Vehicule.MAX_LOCATIONS; i++) {
            bike.rent();
            bike.park();
        }
        assertTrue(bike.isOutOfService());
        assertTrue(bike.getState() instanceof OutOfServiceState);
        assertThrows(IllegalStateException.class, () -> bike.rent());
    }

    @Test
    public void testRepairDecoratedVehicule() {
        Vehicule bike = new BasketDecorator(new ClassicBike());
        for (int i = 0; i < Vehicule.MAX_LOCATIONS; i++) {
            bike.rent();
            bike.park();
        }
        bike.repair();
        assertTrue(bike.isAvailable());
        assertEquals(0, bike.getNbLocations());
    }

    @Test
    public void testStealDecoratedVehicule() {
        Vehicule bike = new LuggageRackDecorator(new ClassicBike());
        bike.steal();
        assertTrue(bike.getState() instanceof StolenState);
    }

    @Test
    public void testDecoratorAndInnerVehiculeShareTheSameState() {
        Vehicule inner = new ClassicBike();
        Vehicule decorated = new BasketDecorator(inner);
        decorated.rent();
        assertTrue(inner.getState() instanceof RentedState);
    }

    // ----- dans une station, avec un utilisateur -----

    @Test
    public void testStationKeepsTheDecoratedVehicule() throws Exception {
        Station station = new Station(10);
        Vehicule bike = new BasketDecorator(new ClassicBike());
        station.addVehicule(bike);
        assertSame(bike, station.takeVehicule());
    }

    @Test
    public void testUserPaysTheAccessories() throws Exception {
        Station station = new Station(10);
        station.addVehicule(new BasketDecorator(new LuggageRackDecorator(new ClassicBike()))); // 5
        User user = new User("Alice", 10);

        user.rentVehicule(station);

        assertEquals(5.0, user.getAccountBalance(), 0.01);
    }

    @Test
    public void testUserCannotRentIfAccessoriesAreTooExpensive() {
        Station station = new Station(10);
        try {
            station.addVehicule(new BasketDecorator(new LuggageRackDecorator(new ClassicBike()))); // 5
        } catch (Exception e) {
            fail();
        }
        User user = new User("Bob", 4); // assez pour un vélo simple (3), pas pour celui-ci (5)

        assertThrows(exceptions.CannotAffordVehiculeException.class, () -> user.rentVehicule(station));
        assertEquals(4.0, user.getAccountBalance(), 0.01);
    }

    @Test
    public void testOutOfServiceDecoratedVehiculeCannotBeTaken() throws Exception {
        Station station = new Station(10);
        Vehicule bike = new BasketDecorator(new ClassicBike());
        for (int i = 0; i < Vehicule.MAX_LOCATIONS; i++) {
            bike.rent();
            bike.park();
        }
        station.addVehicule(bike);
        assertThrows(exceptions.NoVehiculeException.class, () -> station.takeVehicule());
    }
}
