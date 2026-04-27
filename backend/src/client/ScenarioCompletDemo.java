package demo;

import static demo.DemoUtils.*;

/**
 * ════════════════════════════════════════════════
 *  ScenarioCompletDemo — Scénario de bout en bout
 * ════════════════════════════════════════════════
 *
 * Exécute toutes les classes Demo dans l'ordre logique :
 *   1. EntrepotDemo
 *   2. ProduitDemo
 *   3. StockDemo
 *   4. TransfertDemo
 *   5. AlerteDemo
 *   6. HistoriqueDemo
 *
 * Pratique pour valider l'ensemble du système en un seul lancement.
 *
 * Démarrage :
 *   java -cp out:lib/mysql-connector-j-*.jar demo.ScenarioCompletDemo
 */
public class ScenarioCompletDemo {

    public static void main(String[] args) {

        System.out.println();
        System.out.println(BLANC + "╔══════════════════════════════════════════════════════╗" + RESET);
        System.out.println(BLANC + "║     SCÉNARIO COMPLET — Gestion Stocks RMI + MySQL    ║" + RESET);
        System.out.println(BLANC + "╚══════════════════════════════════════════════════════╝" + RESET);
        System.out.println();

        String[] etapes = {
            "1/6 EntrepotDemo",
            "2/6 ProduitDemo",
            "3/6 StockDemo",
            "4/6 TransfertDemo",
            "5/6 AlerteDemo",
            "6/6 HistoriqueDemo",
        };

        Runnable[] demos = {
            wrap(EntrepotDemo::main,   "EntrepotDemo"),
            wrap(ProduitDemo::main,    "ProduitDemo"),
            wrap(StockDemo::main,      "StockDemo"),
            wrap(TransfertDemo::main,  "TransfertDemo"),
            wrap(AlerteDemo::main,     "AlerteDemo"),
            wrap(HistoriqueDemo::main, "HistoriqueDemo"),
        };

        int reussis = 0;
        int echecs  = 0;

        for (int i = 0; i < demos.length; i++) {
            System.out.println();
            System.out.println(BLANC
                + "══════════════════════════════════════════════════════"
                + RESET);
            System.out.println(BLANC + "  Étape " + etapes[i] + RESET);
            System.out.println(BLANC
                + "══════════════════════════════════════════════════════"
                + RESET);
            try {
                demos[i].run();
                reussis++;
            } catch (Exception e) {
                System.err.println(ROUGE + "  ✘ Échec : " + e.getMessage() + RESET);
                echecs++;
            }
        }

        // ── Bilan final ───────────────────────────────────────────────────
        System.out.println();
        System.out.println(BLANC + "╔══════════════════════════════════════════════════════╗" + RESET);
        System.out.println(BLANC + "║  BILAN FINAL                                         ║" + RESET);
        System.out.println(BLANC + "╠══════════════════════════════════════════════════════╣" + RESET);
        System.out.printf (BLANC + "║  ✔ Réussis  : %-38d║%n" + RESET, reussis);
        System.out.printf (BLANC + "║  ✘ Échoués  : %-38d║%n" + RESET, echecs);
        System.out.println(BLANC + "╚══════════════════════════════════════════════════════╝" + RESET);
        System.out.println();
    }

    /** Encapsule un appel main(String[]) en Runnable sans argument. */
    @FunctionalInterface
    interface MainMethod { void run(String[] args) throws Exception; }

    private static Runnable wrap(MainMethod m, String nom) {
        return () -> {
            try { m.run(new String[0]); }
            catch (Exception e) { throw new RuntimeException(nom + " a échoué", e); }
        };
    }
}
