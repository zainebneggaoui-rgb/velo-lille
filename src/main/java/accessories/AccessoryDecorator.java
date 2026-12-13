package accessories;

import vehicules.Vehicule;
import vehicules_states.VehiculeState;

/**
 * Un accessoire (panier, porte-bagages...) qui "enveloppe" un véhicule (pattern Decorator).
 * Il se comporte comme le véhicule qu'il enveloppe : tout est transmis au véhicule.
 * Seul le prix change, dans les classes qui héritent de celle-ci.
 */
public abstract class AccessoryDecorator extends Vehicule {

    /** Le véhicule enveloppé (un vélo, ou un autre accessoire). */
    protected Vehicule decoratedVehicule;

    public AccessoryDecorator(Vehicule decoratedVehicule) {
        this.decoratedVehicule = decoratedVehicule;
    }

    @Override
    public double getCost() {
        return decoratedVehicule.getCost();
    }

    @Override
    public VehiculeState getState() {
        return decoratedVehicule.getState();
    }

    @Override
    public void setState(VehiculeState state) {
        decoratedVehicule.setState(state);
    }

    @Override
    public int getNbLocations() {
        return decoratedVehicule.getNbLocations();
    }

    @Override
    public void incrementLocation() {
        decoratedVehicule.incrementLocation();
    }

    @Override
    public void resetNbLocations() {
        decoratedVehicule.resetNbLocations();
    }

    @Override
    public boolean hasReachedMaxLocations() {
        return decoratedVehicule.hasReachedMaxLocations();
    }

    @Override
    public boolean isAvailable() {
        return decoratedVehicule.isAvailable();
    }

    @Override
    public boolean isOutOfService() {
        return decoratedVehicule.isOutOfService();
    }

    @Override
    public void rent() {
        decoratedVehicule.rent();
    }

    @Override
    public void park() {
        decoratedVehicule.park();
    }

    @Override
    public void repair() {
        decoratedVehicule.repair();
    }

    @Override
    public void steal() {
        decoratedVehicule.steal();
    }
}
