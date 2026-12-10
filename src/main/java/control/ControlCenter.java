package control;

import vehicules.Vehicule;

import java.util.ArrayList;
import java.util.List;

/**
 * Le centre de contrôle : il est prévenu à chaque location et à chaque dépôt.
 * Quand un véhicule rendu est hors service, il le note pour envoyer un réparateur.
 */
public class ControlCenter {

    private int nbRentals;
    private int nbReturns;
    private final List<Vehicule> vehiculesToRepair = new ArrayList<>();

    /** Appelé quand un utilisateur loue un véhicule. */
    public void vehiculeTaken(Vehicule v) {
        nbRentals++;
    }

    /** Appelé quand un utilisateur rend un véhicule. */
    public void vehiculeReturned(Vehicule v) {
        nbReturns++;
        if (v.isOutOfService()) {
            vehiculesToRepair.add(v);
        }
    }

    /** Envoie le réparateur : tous les véhicules en panne sont réparés. */
    public int sendRepairer() {
        int nbRepaired = vehiculesToRepair.size();
        for (Vehicule v : vehiculesToRepair) {
            v.repair();
        }
        vehiculesToRepair.clear();
        return nbRepaired;
    }

    public int getNbRentals() {
        return nbRentals;
    }

    public int getNbReturns() {
        return nbReturns;
    }

    public List<Vehicule> getVehiculesToRepair() {
        return vehiculesToRepair;
    }
}
