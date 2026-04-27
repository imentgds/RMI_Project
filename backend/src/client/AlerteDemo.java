package demo;

import common.Produit;
import server.StockService;

import java.util.List;
import java.util.Map;

import static demo.DemoUtils.*;

/**
 * ════════════════════════════════════════════════
 *  AlerteDemo — Démonstration des alertes de stock bas
 * ════════════════════════════════════════════════
 *
 * Fonctions testées :
 *   ✔ Alertes avec seuil bas  (seuil = 10)
 *   ✔ Alertes avec seuil moyen (seuil = 50)
 *   ✔ Alertes avec seuil élevé (seuil = 200)
 *   ✔ Affichage enrichi : nom du produit + stock total
 *
 * Prérequis : ProduitDemo, EntrepotDemo et StockDemo exécutés.
 *
 * Démarrage :
 *   java -cp out:lib/mysql-connector-j-*.jar demo.AlerteDemo
 */
public class AlerteDemo {

    public static void main(String[] args) {
        titre("AlerteDemo — Surveillance des Stocks Bas");

        try {
            StockService service = new StockService();

            // ── 1. Rappel des stocks actuels ──────────────────────────────
            section("1. Stocks actuels par entrepôt");
            for (String idE : new String[]{"E01", "E02", "E03"}) {
                System.out.printf("%n     ▸ Entrepôt %s :%n", idE);
                Map<String, Integer> stocks;
                try {
                    stocks = service.getStockEntrepot(idE);
                    if (stocks.isEmpty()) {
                        System.out.println("       (vide)");
                    } else {
                        stocks.forEach((p, q) ->
                            System.out.printf("       %-6s → %3d unités%n", p, q));
                    }
                } catch (Exception e) {
                    System.out.println("       Entrepôt non trouvé");
                }
            }

            // ── 2. Alertes avec différents seuils ─────────────────────────
            int[] seuils = { 10, 50, 150 };

            for (int seuil : seuils) {
                section("2. Alertes avec seuil = " + seuil + " unités (global)");
                List<String> alertes = service.alertesStockBas(seuil);

                if (alertes.isEmpty()) {
                    ok("Aucun produit sous le seuil de " + seuil + " unités.");
                } else {
                    System.out.printf("     %d produit(s) en alerte :%n%n", alertes.size());
                    ligne();
                    System.out.printf("     %-6s %-25s %10s %s%n",
                                      "ID", "Nom", "Stock total", "Statut");
                    ligne();

                    for (String idProduit : alertes) {
                        // Calcul du stock total toutes entrepôts
                        int stockTotal = 0;
                        try {
                            Map<String, Integer> repartition =
                                    service.getStockProduitTous(idProduit);
                            stockTotal = repartition.values().stream()
                                                    .mapToInt(Integer::intValue).sum();
                        } catch (Exception ignored) {}

                        // Nom du produit
                        String nom = idProduit;
                        try {
                            Produit p = service.getProduit(idProduit);
                            nom = p.getNom();
                        } catch (Exception ignored) {}

                        String niveau = stockTotal == 0
                            ? DemoUtils.ROUGE  + "RUPTURE !"  + DemoUtils.RESET
                            : DemoUtils.JAUNE  + "BAS"        + DemoUtils.RESET;

                        System.out.printf("     %-6s %-25s %6d unités  %s%n",
                                idProduit, nom, stockTotal, niveau);
                    }
                    ligne();
                }
            }

            // ── 3. Simulation de rupture ──────────────────────────────────
            section("3. Simulation — on vide P003 puis on relance l'alerte");

            // Vider tout le stock de P003 dans E02
            try {
                int stockP003 = service.getStock("E02", "P003");
                if (stockP003 > 0) {
                    service.sortieStock("E02", "P003", stockP003, "Simulation rupture stock");
                    alerte("P003 vidé de E02 : " + stockP003 + " unités sorties");
                }
            } catch (Exception e) {
                alerte("P003/E02 introuvable ou déjà vide : " + e.getMessage());
            }

            List<String> apresRupture = service.alertesStockBas(5);
            System.out.printf("%n     Produits en rupture (seuil=5) : ");
            if (apresRupture.isEmpty()) {
                System.out.println("aucun.");
            } else {
                apresRupture.forEach(id -> System.out.print(id + " "));
                System.out.println();
            }

            fin("AlerteDemo");

        } catch (Exception e) {
            System.err.println(DemoUtils.ROUGE + "\n  ERREUR FATALE : " + e.getMessage() + DemoUtils.RESET);
            e.printStackTrace();
        }
    }
}
