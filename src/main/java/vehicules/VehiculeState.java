package vehicules;

/** Les états possibles d'un véhicule. */
public enum VehiculeState {
    AVAILABLE,      // garé dans une station, prêt à être loué
    RENTED,         // loué par un utilisateur
    OUT_OF_SERVICE, // trop utilisé, attend une réparation
    STOLEN          // volé : il ne revient jamais
}
