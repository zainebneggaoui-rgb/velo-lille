package vehicules_states;

import vehicules.Vehicule;

/** Le véhicule est volé : plus aucune action n'est possible. */
public class StolenState extends VehiculeState {

    public StolenState(Vehicule vehicule) {
        super(vehicule);
    }
}
