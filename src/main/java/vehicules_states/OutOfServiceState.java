package vehicules_states;

import vehicules.Vehicule;

/** Le véhicule est en panne : on peut seulement le réparer. */
public class OutOfServiceState extends VehiculeState {

    public OutOfServiceState(Vehicule vehicule) {
        super(vehicule);
    }

    /** Après la réparation, le véhicule est comme neuf. */
    @Override
    public void repair() {
        vehicule.resetNbLocations();
        vehicule.setState(new AvailableState(vehicule));
    }
}
