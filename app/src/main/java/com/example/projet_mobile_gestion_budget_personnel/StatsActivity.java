package com.example.projet_mobile_gestion_budget_personnel;

import android.os.Bundle;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DateFormat;
import java.text.NumberFormat;
import java.util.Date;
import java.util.Locale;

/*
 * Projet : PocketLedger
 * Fichier : StatsActivity.java
 * Rôle : Afficher les statistiques du jour
 * Responsable : Fatima Ouhsaine Ou Ichou
 */
public class StatsActivity extends AppCompatActivity {

    private final NumberFormat formatMontant =
            NumberFormat.getNumberInstance(Locale.FRANCE);
    private final NumberFormat formatPart =
            NumberFormat.getPercentInstance(Locale.FRANCE);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets barres = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(barres.left, barres.top, barres.right, barres.bottom);
            return insets;
        });

        formatMontant.setMinimumFractionDigits(2);
        formatMontant.setMaximumFractionDigits(2);
        formatPart.setMaximumFractionDigits(1);

        TextView dateJour = findViewById(R.id.txtStatsDate);
        dateJour.setText(DateFormat.getDateInstance(DateFormat.LONG, Locale.FRANCE)
                .format(new Date()));

        findViewById(R.id.btnStatsBack).setOnClickListener(view -> finish());
        afficherStatistiquesDuJour();
    }

    private void afficherStatistiquesDuJour() {
        // Données de démonstration du TP1.
        String[] categories = {"Alimentation", "Transport", "Logement"};
        int[] depenses = {300, 200, 300};
        int revenus = 2000;

        int totalDepenses = 0;
        for (int montant : depenses) {
            totalDepenses += montant;
        }

        int solde = revenus - totalDepenses;
        TextView texteSolde = findViewById(R.id.txtStatsBalance);
        TextView texteRevenus = findViewById(R.id.txtStatsIncome);
        TextView texteDepenses = findViewById(R.id.txtStatsExpenses);

        texteSolde.setText((solde > 0 ? "+" : "") + enMad(solde));
        texteRevenus.setText("Revenus · " + enMad(revenus));
        texteDepenses.setText("Dépenses · " + enMad(totalDepenses));

        TableLayout tableau = findViewById(R.id.tableStatsCategories);
        ajouterLigne(tableau, "Catégorie", "Montant", "Part", true);

        for (int i = 0; i < categories.length; i++) {
            double part = totalDepenses == 0 ? 0 : (double) depenses[i] / totalDepenses;
            ajouterLigne(tableau, categories[i], enMad(depenses[i]),
                    formatPart.format(part), false);
        }
    }

    private void ajouterLigne(TableLayout tableau, String categorie,
                              String montant, String part, boolean enTete) {
        TableRow ligne = new TableRow(this);
        if (enTete) {
            ligne.setBackgroundColor(0xFFEFDFD2);
        }
        ligne.addView(creerCellule(categorie, Gravity.START, enTete));
        ligne.addView(creerCellule(montant, Gravity.END, enTete));
        ligne.addView(creerCellule(part, Gravity.END, enTete));
        tableau.addView(ligne);
    }

    private TextView creerCellule(String texte, int gravite, boolean enTete) {
        TextView cellule = new TextView(this);
        int espace = Math.round(6 * getResources().getDisplayMetrics().density);
        cellule.setText(texte);
        cellule.setTextColor(0xFF381421);
        cellule.setGravity(gravite);
        cellule.setPadding(espace, espace, espace, espace);
        if (enTete) {
            cellule.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return cellule;
    }

    private String enMad(int montant) {
        return formatMontant.format(montant) + " MAD";
    }
}