package exceptions;

/** Levée quand un utilisateur veut louer un véhicule alors qu'il en a déjà un. */
public class AlreadyHasVehiculeException extends Exception {

    public AlreadyHasVehiculeException(String message) {
        super(message);
    }
}
