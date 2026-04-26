package client;

import common.*;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;
import java.util.Map;

/**
 * Client RMI de démonstration — scénario complet multi-entrepôts.
 *
 * Démarrage (après avoir lancé ServeurRMI) :
 *   java -cp out client.ClientDemo [host] [port]
 *
 * Valeurs par défaut : localhost:1099
 */
public class ClientDemo {

    public static void main(String[] args) throws Exception {

        String host = args.length > 0 ? args[0] : "localhost";
        int    port = args.length > 1 ? Integer.parseInt(args[1]) : 1099;

        // ── Connexion au registre RMI ──────────────────────────────────────
        Registry registry = LocateRegistry.getRegistry(host, port);
        IGestionStocks service =
                (IGestionStocks) registry.lookup("GestionStocks");

        System.out.println("\n══════════════════════════════════════════════════");
        System.out.println("  CLIENT RMI — Démo gestion stocks multi-entrepôts");
        System.out.println("══════════════════════════════════════════════════\n");

        // ── 1. Créer des entrepôts ─────────────────────────────────────────
        section("1. Création des entrepôts");
        service.ajouterEntrepot("E01", "Entrepôt Nord",  "Lille");
        service.ajouterEntrepot("E02", "Entrepôt Sud",   "Marseille");
        service.ajouterEntrepot("E03", "Entrepôt Centre","Lyon");

        service.listerEntrepots().forEach(
                (id, nom) -> System.out.println("  ✔ " + id + " → " + nom));

        // ── 2. Créer des produits ──────────────────────────────────────────
        section("2. Création du catalogue produits");
        service.ajouterProduit(new Produit("P001", "Écran 27\"",   "Informatique", 349.90));
        service.ajouterProduit(new Produit("P002", "Clavier mécanique","Informatique", 89.50));
        service.ajouterProduit(new Produit("P003", "Chaise bureau","Mobilier",      199.00));
        service.ajouterProduit(new Produit("P004", "Casque audio", "Électronique",  129.00));

        service.listerProduits().forEach(p -> System.out.println("  ✔ " + p));

        // ── 3. Entrées de stock ────────────────────────────────────────────
        section("3. Entrées de stock (livraisons)");
        service.entreeStock("E01", "P001", 50,  "Livraison fournisseur A");
        service.entreeStock("E01", "P002", 200, "Livraison fournisseur B");
        service.entreeStock("E02", "P001", 30,  "Livraison fournisseur A");
        service.entreeStock("E02", "P003", 20,  "Livraison mobilier");
        service.entreeStock("E03", "P004", 80,  "Livraison électronique");
        service.entreeStock("E03", "P001", 10,  "Stock tampon");

        afficherStockEntrepot(service, "E01");
        afficherStockEntrepot(service, "E02");
        afficherStockEntrepot(service, "E03");

        // ── 4. Sorties de stock ────────────────────────────────────────────
        section("4. Sorties de stock (ventes)");
        service.sortieStock("E01", "P001", 12, "Commande client #1001");
        service.sortieStock("E01", "P002", 45, "Commande client #1002");
        service.sortieStock("E02", "P003",  5, "Commande client #1003");

        System.out.println("  Stock E01/P001 après vente : " +
                service.getStock("E01", "P001") + " unités");
        System.out.println("  Stock E01/P002 après vente : " +
                service.getStock("E01", "P002") + " unités");

        // ── 5. Transfert entre entrepôts ───────────────────────────────────
        section("5. Transfert E03 → E02 (P001 : 8 unités)");
        service.transfererStock("E03", "E02", "P001", 8);

        System.out.println("  Stock P001 dans tous les entrepôts :");
        service.getStockProduitTous("P001").forEach(
                (e, q) -> System.out.printf("    %s → %d unités%n", e, q));

        // ── 6. Alertes stock bas ───────────────────────────────────────────
        section("6. Alertes stock bas (seuil global = 15 unités)");
        List<String> alertes = service.alertesStockBas(15);
        if (alertes.isEmpty()) {
            System.out.println("  Aucune alerte.");
        } else {
            alertes.forEach(id -> System.out.println("  ⚠ Stock bas : " + id));
        }

        // ── 7. Historique ──────────────────────────────────────────────────
        section("7. Historique des mouvements — Entrepôt E01");
        service.getHistoriqueEntrepot("E01").forEach(
                m -> System.out.println("  " + m));

        section("7b. Historique du produit P001 (tous entrepôts)");
        service.getHistoriqueProduit("P001").forEach(
                m -> System.out.println("  " + m));

        // ── 8. Erreur intentionnelle (stock insuffisant) ───────────────────
        section("8. Test erreur — sortie dépassant le stock disponible");
        try {
            service.sortieStock("E03", "P001", 500, "Commande impossible");
        } catch (Exception ex) {
            System.out.println("  ✔ Exception correctement levée : " + ex.getMessage());
        }

        System.out.println("\n══════════════════════════════════════════════════");
        System.out.println("  Démo terminée avec succès.");
        System.out.println("══════════════════════════════════════════════════\n");
    }

    // ── Helpers d'affichage ────────────────────────────────────────────────

    private static void section(String titre) {
        System.out.println("\n── " + titre + " " + "─".repeat(Math.max(0, 50 - titre.length())));
    }

    private static void afficherStockEntrepot(IGestionStocks service,
                                              String idEntrepot) throws Exception {
        System.out.println("  ▸ Stock " + idEntrepot + " :");
        Map<String, Integer> stocks = service.getStockEntrepot(idEntrepot);
        if (stocks.isEmpty()) {
            System.out.println("    (vide)");
        } else {
            stocks.forEach((p, q) ->
                    System.out.printf("      %s → %d unités%n", p, q));
        }
    }
}