package com.example.projet_mobile_gestion_budget_personnel;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/*
 * Projet : PocketLedger
 * Fichier : TransactionDetailActivity.java
 * Rôle : F5 : détail d'une transaction, modification et suppression
 * Responsable : Salma
 */
public class TransactionDetailActivity extends AppCompatActivity {

    private long transactionId = -1;
    private DatabaseHelper databaseHelper;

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
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_transaction_detail);
        Navigator.ajusterEntete(findViewById(R.id.entete));
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            v.setPadding(0, 0, 0, insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom);
            return insets;
        });

        findViewById(R.id.btnDetailBack).setOnClickListener(v -> finish());

        databaseHelper = new DatabaseHelper(this);
        transactionId = getIntent().getLongExtra(Navigator.EXTRA_ID, -1);

        BudgetData.Transaction t = databaseHelper.chercherTransaction(transactionId);
        if (t == null) {
            Toast.makeText(this, R.string.toast_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        afficher(t);

        findViewById(R.id.btnEdit).setOnClickListener(v -> {
            // Même formulaire que l'ajout, prérempli grâce à l'id
            Intent edit = Navigator.intentFor(this, Navigator.ADD_TRANSACTION);
            if (edit == null) return;
            edit.putExtra(AddTransactionActivity.EXTRA_MODE, AddTransactionActivity.MODE_MODIFICATION);
            edit.putExtra(Navigator.EXTRA_ID, transactionId);
            editLauncher.launch(edit);
        });

        findViewById(R.id.btnDelete).setOnClickListener(v -> confirmDelete());
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
    }

    private void afficher(BudgetData.Transaction t) {
        boolean isExpense = t.montantCentimes < 0;
        ((TextView) findViewById(R.id.tvType)).setText(isExpense ? "Dépense" : "Revenu");
        ((TextView) findViewById(R.id.tvAmount)).setText(
                TransactionUtils.formaterMontant(this, t.montantCentimes, true));
        ((TextView) findViewById(R.id.tvTitleValue)).setText(valueOrDash(t.titre));
        ((TextView) findViewById(R.id.tvCategoryValue)).setText(valueOrDash(t.categorie));
        ((TextView) findViewById(R.id.tvDateValue)).setText(TransactionUtils.formaterDate(t.date));
        ((TextView) findViewById(R.id.tvTimeValue)).setText(TransactionUtils.formaterHeure(t.date));
        ((TextView) findViewById(R.id.tvRecurringValue)).setText(
                t.recurrente ? "Chaque mois" : "Ponctuelle");
    }

    private String valueOrDash(String s) {
        return (s == null || s.isEmpty()) ? "-" : s;
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer la transaction")
                .setMessage("Cette action est définitive.")
                .setPositiveButton("Supprimer", (d, w) -> {
                    // DELETE : 0 ligne supprimée = échec
                    if (databaseHelper.supprimerTransaction(transactionId) == 0) {
                        Toast.makeText(this, R.string.toast_error, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Toast.makeText(this, "Transaction supprimée", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}
