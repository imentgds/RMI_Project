package server;

import common.IAuthentification;
import common.IGestionStocks;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ServeurRMI {
    private static final Logger logger = Logger.getLogger(ServeurRMI.class.getName());

    public static void main(String[] args) {
        try {
            // Création de l'objet distant
            IGestionStocks gestionStocks = new GestionStocksImpl();
            IAuthentification authentification = new AuthentificationImpl();

            // Démarrage du registre RMI sur le port 1099
            Registry registry = LocateRegistry.createRegistry(1099);

            // Publication de l'objet distant
            registry.rebind("GestionStocks", gestionStocks);
            registry.rebind("Authentification", authentification);

            logger.info("Serveur RMI démarré sur le port 1099");
            logger.info("Service GestionStocks publié");

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erreur lors du démarrage du serveur", e);
        }
    }
}