package stations;

import exceptions.NoVehiculeException;
import exceptions.StationFullException;
import vehicules.Vehicule;

import java.util.ArrayList;
import java.util.List;

/**
 * Une station de location : un identifiant unique et entre 10 et 20 emplacements.
 */
public class Station {

    public static final int MIN_CAPACITY = 10;
    public static final int MAX_CAPACITY = 20;

    /** Compteur pour donner un identifiant différent à chaque station. */
    private static int nextId = 1;

    private final int id;
    private final List<Spot> spots = new ArrayList<>();

    /** Celui qui est prévenu des retraits et des dépôts (peut être null). */
    private StationObserver observer;

    public Station(int capacity) {
        if (capacity < MIN_CAPACITY || capacity > MAX_CAPACITY) {
            throw new IllegalArgumentException(
                    "La capacité doit être entre " + MIN_CAPACITY + " et " + MAX_CAPACITY);
        }
        this.id = nextId++;
        for (int i = 0; i < capacity; i++) {
            spots.add(new Spot());
        }
    }

    public int getId() {
        return id;
    }

    public void addObserver(StationObserver observer) {
        this.observer = observer;
    }

    public int getCapacity() {
        return spots.size();
    }

    public int getNbOccupiedSpots() {
        int count = 0;
        for (Spot spot : spots) {
            if (spot.isTaken()) {
                count++;
            }
        }
        return count;
    }

    public int getNbEmptySpots() {
        return getCapacity() - getNbOccupiedSpots();
    }

    public boolean isEmpty() {
        return getNbOccupiedSpots() == 0;
    }

    public boolean isFull() {
        return getNbEmptySpots() == 0;
    }

    /** Ajoute un véhicule disponible dans un emplacement vide (par exemple au départ). */
    public void addVehicule(Vehicule v) throws StationFullException {
        Spot free = findEmptySpot();
        if (free == null) {
            throw new StationFullException("La station " + id + " est pleine");
        }
        free.park(v);
    }

    /** Le premier véhicule qu'on peut retirer (sans le retirer), ou null s'il n'y en a pas. */
    public Vehicule getFirstAvailableVehicule() {
        Spot spot = findAvailableSpot();
        if (spot == null) {
            return null;
        }
        return spot.getVehicule();
    }

    /**
     * Un utilisateur retire un véhicule : on prend le premier véhicule disponible
     * (un véhicule hors service ne peut pas être retiré) et on le passe à "loué".
     */
    public Vehicule takeVehicule() throws NoVehiculeException {
        Spot spot = findAvailableSpot();
        if (spot == null) {
            throw new NoVehiculeException("Aucun véhicule disponible à la station " + id);
        }
        Vehicule v = spot.remove();
        v.rent();
        if (observer != null) {
            observer.vehiculeTaken(v);
        }
        return v;
    }

    /** Un utilisateur rend un véhicule loué : il est gardé dans un emplacement vide. */
    public void returnVehicule(Vehicule v) throws StationFullException {
        Spot free = findEmptySpot();
        if (free == null) {
            throw new StationFullException("La station " + id + " est pleine");
        }
        v.park(); // compte la location (et peut le mettre hors service)
        free.park(v);
        if (observer != null) {
            observer.vehiculeReturned(v);
        }
    }

    private Spot findAvailableSpot() {
        for (Spot spot : spots) {
            if (spot.isTaken() && spot.getVehicule().isAvailable()) {
                return spot;
            }
        }
        return null;
    }

    private Spot findEmptySpot() {
        for (Spot spot : spots) {
            if (!spot.isTaken()) {
                return spot;
            }
        }
        return null;
    }
}
