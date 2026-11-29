/*
 * Projet : PocketLedger
 * Fichier : BudgetData.java
 * Description : Collection partagée des transactions fictives et méthodes d’affichage (PROPOSITION commune à valider avec Hiba)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.example.projet_mobile_gestion_budget_personnel;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Données fictives partagées par tous les écrans.
 * La collection reste en mémoire pendant l’exécution et repart de zéro si le processus redémarre.
 */
public final class BudgetData {

    public static final String DEVISE = "MAD";

    /** Collection unique utilisée par la liste, le formulaire, le détail, le dashboard, les budgets et les stats. */
    public static final ArrayList<Transaction> transactions = new ArrayList<>();

    private static long prochainId = 1;

    static {
        initialiserDonneesDemo();
    }

    private BudgetData() { }

    /** Fournit un nouvel identifiant stable pour une transaction. */
    public static synchronized long nouvelId() {
        return prochainId++;
    }

    /** Retourne la transaction portant cet identifiant, ou null si elle n’existe plus. */
    public static Transaction trouverParId(long id) {
        for (Transaction t : transactions) {
            if (t.getId() == id) {
                return t;
            }
        }
        return null;
    }

    /** Supprime la transaction portant cet identifiant. Retourne true si elle existait. */
    public static boolean supprimer(long id) {
        Transaction t = trouverParId(id);
        return t != null && transactions.remove(t);
    }

    /** Exemple : 150000 devient « 1 500,00 MAD » ; avecSigne ajoute + ou - devant le montant. */
    public static String formaterMontant(long centimes, boolean avecSigne) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRANCE);
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        String texte = format.format(BigDecimal.valueOf(Math.abs(centimes), 2)) + " " + DEVISE;
        if (avecSigne) {
            if (centimes > 0) {
                return "+" + texte;
            }
            if (centimes < 0) {
                return "-" + texte;
            }
        }
        return texte;
    }

    public static String formaterDate(long millis) {
        return new SimpleDateFormat("dd MMM yyyy", Locale.FRANCE).format(new Date(millis));
    }

    public static String formaterHeure(long millis) {
        return new SimpleDateFormat("HH:mm", Locale.FRANCE).format(new Date(millis));
    }

    // ------------------------------------------------------------------ données de démonstration

    /**
     * Jeu d’essai du guide du groupe : solde 1 950 MAD, revenus du mois 1 800 MAD, dépenses du mois 350 MAD,
     * avec 500 MAD d’économies du mois précédent. Les dates suivent le mois courant.
     */
    private static void initialiserDonneesDemo() {
        transactions.add(new Transaction(nouvelId(), "Salaire", "Salaire", 150000L, dateMoisCourant(1, 9, 0), true));
        transactions.add(new Transaction(nouvelId(), "Mission freelance", "Autre", 30000L, dateMoisCourant(2, 14, 30), false));
        transactions.add(new Transaction(nouvelId(), "Courses Marjane", "Alimentation", -15000L, dateMoisCourant(3, 18, 15), false));
        transactions.add(new Transaction(nouvelId(), "Recharge transport", "Transport", -10000L, dateMoisCourant(3, 8, 0), false));
        transactions.add(new Transaction(nouvelId(), "Abonnement internet", "Factures", -10000L, dateMoisCourant(2, 10, 0), true));
        transactions.add(new Transaction(nouvelId(), "Économies du mois dernier", "Épargne", 50000L, dateMoisPrecedent(15, 12, 0), false));
    }

    /** Jour du mois courant, ramené à aujourd’hui au maximum pour éviter une date future. */
    private static long dateMoisCourant(int jour, int heure, int minute) {
        Calendar c = Calendar.getInstance();
        int aujourdHui = c.get(Calendar.DAY_OF_MONTH);
        c.set(Calendar.DAY_OF_MONTH, Math.min(jour, aujourdHui));
        c.set(Calendar.HOUR_OF_DAY, heure);
        c.set(Calendar.MINUTE, minute);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }

    private static long dateMoisPrecedent(int jour, int heure, int minute) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.DAY_OF_MONTH, 1);   // évite un débordement (ex. 31 mars vers février)
        c.add(Calendar.MONTH, -1);
        c.set(Calendar.DAY_OF_MONTH, jour);
        c.set(Calendar.HOUR_OF_DAY, heure);
        c.set(Calendar.MINUTE, minute);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTimeInMillis();
    }
}
