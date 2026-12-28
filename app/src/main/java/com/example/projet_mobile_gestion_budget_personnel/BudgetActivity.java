package com.example.projet_mobile_gestion_budget_personnel;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.math.BigDecimal;
import java.util.Calendar;

/*
 * Projet : PocketLedger
 * Rôle : F6 : gérer les budgets mensuels par catégorie
 * Responsable : Fatima Ouhsaine Ou Ichou
 */
public class BudgetActivity extends AppCompatActivity {

    private static final long MAX_CENTIMES = 100_000_000_000L;   // un milliard

    private DatabaseHelper databaseHelper;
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
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_budget);
        Navigator.ajusterEntete(findViewById(R.id.entete));
        Navigator.installerBarre(this, Navigator.BUDGET);

        databaseHelper = new DatabaseHelper(this);

        spinner = findViewById(R.id.spinnerBudgetCategory);
        montant = findViewById(R.id.editBudgetAmount);
        progression = findViewById(R.id.progressBudget);
        total = findViewById(R.id.txtBudgetTotal);
        categorie = findViewById(R.id.txtBudgetCategory);
        depense = findViewById(R.id.txtBudgetSpent);
        utilisation = findViewById(R.id.txtBudgetUsage);

        TextView label = findViewById(R.id.labelBudgetMontant);
        label.setText("Montant du budget (" + TransactionUtils.devise(this) + ")");

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.categories_budget, R.layout.item_spinner);
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinner.setAdapter(adapter);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                montant.setError(null);
                afficherBudget();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        findViewById(R.id.btnBudgetBack).setOnClickListener(view -> finish());
        findViewById(R.id.btnSaveBudget).setOnClickListener(view -> enregistrerBudget());
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
    }

    private String categorieChoisie() {
        return String.valueOf(spinner.getSelectedItem());
    }

    /** SELECT : dépenses de la catégorie pendant le mois actuel, en centimes. */
    private long depensesDuMois(String nom) {
        Calendar debut = TransactionUtils.debutDuMois(System.currentTimeMillis());
        Calendar fin = TransactionUtils.debutDuMois(System.currentTimeMillis());
        fin.add(Calendar.MONTH, 1);
        return databaseHelper.depensesCategorie(nom,
                debut.getTimeInMillis(), fin.getTimeInMillis(), -1);
    }

    private void enregistrerBudget() {
        String saisie = montant.getText().toString().trim().replace(',', '.');

        if (!saisie.matches("[0-9]{1,12}(\\.[0-9]{1,2})?")) {
            montant.setError("Saisissez un montant avec deux décimales au maximum.");
            return;
        }

        long budget = new BigDecimal(saisie).movePointRight(2).longValue();
        if (budget <= 0 || budget > MAX_CENTIMES) {
            montant.setError("Saisissez un montant valide, supérieur à zéro.");
            return;
        }

        // UPDATE d'abord ; 0 ligne modifiée = la catégorie n'a pas encore de budget, donc INSERT.
        String nom = categorieChoisie();
        boolean ok = databaseHelper.modifierBudget(nom, budget) > 0
                || databaseHelper.ajouterBudget(nom, budget) != -1;
        if (!ok) {
            Toast.makeText(this, R.string.toast_error, Toast.LENGTH_SHORT).show();
            return;
        }
        montant.setText("");
        afficherBudget();
        Toast.makeText(this, "Budget enregistré", Toast.LENGTH_SHORT).show();

        long depassement = depensesDuMois(nom) - budget;
        if (depassement > 0) {
            new AlertDialog.Builder(this)
                    .setTitle("Budget dépassé")
                    .setMessage("Les dépenses dépassent le budget de "
                            + enDevise(depassement) + ".")
                    .setPositiveButton("OK", null)
                    .show();
        }
    }

    private void afficherBudget() {
        String nom = categorieChoisie();
        long budget = databaseHelper.chercherBudget(nom);
        long depenses = depensesDuMois(nom);

        categorie.setText(nom);
        total.setText(enDevise(budget));

        if (budget == 0) {
            montant.setHint("Ex. 500");
            depense.setText("Dépensé ce mois : " + enDevise(depenses));
            progression.setProgress(0);
            utilisation.setText("Aucun budget défini pour cette catégorie.");
            utilisation.setTextColor(ContextCompat.getColor(this, R.color.pl_text_input));
            return;
        }

        montant.setHint("Ex. " + BigDecimal.valueOf(budget, 2).toPlainString().replace('.', ','));
        long pourcentage = Math.round(depenses * 100.0 / budget);
        long reste = budget - depenses;

        depense.setText(enDevise(depenses) + " / " + enDevise(budget));
        progression.setProgress((int) Math.min(pourcentage, 100));
        // Barre rouge si le budget est dépassé, bordeaux sinon.
        progression.setProgressTintList(ColorStateList.valueOf(ContextCompat.getColor(this,
                reste < 0 ? R.color.pl_expense : R.color.pl_primary)));

        String bilan = reste >= 0
                ? "Reste : " + enDevise(reste)
                : "Dépassement : " + enDevise(-reste);
        utilisation.setText(pourcentage + " % utilisé · " + bilan);
        utilisation.setTextColor(ContextCompat.getColor(this,
                reste < 0 ? R.color.pl_expense : R.color.pl_text_input));
    }

    private String enDevise(long centimes) {
        return TransactionUtils.formaterMontant(this, centimes, false);
    }
}
