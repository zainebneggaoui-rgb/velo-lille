package main;

import accessories.BasketDecorator;
import accessories.LuggageRackDecorator;
import control.ControlCenter;
import control.User;
import stations.Station;
import vehicules.ClassicBike;
import vehicules.ElectricBike;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Petite simulation : a chaque tour, des utilisateurs louent ou rendent un velo au hasard.
 * Le centre de controle est prevenu tout seul grace a l'Observer.
 */
public class Main {

    private static final int NB_TOURS = 20;

    public static void main(String[] args) throws Exception {

        // Le meme hasard a chaque lancement : on peut rejouer la simulation
        Random random = new Random(42);

        // --- Le centre, les stations et les velos du depart ---
        ControlCenter center = new ControlCenter();
        List<Station> stations = new ArrayList<>();
        stations.add(new Station(10));
        stations.add(new Station(12));
        stations.add(new Station(15));
        for (Station s : stations) {
            center.addStation(s);
            // Des velos avec accessoires : ils coutent plus cher
            s.addVehicule(new BasketDecorator(new ClassicBike()));
            s.addVehicule(new LuggageRackDecorator(new ElectricBike()));
            for (int i = 0; i < 3; i++) {
                s.addVehicule(new ClassicBike());
                s.addVehicule(new ElectricBike());
            }
        }

        // --- Les utilisateurs ---
        List<User> users = new ArrayList<>();
        users.add(new User("Alice", 12));
        users.add(new User("Bob", 6));
        users.add(new User("Chloe", 20));
        users.add(new User("David", 4));
        users.add(new User("Emma", 9));

        afficherStations(stations);

        // --- La simulation ---
        for (int tour = 1; tour <= NB_TOURS; tour++) {
            System.out.println("\n===== Tour " + tour + " =====");

            int nbActions = 1 + random.nextInt(4); // entre 1 et 4 actions
            for (int i = 0; i < nbActions; i++) {
                User user = users.get(random.nextInt(users.size()));
                Station station = stations.get(random.nextInt(stations.size()));
                agir(user, station);
            }

            int repaired = center.sendRepairer();
            if (repaired > 0) {
                System.out.println("Le reparateur a repare " + repaired + " velo(s)");
            }
            afficherStations(stations);
        }

        System.out.println("\n===== Bilan =====");
        System.out.println("Locations : " + center.getNbRentals()
                + " | Retours : " + center.getNbReturns());
        for (User u : users) {
            System.out.println(u.getFullName() + " : " + u.getAccountBalance() + " euros");
        }
    }

    /** Un utilisateur sans velo en loue un, un utilisateur avec un velo le rend. */
    private static void agir(User user, Station station) {
        try {
            if (user.hasVehicule()) {
                user.returnVehicule(station);
                System.out.println(user.getFullName() + " rend son velo a la station " + station.getId());
            } else {
                user.rentVehicule(station);
                System.out.println(user.getFullName() + " loue un velo a la station " + station.getId()
                        + " (prix : " + user.getVehicule().getCost()
                        + ", solde : " + user.getAccountBalance() + ")");
            }
        } catch (exceptions.CannotAffordVehiculeException e) {
            user.addFunds(5);
            System.out.println(e.getMessage() + " -> recharge de 5 euros");
        } catch (Exception e) {
            System.out.println(user.getFullName() + " : " + e.getMessage());
        }
    }

    private static void afficherStations(List<Station> stations) {
        StringBuilder ligne = new StringBuilder("Stations :");
        for (Station s : stations) {
            ligne.append("  [").append(s.getId()).append(" : ")
                 .append(s.getNbOccupiedSpots()).append("/").append(s.getCapacity()).append("]");
        }
        System.out.println(ligne);
    }
}
