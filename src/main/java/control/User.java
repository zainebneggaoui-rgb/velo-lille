package control;

import exceptions.AlreadyHasVehiculeException;
import exceptions.CannotAffordVehiculeException;
import exceptions.NoVehiculeException;
import exceptions.StationFullException;
import stations.Station;
import vehicules.Vehicule;

/**
 * Un utilisateur : il a un nom, de l'argent, et il peut louer un seul véhicule à la fois.
 */
public class User {

    /** Compteur pour donner un identifiant différent à chaque utilisateur. */
    private static int nextId = 1;

    private final int id;
    private final String fullName;
    private double accountBalance;
    private Vehicule vehicule;

    public User(String fullName, double accountBalance) {
        this.id = nextId++;
        this.fullName = fullName;
        this.accountBalance = accountBalance;
    }

    public int getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public double getAccountBalance() {
        return accountBalance;
    }

    public Vehicule getVehicule() {
        return vehicule;
    }

    public boolean hasVehicule() {
        return vehicule != null;
    }

    public void addFunds(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Le montant ajouté doit être positif");
        }
        accountBalance += amount;
    }

    public boolean canAfford(Vehicule v) {
        return accountBalance >= v.getCost();
    }

    /**
     * Loue un véhicule dans la station.
     * On vérifie l'argent AVANT de retirer le véhicule : si l'utilisateur
     * n'a pas assez, rien ne change dans la station.
     */
    public void rentVehicule(Station station)
            throws AlreadyHasVehiculeException, NoVehiculeException, CannotAffordVehiculeException {
        if (hasVehicule()) {
            throw new AlreadyHasVehiculeException(fullName + " a déjà un véhicule");
        }
        Vehicule available = station.getFirstAvailableVehicule();
        if (available == null) {
            throw new NoVehiculeException("Aucun véhicule disponible à la station " + station.getId());
        }
        if (!canAfford(available)) {
            throw new CannotAffordVehiculeException(fullName + " n'a pas assez d'argent");
        }
        vehicule = station.takeVehicule();
        accountBalance -= vehicule.getCost();
    }

    /** Rend le véhicule dans la station. Si elle est pleine, l'utilisateur le garde. */
    public void returnVehicule(Station station) throws NoVehiculeException, StationFullException {
        if (!hasVehicule()) {
            throw new NoVehiculeException(fullName + " n'a pas de véhicule à rendre");
        }
        station.returnVehicule(vehicule);
        vehicule = null;
    }
}
