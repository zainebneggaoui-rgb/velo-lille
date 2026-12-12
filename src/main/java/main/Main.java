package main;

import control.ControlCenter;
import exceptions.NoVehiculeException;
import exceptions.StationFullException;
import stations.Station;
import vehicules.ClassicBike;
import vehicules.ElectricBike;
import vehicules.Vehicule;

/**
 * Petit programme pour voir le systeme en action.
 * Pour l'instant le centre de controle n'est pas encore prevenu automatiquement :
 * on l'appelle nous-memes apres chaque retrait et chaque depot.
 */
public class Main {

    public static void main(String[] args) throws Exception {

        // --- 1. On cree le centre et deux stations avec quelques velos ---
        ControlCenter center = new ControlCenter();
        Station s1 = new Station(10);
        Station s2 = new Station(12);
        for (int i = 0; i < 5; i++) {
            s1.addVehicule(new ClassicBike());
            s2.addVehicule(new ElectricBike());
        }
        System.out.println("== Depart ==");
        afficher(s1);
        afficher(s2);

        // --- 2. Un velo est loue puis rendu 3 fois : il devient hors service ---
        System.out.println("\n== Un velo est loue 3 fois ==");
        Vehicule bike = null;
        for (int i = 1; i <= 3; i++) {
            bike = s1.takeVehicule();
            center.vehiculeTaken(bike);
            System.out.println("Location " + i + " : etat = " + nomEtat(bike));
            s1.returnVehicule(bike);
            center.vehiculeReturned(bike);
            System.out.println("   rendu     : etat = " + nomEtat(bike)
                    + " (locations : " + bike.getNbLocations() + ")");
        }
        System.out.println("Velos a reparer selon le centre : " + center.getVehiculesToRepair().size());

        // --- 3. Le velo hors service ne peut plus etre retire ---
        System.out.println("\n== Retrait suivant ==");
        Vehicule next = s1.takeVehicule();
        System.out.println("On obtient un autre velo : " + (next != bike));
        s1.returnVehicule(next);

        // --- 4. Le reparateur passe ---
        System.out.println("\n== Le reparateur passe ==");
        int repaired = center.sendRepairer();
        System.out.println("Velos repares : " + repaired + " | etat = " + nomEtat(bike)
                + " (locations : " + bike.getNbLocations() + ")");

        // --- 5. Les cas d'erreur ---
        System.out.println("\n== Cas d'erreur ==");
        Station empty = new Station(10);
        try {
            empty.takeVehicule();
        } catch (NoVehiculeException e) {
            System.out.println("Station vide : " + e.getMessage());
        }

        Station full = new Station(10);
        for (int i = 0; i < 10; i++) {
            full.addVehicule(new ClassicBike());
        }
        Vehicule rented = s2.takeVehicule();
        try {
            full.returnVehicule(rented);
        } catch (StationFullException e) {
            System.out.println("Station pleine : " + e.getMessage());
        }

        System.out.println("\n== Bilan du centre ==");
        System.out.println("Locations : " + center.getNbRentals()
                + " | Retours : " + center.getNbReturns());
    }

    private static void afficher(Station s) {
        System.out.println("Station " + s.getId() + " : "
                + s.getNbOccupiedSpots() + "/" + s.getCapacity() + " velos");
    }

    private static String nomEtat(Vehicule v) {
        return v.getState().getClass().getSimpleName();
    }
}
