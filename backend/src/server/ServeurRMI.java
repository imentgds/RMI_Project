package server;

import common.IGestionStocks;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Point d'entrée du serveur RMI.
 *
 * Démarrage :
 *   javac -d out src/common/*.java src/server/*.java
 *   java -cp out server.ServeurRMI
 *
 * Par défaut : port 1099 (registre RMI standard).
 * Surcharger via la propriété système : -Drmi.port=1234
 */
public class ServeurRMI {

    private static final int PORT_DEFAUT = 1099;
    private static final String NOM_SERVICE = "GestionStocks";

    public static void main(String[] args) {
        int port = Integer.parseInt(
                System.getProperty("rmi.port", String.valueOf(PORT_DEFAUT)));

        try {
            // 1. Instancier l'objet distant
            GestionStocksImpl service = new GestionStocksImpl();

            // 2. Créer (ou localiser) le registre RMI sur le port choisi
            Registry registry = LocateRegistry.createRegistry(port);

            // 3. Lier le service dans le registre
            registry.rebind(NOM_SERVICE, service);

            System.out.println("╔══════════════════════════════════════════╗");
            System.out.println("║   Serveur RMI — Gestion Stocks v1.0      ║");
            System.out.println("╠══════════════════════════════════════════╣");
            System.out.printf ("║  Service : %-31s║%n", NOM_SERVICE);
            System.out.printf ("║  Port    : %-31d║%n", port);
            System.out.println("╠══════════════════════════════════════════╣");
            System.out.println("║  Prêt à recevoir les connexions clients  ║");
            System.out.println("╚══════════════════════════════════════════╝");

        } catch (Exception e) {
            System.err.println("ERREUR démarrage serveur : " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}