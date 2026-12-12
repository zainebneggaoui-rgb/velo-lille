package vehicules_states;

import vehicules.Vehicule;

/**
 * L'état d'un véhicule (pattern State).
 * Par défaut, une action est refusée : chaque état n'autorise que ses propres actions.
 */
public abstract class VehiculeState {

    protected Vehicule vehicule;

    protected VehiculeState(Vehicule vehicule) {
        this.vehicule = vehicule;
    }

    /** Un utilisateur loue le véhicule. */
    public void rent() {
        throw refused("loué");
    }

    /** Un utilisateur rend le véhicule dans une station. */
    public void park() {
        throw refused("rendu");
    }

    /** Le réparateur répare le véhicule. */
    public void repair() {
        throw refused("réparé");
    }

    /** Quelqu'un vole le véhicule. */
    public void steal() {
        throw refused("volé");
    }

    private IllegalStateException refused(String action) {
        return new IllegalStateException(
                "Ce véhicule ne peut pas être " + action + " : " + getClass().getSimpleName());
    }
}
