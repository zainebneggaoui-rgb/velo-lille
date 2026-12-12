package stations;

import vehicules.Vehicule;

/** Un emplacement d'une station : il contient un véhicule ou il est vide. */
public class Spot {

    private Vehicule vehicule;

    public boolean isTaken() {
        return vehicule != null;
    }

    public Vehicule getVehicule() {
        return vehicule;
    }

    /** Gare un véhicule : l'emplacement doit être vide. */
    public void park(Vehicule v) {
        if (isTaken()) {
            throw new IllegalStateException("Cet emplacement est déjà occupé");
        }
        this.vehicule = v;
    }

    /** Retire le véhicule : l'emplacement doit être occupé. */
    public Vehicule remove() {
        if (!isTaken()) {
            throw new IllegalStateException("Cet emplacement est vide");
        }
        Vehicule v = this.vehicule;
        this.vehicule = null;
        return v;
    }
}
