package vehicules_states;

import vehicules.Vehicule;

/** Le véhicule est garé dans une station : on peut le louer ou le voler. */
public class AvailableState extends VehiculeState {

    public AvailableState(Vehicule vehicule) {
        super(vehicule);
    }

    @Override
    public void rent() {
        vehicule.setState(new RentedState(vehicule));
    }

    @Override
    public void steal() {
        vehicule.setState(new StolenState(vehicule));
    }
}
