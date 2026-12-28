package com.example.projet_mobile_gestion_budget_personnel;

import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/*
 * Projet : PocketLedger
 * Fichier : StatsActivity.java
 * Rôle : F7 : afficher les statistiques du jour ou du mois
 * Responsable : Fatima Ouhsaine Ou Ichou
 */
public class StatsActivity extends AppCompatActivity {

    private static final int PERIODE_JOUR = 0;   // position dans le Spinner

    private final NumberFormat formatPart =
            NumberFormat.getPercentInstance(Locale.FRANCE);

    private Spinner spinnerPeriode;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_stats);
        Navigator.ajusterEntete(findViewById(R.id.entete));
        Navigator.installerBarre(this, Navigator.STATS);

        databaseHelper = new DatabaseHelper(this);
        formatPart.setMaximumFractionDigits(1);

        spinnerPeriode = findViewById(R.id.spinnerPeriode);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.periodes, R.layout.item_spinner);
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerPeriode.setAdapter(adapter);
        spinnerPeriode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                afficherStatistiques();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        findViewById(R.id.btnStatsBack).setOnClickListener(view -> finish());
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
    }

    private void afficherStatistiques() {
        boolean jour = spinnerPeriode.getSelectedItemPosition() == PERIODE_JOUR;
        long maintenant = System.currentTimeMillis();

        // Période : [debut, fin[
        Calendar debut = jour ? TransactionUtils.debutDuJour() : TransactionUtils.debutDuMois(maintenant);
        Calendar fin = (Calendar) debut.clone();
        fin.add(jour ? Calendar.DAY_OF_MONTH : Calendar.MONTH, 1);

        TextView titre = findViewById(R.id.txtStatsTitle);
        TextView date = findViewById(R.id.txtStatsDate);
        titre.setText(jour ? "Solde du jour" : "Solde du mois");
        date.setText(new SimpleDateFormat(jour ? "d MMMM yyyy" : "MMMM yyyy", Locale.FRANCE)
                .format(new Date(maintenant)));

        long revenus = databaseHelper.totalRevenus(debut.getTimeInMillis(), fin.getTimeInMillis());
        long depenses = databaseHelper.totalDepenses(debut.getTimeInMillis(), fin.getTimeInMillis());
        long solde = revenus - depenses;

        TextView texteSolde = findViewById(R.id.txtStatsBalance);
        TextView texteRevenus = findViewById(R.id.txtStatsIncome);
        TextView texteDepenses = findViewById(R.id.txtStatsExpenses);
        texteSolde.setText(TransactionUtils.formaterMontant(this, solde, true));
        texteRevenus.setText("Revenus · " + TransactionUtils.formaterMontant(this, revenus, false));
        texteDepenses.setText("Dépenses · " + TransactionUtils.formaterMontant(this, depenses, false));

        TableLayout tableau = findViewById(R.id.tableStatsCategories);
        tableau.removeAllViews();
        ajouterLigne(tableau, "Catégorie", "Montant", "Part", true);

        Cursor c = databaseHelper.depensesParCategorie(debut.getTimeInMillis(), fin.getTimeInMillis());
        while (c.moveToNext()) {
            long montant = c.getLong(c.getColumnIndexOrThrow("total"));
            ajouterLigne(tableau, c.getString(c.getColumnIndexOrThrow("categorie")),
                    TransactionUtils.formaterMontant(this, montant, false),
                    formatPart.format((double) montant / depenses), false);
        }
        c.close();

        if (depenses == 0) {
            ajouterLigne(tableau, "Aucune dépense", "", "", false);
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
}
