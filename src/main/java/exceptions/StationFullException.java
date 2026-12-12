package exceptions;

/** Levée quand on veut déposer un véhicule dans une station pleine. */
public class StationFullException extends Exception {

    public StationFullException(String message) {
        super(message);
    }
}
