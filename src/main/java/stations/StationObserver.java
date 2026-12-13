package stations;

import vehicules.Vehicule;

/**
 * Quelqu'un qui veut être prévenu de ce qui se passe dans une station
 * (par exemple le centre de contrôle).
 */
public interface StationObserver {

    /** Un véhicule vient d'être retiré d'une station. */
    void vehiculeTaken(Vehicule v);

    /** Un véhicule vient d'être rendu dans une station. */
    void vehiculeReturned(Vehicule v);
}
