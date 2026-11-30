/*
 * Projet : PocketLedger
 * Fichier : TransactionUtils.java
 * Description : Outils d’affichage (montant, date, heure) et récurrence des transactions, pour F3 et F4 (sans modifier BudgetData)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.example.projet_mobile_gestion_budget_personnel;

import com.example.projet_mobile_gestion_budget_personnel.BudgetData.Transaction;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.IdentityHashMap;
import java.util.Locale;
import java.util.Set;

public final class TransactionUtils {

    public static final String DEVISE = "MAD";

    /**
     * Transactions marquées « récurrentes ». La classe Transaction n’a pas ce champ :
     * on garde donc la liste ici, en comparant les objets eux-mêmes (pas leur contenu).
     */
    private static final Set<Transaction> RECURRENTES =
            Collections.newSetFromMap(new IdentityHashMap<Transaction, Boolean>());

    private TransactionUtils() { }

    public static boolean estRecurrente(Transaction t) {
        return RECURRENTES.contains(t);
    }

    public static void definirRecurrente(Transaction t, boolean recurrente) {
        if (recurrente) {
            RECURRENTES.add(t);
        } else {
            RECURRENTES.remove(t);
        }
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
}