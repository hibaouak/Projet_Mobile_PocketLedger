package com.example.projet_mobile_gestion_budget_personnel;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    private TextView txtSolde, txtRevenus, txtDepenses, txtMois, txtListeVide;
    private ArrayAdapter<BudgetData.Transaction> adapter;
    private String username;

    private final NumberFormat formatMontant =
            NumberFormat.getNumberInstance(Locale.FRANCE);

    private final SimpleDateFormat formatDate =
            new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        formatMontant.setMinimumFractionDigits(2);
        formatMontant.setMaximumFractionDigits(2);

        Toolbar toolbar = findViewById(R.id.toolbarDashboard);
        ListView liste = findViewById(R.id.listTransactions);
        LinearLayout header = findViewById(R.id.headerDashboard);

        TextView txtBienvenue = header.findViewById(R.id.txtBienvenue);
        txtSolde = header.findViewById(R.id.txtSolde);
        txtRevenus = header.findViewById(R.id.txtRevenus);
        txtDepenses = header.findViewById(R.id.txtDepenses);
        txtMois = header.findViewById(R.id.txtMois);
        txtListeVide = header.findViewById(R.id.txtListeVide);

        username = getIntent().getStringExtra("username");
        if (username != null && !username.trim().isEmpty()) {
            txtBienvenue.setText("Bienvenue, " + username.trim());
        }

        // Faire défiler la carte et les transactions ensemble.
        ((ViewGroup) header.getParent()).removeView(header);
        liste.addHeaderView(header, null, false);

        // Une ligne Android standard sur deux niveaux :
        // titre de la transaction, puis montant et date.
        adapter = new ArrayAdapter<BudgetData.Transaction>(
                liste.getContext(),
                android.R.layout.simple_list_item_2,
                android.R.id.text1,
                new ArrayList<>()) {

            @Override
            public View getView(int position, View ligne, ViewGroup parent) {
                View vue = super.getView(position, ligne, parent);
                BudgetData.Transaction t = getItem(position);

                TextView titre = vue.findViewById(android.R.id.text1);
                TextView detail = vue.findViewById(android.R.id.text2);

                titre.setText(t.titre);
                String signe = t.montantCentimes > 0 ? "+" : "";
                detail.setText(signe + montant(t.montantCentimes)
                        + "   ·   " + formatDate.format(new Date(t.date)));

                return vue;
            }
        };

        liste.setAdapter(adapter);

        liste.setOnItemClickListener((parent, vue, position, id) -> {
            Object element = parent.getItemAtPosition(position);
            if (element instanceof BudgetData.Transaction) {
                afficherDetail((BudgetData.Transaction) element);
            }
        });

        header.findViewById(R.id.btnAjouter).setOnClickListener(v ->
                ouvrirEcran("AddTransactionActivity", "mode", "ajout"));

        header.findViewById(R.id.btnBudgets).setOnClickListener(v ->
                ouvrirEcran("BudgetActivity", "mois", moisCourant()));

        header.findViewById(R.id.btnVoirTout).setOnClickListener(v ->
                ouvrirEcran("TransactionListActivity", "filtre", "tous"));

        toolbar.getMenu().add(0, 1, 0, "Statistiques");
        toolbar.getMenu().add(0, 2, 1, "Paramètres");

        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == 1) {
                ouvrirEcran("StatsActivity", "mois", moisCourant());
                return true;
            }
            if (item.getItemId() == 2) {
                ouvrirEcran("SettingsActivity", "username", username);
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualiserDashboard();
    }

    private void actualiserDashboard() {
        long solde = 0;
        long revenus = 0;
        long depenses = 0;

        Calendar maintenant = Calendar.getInstance();
        Calendar dateTransaction = Calendar.getInstance();

        for (BudgetData.Transaction t : BudgetData.transactions) {
            solde += t.montantCentimes;
            dateTransaction.setTimeInMillis(t.date);

            boolean memeMois =
                    dateTransaction.get(Calendar.YEAR) == maintenant.get(Calendar.YEAR)
                            && dateTransaction.get(Calendar.MONTH) == maintenant.get(Calendar.MONTH);

            if (memeMois) {
                if (t.montantCentimes >= 0) {
                    revenus += t.montantCentimes;
                } else {
                    depenses -= t.montantCentimes;
                }
            }
        }

        String mois = new SimpleDateFormat("MMMM yyyy", Locale.FRANCE)
                .format(maintenant.getTime());

        txtMois.setText("Résumé du mois · " + mois);
        txtSolde.setText(montant(solde));
        txtRevenus.setText(montant(revenus));
        txtDepenses.setText(montant(depenses));

        // Afficher les cinq opérations les plus récentes.
        ArrayList<BudgetData.Transaction> recentes =
                new ArrayList<>(BudgetData.transactions);

        Collections.sort(recentes, (a, b) -> Long.compare(b.date, a.date));

        adapter.clear();
        adapter.addAll(recentes.subList(0, Math.min(5, recentes.size())));
        txtListeVide.setVisibility(recentes.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void afficherDetail(BudgetData.Transaction t) {
        String message = "Montant : " + montant(t.montantCentimes)
                + "\nCatégorie : " + t.categorie
                + "\nDate : " + formatDate.format(new Date(t.date));

        new AlertDialog.Builder(this)
                .setTitle(t.titre)
                .setMessage(message)
                .setPositiveButton("Fermer", null)
                .show();
    }

    private String montant(long centimes) {
        return formatMontant.format(BigDecimal.valueOf(centimes, 2)) + " MAD";
    }

    private String moisCourant() {
        return new SimpleDateFormat("yyyy-MM", Locale.ROOT).format(new Date());
    }

    private void ouvrirEcran(String classe, String cle, String valeur) {
        Intent intent = new Intent();
        intent.setClassName(this, DashboardActivity.class.getPackage().getName()
                + "." + classe);
        intent.putExtra(cle, valeur);

        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this,
                    "Cet écran n’est pas encore intégré au projet.",
                    Toast.LENGTH_SHORT).show();
        }
    }
}