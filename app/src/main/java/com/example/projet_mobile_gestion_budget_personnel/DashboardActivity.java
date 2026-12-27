package com.example.projet_mobile_gestion_budget_personnel;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/*
 * Projet : PocketLedger
 * Fichier : DashboardActivity.java
 * Rôle : F2 : solde, résumé du mois et 5 dernières transactions (SimpleCursorAdapter)
 * Responsable : Hiba
 */
public class DashboardActivity extends AppCompatActivity {

    private TextView txtBienvenue, txtSolde, txtRevenus, txtDepenses, txtMois, txtListeVide;
    private SimpleCursorAdapter adapter;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_dashboard);
        Navigator.installerBarre(this, Navigator.DASHBOARD);

        databaseHelper = new DatabaseHelper(this);

        Toolbar toolbar = findViewById(R.id.toolbarDashboard);
        Navigator.ajusterEntete(toolbar);

        ListView liste = findViewById(R.id.listTransactions);
        LinearLayout header = findViewById(R.id.headerDashboard);

        txtBienvenue = header.findViewById(R.id.txtBienvenue);
        txtSolde = header.findViewById(R.id.txtSolde);
        txtRevenus = header.findViewById(R.id.txtRevenus);
        txtDepenses = header.findViewById(R.id.txtDepenses);
        txtMois = header.findViewById(R.id.txtMois);
        txtListeVide = header.findViewById(R.id.txtListeVide);

        // Faire défiler la carte et les transactions ensemble.
        ((ViewGroup) header.getParent()).removeView(header);
        liste.addHeaderView(header, null, false);

        // Cursor -> SimpleCursorAdapter -> ListView : colonnes (from) vers vues (to).
        String[] from = {"categorie", "titre", "categorie", "date", "montantCentimes", "recurrente"};
        int[] to = {R.id.imageCategorie, R.id.textTitre, R.id.textCategorie,
                R.id.textDate, R.id.textMontant, R.id.textRecurrente};
        adapter = new SimpleCursorAdapter(this, R.layout.item_transaction_list, null, from, to, 0);
        adapter.setViewBinder(this::mettreEnForme);
        liste.setAdapter(adapter);

        // id = colonne _id du Cursor (et non la position : la liste a un en-tête).
        liste.setOnItemClickListener((parent, vue, position, id) -> {
            if (id > 0) {
                Intent intent = new Intent(this, TransactionDetailActivity.class);
                intent.putExtra(Navigator.EXTRA_ID, id);
                startActivity(intent);
            }
        });

        header.findViewById(R.id.btnAjouter).setOnClickListener(v -> {
            Intent intent = new Intent(this, AddTransactionActivity.class);
            intent.putExtra(AddTransactionActivity.EXTRA_MODE, AddTransactionActivity.MODE_AJOUT);
            startActivity(intent);
        });
        header.findViewById(R.id.btnBudgets).setOnClickListener(v ->
                Navigator.open(this, Navigator.BUDGET));
        header.findViewById(R.id.btnVoirTout).setOnClickListener(v ->
                Navigator.open(this, Navigator.TRANSACTION_LIST));

        toolbar.getMenu().add(0, 1, 0, "Statistiques");
        toolbar.getMenu().add(0, 2, 1, "Paramètres");
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 1) {
                Navigator.open(this, Navigator.STATS);
                return true;
            }
            if (item.getItemId() == 2) {
                Navigator.open(this, Navigator.SETTINGS);
                return true;
            }
            return false;
        });
    }

    /** À l'ouverture et à chaque retour : relire la base. */
    @Override
    protected void onResume() {
        super.onResume();
        afficherNom();
        actualiserDashboard();
    }

    @Override
    protected void onDestroy() {
        if (adapter != null) adapter.changeCursor(null);
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
    }

    /**
     * SimpleCursorAdapter copie les valeurs telles quelles. Ici, on met en forme l'icône,
     * la date, le montant et la récurrence. true = « j'ai rempli cette vue ».
     */
    private boolean mettreEnForme(View vue, Cursor c, int colonne) {
        int id = vue.getId();
        if (id == R.id.imageCategorie) {
            ((ImageView) vue).setImageResource(TransactionUtils.iconeCategorie(c.getString(colonne)));
            return true;
        }
        if (id == R.id.textDate) {
            ((TextView) vue).setText(TransactionUtils.formaterDate(c.getLong(colonne)));
            return true;
        }
        if (id == R.id.textMontant) {
            long centimes = c.getLong(colonne);
            TextView texte = (TextView) vue;
            texte.setText(TransactionUtils.formaterMontant(this, centimes, true));
            texte.setTextColor(ContextCompat.getColor(this,
                    centimes > 0 ? R.color.pl_income : R.color.pl_expense));
            return true;
        }
        if (id == R.id.textRecurrente) {
            vue.setVisibility(c.getInt(colonne) == 1 ? View.VISIBLE : View.GONE);
            return true;
        }
        return false;   // titre et catégorie : affichage normal
    }

    /** Nom choisi dans Paramètres, sinon nom reçu de l'écran de connexion. */
    private void afficherNom() {
        String nom = getSharedPreferences(SettingsActivity.PREFS, MODE_PRIVATE)
                .getString("user_name", "");
        if (nom.isEmpty() && getIntent().getStringExtra("username") != null) {
            nom = getIntent().getStringExtra("username");
        }
        txtBienvenue.setText(nom.isEmpty() ? "Bienvenue" : "Bienvenue, " + nom);
    }

    private void actualiserDashboard() {
        long maintenant = System.currentTimeMillis();
        Calendar debut = TransactionUtils.debutDuMois(maintenant);
        Calendar fin = TransactionUtils.debutDuMois(maintenant);
        fin.add(Calendar.MONTH, 1);

        long solde = databaseHelper.solde();
        long revenus = databaseHelper.totalRevenus(debut.getTimeInMillis(), fin.getTimeInMillis());
        long depenses = databaseHelper.totalDepenses(debut.getTimeInMillis(), fin.getTimeInMillis());

        txtMois.setText("Résumé du mois · "
                + new SimpleDateFormat("MMMM yyyy", Locale.FRANCE).format(new Date(maintenant)));
        txtSolde.setText(TransactionUtils.formaterMontant(this, solde, solde < 0));
        txtRevenus.setText(TransactionUtils.formaterMontant(this, revenus, false));
        txtDepenses.setText(TransactionUtils.formaterMontant(this, depenses, false));

        // changeCursor() affiche le nouveau résultat et ferme l'ancien Cursor.
        adapter.changeCursor(databaseHelper.dernieresTransactions());
        txtListeVide.setVisibility(adapter.getCount() == 0 ? View.VISIBLE : View.GONE);
    }
}
