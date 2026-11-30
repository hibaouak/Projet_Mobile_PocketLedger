package com.example.projet_mobile_gestion_budget_personnel;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.NumberFormat;
import java.util.Locale;

/*
 * Projet : PocketLedger
 * Rôle : Gérer les budgets mensuels par catégorie
 * Responsable : Fatima Ouhsaine Ou Ichou
 */
public class BudgetActivity extends AppCompatActivity {

    private final String[] categories = {"Alimentation", "Transport", "Logement"};
    private final int[] depenses = {300, 200, 300};
    private double[] budgets = {500, 350, 800};

    private final NumberFormat formatMontant = NumberFormat.getNumberInstance(Locale.FRANCE);

    private Spinner spinner;
    private EditText montant;
    private ProgressBar progression;
    private TextView total;
    private TextView categorie;
    private TextView depense;
    private TextView utilisation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets barres = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(barres.left, barres.top, barres.right, barres.bottom);
            return insets;
        });

        if (savedInstanceState != null) {
            double[] budgetsSauvegardes = savedInstanceState.getDoubleArray("budgets");
            if (budgetsSauvegardes != null) {
                budgets = budgetsSauvegardes;
            }
        }

        formatMontant.setMinimumFractionDigits(2);
        formatMontant.setMaximumFractionDigits(2);

        spinner = findViewById(R.id.spinnerBudgetCategory);
        montant = findViewById(R.id.editBudgetAmount);
        progression = findViewById(R.id.progressBudget);
        total = findViewById(R.id.txtBudgetTotal);
        categorie = findViewById(R.id.txtBudgetCategory);
        depense = findViewById(R.id.txtBudgetSpent);
        utilisation = findViewById(R.id.txtBudgetUsage);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                montant.setError(null);
                montant.setHint("Ex. " + formatMontant.format(budgets[position]));
                afficherBudget(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        findViewById(R.id.btnBudgetBack).setOnClickListener(view -> finish());
        findViewById(R.id.btnSaveBudget).setOnClickListener(view -> enregistrerBudget());
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putDoubleArray("budgets", budgets);
        super.onSaveInstanceState(outState);
    }

    private void enregistrerBudget() {
        String saisie = montant.getText().toString().trim().replace(',', '.');

        if (!saisie.matches("[0-9]+(\\.[0-9]{1,2})?")) {
            montant.setError("Saisissez un montant avec deux décimales au maximum.");
            return;
        }

        double budget = Double.parseDouble(saisie);
        if (budget <= 0 || Double.isInfinite(budget)) {
            montant.setError("Saisissez un montant supérieur à zéro.");
            return;
        }

        int position = spinner.getSelectedItemPosition();
        budgets[position] = budget;
        afficherBudget(position);

        if (depenses[position] > budget) {
            new AlertDialog.Builder(this)
                    .setTitle("Budget dépassé")
                    .setMessage("Les dépenses dépassent le budget de "
                            + enMad(depenses[position] - budget) + ".")
                    .setPositiveButton("OK", null)
                    .show();
        }
    }

    private void afficherBudget(int position) {
        double budget = budgets[position];
        int depenseActuelle = depenses[position];
        long pourcentage = Math.round(depenseActuelle / budget * 100);
        double reste = budget - depenseActuelle;

        total.setText(enMad(budget));
        categorie.setText(categories[position]);
        depense.setText(enMad(depenseActuelle) + " / " + enMad(budget));
        progression.setProgress((int) Math.min(pourcentage, 100));

        String bilan = reste >= 0
                ? "Reste : " + enMad(reste)
                : "Dépassement : " + enMad(-reste);
        utilisation.setText(pourcentage + " % utilisé · " + bilan);
    }

    private String enMad(double valeur) {
        return formatMontant.format(valeur) + " MAD";
    }
}