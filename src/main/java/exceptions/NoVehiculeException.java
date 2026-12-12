package exceptions;

/** Levée quand on veut retirer un véhicule d'une station qui n'en a aucun de disponible. */
public class NoVehiculeException extends Exception {

    public NoVehiculeException(String message) {
        super(message);
    }
}
