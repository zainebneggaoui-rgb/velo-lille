package vehicules;

import vehicules_states.AvailableState;
import vehicules_states.OutOfServiceState;
import vehicules_states.VehiculeState;

/**
 * Un véhicule en libre service (vélo, trottinette...).
 * Il compte ses locations et devient hors service quand il en a trop fait.
 * Ce qu'il peut faire dépend de son état (pattern State).
 */
public abstract class Vehicule {

    /** Nombre de locations avant la mise hors service. */
    public static final int MAX_LOCATIONS = 3;

    private VehiculeState state;
    private int nbLocations;

    public Vehicule() {
        this.state = new AvailableState(this);
        this.nbLocations = 0;
    }

    /** Prix d'une location. Chaque type de véhicule donne le sien. */
    public abstract double getCost();

    public VehiculeState getState() {
        return state;
    }

    /** Utilisé par les états pour changer l'état du véhicule. */
    public void setState(VehiculeState state) {
        this.state = state;
    }

    public int getNbLocations() {
        return nbLocations;
    }

    public void incrementLocation() {
        nbLocations++;
    }

    public void resetNbLocations() {
        nbLocations = 0;
    }

    public boolean hasReachedMaxLocations() {
        return nbLocations >= MAX_LOCATIONS;
    }

    public boolean isAvailable() {
        return state instanceof AvailableState;
    }

    public boolean isOutOfService() {
        return state instanceof OutOfServiceState;
    }

    // Ces quatre actions sont décidées par l'état courant.

    public void rent() {
        state.rent();
    }

    public void park() {
        state.park();
    }

    public void repair() {
        state.repair();
    }

    public void steal() {
        state.steal();
    }
}
