package vehicules;

/**
 * Un véhicule en libre service (vélo, trottinette...).
 * Il compte ses locations et devient hors service quand il en a trop fait.
 */
public abstract class Vehicule {

    /** Nombre de locations avant la mise hors service. */
    public static final int MAX_LOCATIONS = 3;

    private VehiculeState state;
    private int nbLocations;

    public Vehicule() {
        this.state = VehiculeState.AVAILABLE;
        this.nbLocations = 0;
    }

    /** Prix d'une location. Chaque type de véhicule donne le sien. */
    public abstract double getCost();

    public VehiculeState getState() {
        return state;
    }

    public int getNbLocations() {
        return nbLocations;
    }

    public boolean isAvailable() {
        return state == VehiculeState.AVAILABLE;
    }

    public boolean isOutOfService() {
        return state == VehiculeState.OUT_OF_SERVICE;
    }

    /** Un utilisateur loue le véhicule : il doit être disponible. */
    public void rent() {
        if (state != VehiculeState.AVAILABLE) {
            throw new IllegalStateException("Ce véhicule ne peut pas être loué : " + state);
        }
        state = VehiculeState.RENTED;
    }

    /**
     * Le véhicule est rendu dans une station.
     * On compte une location de plus ; au bout de MAX_LOCATIONS il passe hors service.
     */
    public void park() {
        if (state != VehiculeState.RENTED) {
            throw new IllegalStateException("Ce véhicule n'était pas loué : " + state);
        }
        nbLocations++;
        if (nbLocations >= MAX_LOCATIONS) {
            state = VehiculeState.OUT_OF_SERVICE;
        } else {
            state = VehiculeState.AVAILABLE;
        }
    }

    /** Après la réparation, le véhicule est comme neuf. */
    public void repair() {
        if (state != VehiculeState.OUT_OF_SERVICE) {
            throw new IllegalStateException("Ce véhicule n'est pas en panne : " + state);
        }
        nbLocations = 0;
        state = VehiculeState.AVAILABLE;
    }

    /** Un véhicule garé (disponible) peut être volé. */
    public void steal() {
        if (state != VehiculeState.AVAILABLE) {
            throw new IllegalStateException("Ce véhicule ne peut pas être volé : " + state);
        }
        state = VehiculeState.STOLEN;
    }
}
