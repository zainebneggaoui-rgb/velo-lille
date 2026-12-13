package accessories;

import vehicules.Vehicule;

/** Ajoute un porte-bagages au véhicule : +1,5 sur le prix. */
public class LuggageRackDecorator extends AccessoryDecorator {

    public LuggageRackDecorator(Vehicule vehicule) {
        super(vehicule);
    }

    @Override
    public double getCost() {
        return decoratedVehicule.getCost() + 1.5;
    }
}
