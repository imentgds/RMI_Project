package demo;

import server.StockService;

import java.util.Map;

import static demo.DemoUtils.*;

/**
 * ════════════════════════════════════════════════
 *  TransfertDemo — Démonstration des transferts inter-entrepôts
 * ════════════════════════════════════════════════
 *
 * Fonctions testées :
 *   ✔ Transfert simple (source → destination)
 *   ✔ Transferts en chaîne (E01 → E02 → E03)
 *   ✔ Vue avant/après de chaque transfert
 *   ✔ Transfert impossible — stock insuffisant (erreur attendue)
 *   ✔ Transfert vers entrepôt inexistant (erreur attendue)
 *
 * Prérequis : ProduitDemo, EntrepotDemo et StockDemo exécutés.
 *
 * Démarrage :
 *   java -cp out:lib/mysql-connector-j-*.jar demo.TransfertDemo
 */
public class TransfertDemo {

    public static void main(String[] args) {
        titre("TransfertDemo — Transferts Inter-Entrepôts");

        try {
            StockService service = new StockService();

            // ── 1. Vue des stocks avant transferts ────────────────────────
            section("1. État des stocks P001 AVANT transferts");
            afficherRepartition(service, "P001");

            // ── 2. Transferts simples ─────────────────────────────────────
            section("2. Transferts simples");

            transferer(service, "E01", "E02", "P001", 10);
            transferer(service, "E03", "E01", "P001",  5);
            transferer(service, "E02", "E03", "P002",  20);

            // ── 3. Vue des stocks après transferts ────────────────────────
            section("3. État des stocks P001 APRÈS transferts");
            afficherRepartition(service, "P001");

            section("3b. État des stocks P002 APRÈS transferts");
            afficherRepartition(service, "P002");

            // ── 4. Transferts en chaîne (redistribution) ──────────────────
            section("4. Redistribution en chaîne P004 : E03 → E02 → E01");

            System.out.println("     Avant redistribution P004 :");
            afficherRepartition(service, "P004");

            transferer(service, "E03", "E02", "P004", 20);
            transferer(service, "E02", "E01", "P004", 10);

            System.out.println("     Après redistribution P004 :");
            afficherRepartition(service, "P004");

            // ── 5. Erreurs attendues ──────────────────────────────────────
            section("5. Transfert impossible — stock insuffisant (doit échouer)");
            try {
                service.transfererStock("E01", "E02", "P006", 9999);
                alerte("Aucune erreur levée — comportement inattendu !");
            } catch (Exception e) {
                erreurAttendue(e.getMessage());
            }

            section("6. Transfert vers entrepôt inexistant (doit échouer)");
            try {
                service.transfererStock("E01", "E99", "P001", 1);
                alerte("Aucune erreur levée — comportement inattendu !");
            } catch (Exception e) {
                erreurAttendue(e.getMessage());
            }

            section("7. Transfert avec produit inexistant (doit échouer)");
            try {
                service.transfererStock("E01", "E02", "P999", 1);
                alerte("Aucune erreur levée — comportement inattendu !");
            } catch (Exception e) {
                erreurAttendue(e.getMessage());
            }

            fin("TransfertDemo");

        } catch (Exception e) {
            System.err.println(DemoUtils.ROUGE + "\n  ERREUR FATALE : " + e.getMessage() + DemoUtils.RESET);
            e.printStackTrace();
        }
    }

    /** Effectue un transfert et affiche le résultat. */
    private static void transferer(StockService service,
                                   String src, String dest,
                                   String idProduit, int quantite) throws Exception {
        int avantSrc  = service.getStock(src,  idProduit);
        int avantDest = service.getStock(dest, idProduit);

        service.transfererStock(src, dest, idProduit, quantite);

        int apresSrc  = service.getStock(src,  idProduit);
        int apresDest = service.getStock(dest, idProduit);

        ok(String.format("TRANSFERT %s → %s | %s | %d unités",
                src, dest, idProduit, quantite));
        System.out.printf("          %-4s : %3d → %3d unités%n", src,  avantSrc,  apresSrc);
        System.out.printf("          %-4s : %3d → %3d unités%n", dest, avantDest, apresDest);
    }

    /** Affiche la répartition d'un produit dans tous les entrepôts. */
    private static void afficherRepartition(StockService service,
                                            String idProduit) throws Exception {
        Map<String, Integer> repartition = service.getStockProduitTous(idProduit);
        int total = 0;
        ligne();
        System.out.printf("     Produit %s :%n", idProduit);
        if (repartition.isEmpty()) {
            System.out.println("     (aucun stock)");
        } else {
            for (Map.Entry<String, Integer> e : repartition.entrySet()) {
                System.out.printf("       %-6s → %3d unités%n", e.getKey(), e.getValue());
                total += e.getValue();
            }
            System.out.printf("       %-6s → %3d unités (total)%n", "TOTAL", total);
        }
        ligne();
    }
}
