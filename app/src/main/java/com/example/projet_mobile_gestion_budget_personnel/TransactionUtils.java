/*
 * Projet : PocketLedger
 * Fichier : TransactionUtils.java
 * Description : Outils d’affichage (montant, date, heure) et de calcul des périodes (jour, mois)
 * Responsable(s) :
 * - Toute l’équipe
 */
package com.example.projet_mobile_gestion_budget_personnel;

import android.content.Context;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class TransactionUtils {

    private TransactionUtils() { }

    /** Aujourd'hui à 00:00. */
    public static Calendar debutDuJour() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c;
    }

    /** Le premier jour du mois de la date donnée, à 00:00. */
    public static Calendar debutDuMois(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        c.set(c.get(Calendar.YEAR), c.get(Calendar.MONTH), 1, 0, 0, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c;
    }

    /** Devise choisie dans l'écran Paramètres (affichage seulement, sans conversion). */
    public static String devise(Context context) {
        return context.getSharedPreferences(SettingsActivity.PREFS, Context.MODE_PRIVATE)
                .getString("currency", "MAD");
    }

    /** Icône qui correspond à la catégorie. */
    public static int iconeCategorie(String categorie) {
        if (categorie == null) return R.drawable.ic_cat_autre;
        switch (categorie) {
            case "Alimentation": return R.drawable.ic_cat_alimentation;
            case "Transport":    return R.drawable.ic_cat_transport;
            case "Logement":     return R.drawable.ic_cat_logement;
            case "Factures":     return R.drawable.ic_cat_factures;
            case "Loisirs":      return R.drawable.ic_cat_loisirs;
            case "Santé":        return R.drawable.ic_cat_sante;
            case "Salaire":      return R.drawable.ic_cat_salaire;
            case "Épargne":      return R.drawable.ic_cat_epargne;
            default:             return R.drawable.ic_cat_autre;
        }
    }

    /** Exemple : 150000 devient « 1 500,00 MAD » ; avecSigne ajoute + ou - devant le montant. */
    public static String formaterMontant(Context context, long centimes, boolean avecSigne) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRANCE);
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        String texte = format.format(BigDecimal.valueOf(Math.abs(centimes), 2)) + " " + devise(context);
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