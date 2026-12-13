package exceptions;

/** Levée quand un utilisateur n'a pas assez d'argent pour louer un véhicule. */
public class CannotAffordVehiculeException extends Exception {

    public CannotAffordVehiculeException(String message) {
        super(message);
    }
}
