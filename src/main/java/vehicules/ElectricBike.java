package vehicules;

/** Un vélo électrique : 2 de plus qu'un vélo classique. */
public class ElectricBike extends Bike {

    @Override
    public double getCost() {
        return super.getCost() + 2;
    }
}
