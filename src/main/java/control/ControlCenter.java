package control;

import stations.Station;
import stations.StationObserver;
import vehicules.Vehicule;

import java.util.ArrayList;
import java.util.List;

/**
 * Le centre de contrôle : il est prévenu à chaque location et à chaque dépôt.
 * Quand un véhicule rendu est hors service, il le note pour envoyer un réparateur.
 */
public class ControlCenter implements StationObserver {

    private int nbRentals;
    private int nbReturns;
    private final List<Vehicule> vehiculesToRepair = new ArrayList<>();
    private final List<Station> stations = new ArrayList<>();

    /** Le centre surveille cette station : il sera prévenu de tout ce qui s'y passe. */
    public void addStation(Station station) {
        stations.add(station);
        station.addObserver(this);
    }

    public List<Station> getStations() {
        return stations;
    }

    /** Appelé quand un utilisateur loue un véhicule. */
    @Override
    public void vehiculeTaken(Vehicule v) {
        nbRentals++;
    }

    /** Appelé quand un utilisateur rend un véhicule. */
    @Override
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
