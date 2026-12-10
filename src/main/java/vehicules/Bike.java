package vehicules;

/** Un vélo. Prix de base : 3. */
public abstract class Bike extends Vehicule {

    @Override
    public double getCost() {
        return 3;
    }
}
