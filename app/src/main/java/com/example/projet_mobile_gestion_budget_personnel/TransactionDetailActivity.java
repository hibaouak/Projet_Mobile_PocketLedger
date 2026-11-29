package com.example.projet_mobile_gestion_budget_personnel;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class TransactionDetailActivity extends AppCompatActivity {

    private long transactionId = -1;

    private final ActivityResultLauncher<Intent> editLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    setResult(RESULT_OK);
                    finish();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_transaction_detail);

        Intent i = getIntent();
        transactionId = i.getLongExtra(Navigator.EXTRA_ID, -1);
        String title = i.getStringExtra(Navigator.EXTRA_TITLE);
        double amount = i.getDoubleExtra(Navigator.EXTRA_AMOUNT, 0);
        boolean isExpense = i.getBooleanExtra(Navigator.EXTRA_IS_EXPENSE, true);
        String category = i.getStringExtra(Navigator.EXTRA_CATEGORY);
        String date = i.getStringExtra(Navigator.EXTRA_DATE);
        String time = i.getStringExtra(Navigator.EXTRA_TIME);
        boolean recurring = i.getBooleanExtra(Navigator.EXTRA_RECURRING, false);

        String currency = getSharedPreferences(SettingsActivity.PREFS, Context.MODE_PRIVATE)
                .getString("currency", "MAD");

        ((TextView) findViewById(R.id.tvType)).setText(isExpense ? "Dépense" : "Revenu");
        ((TextView) findViewById(R.id.tvAmount)).setText(String.format(Locale.FRANCE,
                "%s%.2f %s", isExpense ? "-" : "+", Math.abs(amount), currency));
        ((TextView) findViewById(R.id.tvTitleValue)).setText(valueOrDash(title));
        ((TextView) findViewById(R.id.tvCategoryValue)).setText(valueOrDash(category));
        ((TextView) findViewById(R.id.tvDateValue)).setText(valueOrDash(date));
        ((TextView) findViewById(R.id.tvTimeValue)).setText(valueOrDash(time));
        ((TextView) findViewById(R.id.tvRecurringValue)).setText(
                recurring ? "Chaque mois" : "Ponctuelle");

        findViewById(R.id.btnEdit).setOnClickListener(v -> {
            // Même formulaire que l'ajout, prérempli avec les extras reçus
            Intent edit = Navigator.intentFor(this, Navigator.ADD_TRANSACTION);
            if (edit == null) return;
            edit.putExtras(getIntent());
            editLauncher.launch(edit);
        });

        findViewById(R.id.btnDelete).setOnClickListener(v -> confirmDelete());
    }

    private String valueOrDash(String s) {
        return (s == null || s.isEmpty()) ? "-" : s;
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer la transaction")
                .setMessage("Cette action est définitive.")
                .setPositiveButton("Supprimer", (d, w) -> {
                    // TODO : supprimer la transaction transactionId dans la base de données du projet
                    Toast.makeText(this, "Transaction supprimée", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}
