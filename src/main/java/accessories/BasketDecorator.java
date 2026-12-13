package accessories;

import vehicules.Vehicule;

/** Ajoute un panier au véhicule : +0,5 sur le prix. */
public class BasketDecorator extends AccessoryDecorator {

    public BasketDecorator(Vehicule vehicule) {
        super(vehicule);
    }

    @Override
    public double getCost() {
        return decoratedVehicule.getCost() + 0.5;
    }
}
