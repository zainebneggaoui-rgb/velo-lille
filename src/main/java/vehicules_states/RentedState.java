package vehicules_states;

import vehicules.Vehicule;

/** Le véhicule est loué : on peut seulement le rendre. */
public class RentedState extends VehiculeState {

    public RentedState(Vehicule vehicule) {
        super(vehicule);
    }

    /** On compte une location de plus ; si c'est la dernière, le véhicule passe hors service. */
    @Override
    public void park() {
        vehicule.incrementLocation();
        if (vehicule.hasReachedMaxLocations()) {
            vehicule.setState(new OutOfServiceState(vehicule));
        } else {
            vehicule.setState(new AvailableState(vehicule));
        }
    }
}
