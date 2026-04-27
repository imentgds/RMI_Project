package demo;

import common.MouvementStock;
import server.StockService;

import java.util.List;

import static demo.DemoUtils.*;

/**
 * ════════════════════════════════════════════════
 *  HistoriqueDemo — Démonstration de l'historique des mouvements
 * ════════════════════════════════════════════════
 *
 * Fonctions testées :
 *   ✔ Historique complet d'un entrepôt
 *   ✔ Historique d'un produit (tous entrepôts)
 *   ✔ Filtrage par type de mouvement (ENTREE / SORTIE / TRANSFERT)
 *   ✔ Comptage et totaux par type
 *
 * Prérequis : ProduitDemo, EntrepotDemo, StockDemo et TransfertDemo exécutés.
 *
 * Démarrage :
 *   java -cp out:lib/mysql-connector-j-*.jar demo.HistoriqueDemo
 */
public class HistoriqueDemo {

    public static void main(String[] args) {
        titre("HistoriqueDemo — Historique des Mouvements de Stock");

        try {
            StockService service = new StockService();

            // ── 1. Historique d'un entrepôt ───────────────────────────────
            for (String idE : new String[]{"E01", "E02"}) {
                section("1. Historique complet — Entrepôt " + idE);
                List<MouvementStock> mouvs = service.getHistoriqueEntrepot(idE);
                afficherHistorique(mouvs);
                resumerMouvements(mouvs);
            }

            // ── 2. Historique d'un produit (tous entrepôts) ───────────────
            for (String idP : new String[]{"P001", "P004"}) {
                section("2. Historique complet — Produit " + idP + " (tous entrepôts)");
                List<MouvementStock> mouvs = service.getHistoriqueProduit(idP);
                afficherHistorique(mouvs);
                resumerMouvements(mouvs);
            }

            // ── 3. Entrepôt inexistant (erreur attendue) ──────────────────
            section("3. Historique d'un entrepôt inexistant (doit échouer)");
            try {
                service.getHistoriqueEntrepot("E99");
                alerte("Aucune erreur levée — comportement inattendu !");
            } catch (Exception e) {
                erreurAttendue(e.getMessage());
            }

            // ── 4. Produit inexistant (erreur attendue) ───────────────────
            section("4. Historique d'un produit inexistant (doit échouer)");
            try {
                service.getHistoriqueProduit("P999");
                alerte("Aucune erreur levée — comportement inattendu !");
            } catch (Exception e) {
                erreurAttendue(e.getMessage());
            }

            fin("HistoriqueDemo");

        } catch (Exception e) {
            System.err.println(DemoUtils.ROUGE + "\n  ERREUR FATALE : " + e.getMessage() + DemoUtils.RESET);
            e.printStackTrace();
        }
    }

    /** Affiche le tableau des mouvements. */
    private static void afficherHistorique(List<MouvementStock> mouvs) {
        if (mouvs.isEmpty()) {
            System.out.println("     (aucun mouvement enregistré)");
            return;
        }
        ligne();
        System.out.printf("     %-20s %-5s %-5s %-10s %5s  %s%n",
                "Date/Heure", "Entrepôt", "Produit", "Type", "Qté", "Note");
        ligne();
        for (MouvementStock m : mouvs) {
            String type = switch (m.getType()) {
                case ENTREE    -> DemoUtils.VERT  + "ENTREE   " + DemoUtils.RESET;
                case SORTIE    -> DemoUtils.ROUGE + "SORTIE   " + DemoUtils.RESET;
                case TRANSFERT -> DemoUtils.CYAN  + "TRANSFERT" + DemoUtils.RESET;
            };
            System.out.printf("     %-20s %-5s  %-5s  %s  %4d  %s%n",
                    m.getDateHeure().toString().substring(0, 19),
                    m.getIdEntrepot(),
                    m.getIdProduit(),
                    type,
                    m.getQuantite(),
                    m.getNote() != null ? m.getNote() : "");
        }
        ligne();
    }

    /** Affiche un résumé statistique des mouvements. */
    private static void resumerMouvements(List<MouvementStock> mouvs) {
        long nbEntrees    = mouvs.stream().filter(m -> m.getType() == MouvementStock.TypeMouvement.ENTREE).count();
        long nbSorties    = mouvs.stream().filter(m -> m.getType() == MouvementStock.TypeMouvement.SORTIE).count();
        long nbTransferts = mouvs.stream().filter(m -> m.getType() == MouvementStock.TypeMouvement.TRANSFERT).count();

        int totalEntree   = mouvs.stream().filter(m -> m.getType() == MouvementStock.TypeMouvement.ENTREE)
                                  .mapToInt(MouvementStock::getQuantite).sum();
        int totalSortie   = mouvs.stream().filter(m -> m.getType() == MouvementStock.TypeMouvement.SORTIE)
                                  .mapToInt(MouvementStock::getQuantite).sum();

        System.out.printf("     Résumé : %d mouvement(s) au total%n", mouvs.size());
        System.out.printf("       " + DemoUtils.VERT  + "ENTRÉES    : %2d opérations  (+%d unités)%n" + DemoUtils.RESET,
                nbEntrees, totalEntree);
        System.out.printf("       " + DemoUtils.ROUGE + "SORTIES    : %2d opérations  (-%d unités)%n" + DemoUtils.RESET,
                nbSorties, totalSortie);
        System.out.printf("       " + DemoUtils.CYAN  + "TRANSFERTS : %2d opérations%n"               + DemoUtils.RESET,
                nbTransferts);
    }
}
