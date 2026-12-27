/*
 * Projet : PocketLedger
 * Fichier : AddTransactionActivity.java
 * Description : F4 : formulaire d’ajout et de modification d’une transaction (EditText, RadioButton, Spinner, CheckBox, DatePickerDialog, TimePickerDialog) avec cycle de vie
 * Responsable(s) :
 * - Fatima azzehra
 */
package com.example.projet_mobile_gestion_budget_personnel;

import com.example.projet_mobile_gestion_budget_personnel.BudgetData.Transaction;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Calendar;

public class AddTransactionActivity extends AppCompatActivity {

    private static final String TAG = "AddTransaction";

    // Clés et valeurs d’Intent convenues avec le groupe
    public static final String EXTRA_MODE = "mode";
    public static final String MODE_AJOUT = "ajout";
    public static final String MODE_MODIFICATION = "modification";

    private static final String STATE_DATE = "state_date_millis";

    private EditText editTitre;
    private EditText editMontant;
    private RadioButton radioDepense;
    private RadioButton radioRevenu;
    private Spinner spinnerCategorie;
    private TextView textDate;
    private TextView textHeure;
    private CheckBox checkRecurrente;

    /** Date et heure choisies : un seul objet, combiné avant l’enregistrement. */
    private final Calendar calendrier = Calendar.getInstance();

    private boolean modeModification;
    private Transaction aModifier;
    private DatabaseHelper databaseHelper;

    // ================================================================== cycle de vie

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate() - recréation après rotation : " + (savedInstanceState != null));

        databaseHelper = new DatabaseHelper(this);

        // Mode reçu par Intent : « ajout » (formulaire vide) ou « modification » (formulaire prérempli)
        String mode = getIntent().getStringExtra(EXTRA_MODE);
        modeModification = MODE_MODIFICATION.equals(mode);
        if (modeModification) {
            long id = getIntent().getLongExtra(Navigator.EXTRA_ID, -1);
            aModifier = databaseHelper.chercherTransaction(id);
            if (aModifier == null) {
                Toast.makeText(this, R.string.toast_not_found, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
        }

        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_add_transaction);

        Toolbar toolbar = findViewById(R.id.toolbar);
        TextView toolbarTitle = findViewById(R.id.toolbarTitle);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbarTitle.setText(modeModification ? R.string.title_edit_transaction : R.string.title_add_transaction);
        gererInsets(findViewById(R.id.main), toolbar);

        editTitre = findViewById(R.id.editTitre);
        editMontant = findViewById(R.id.editMontant);
        radioDepense = findViewById(R.id.radioDepense);
        radioRevenu = findViewById(R.id.radioRevenu);
        spinnerCategorie = findViewById(R.id.spinnerCategorie);
        textDate = findViewById(R.id.textDate);
        textHeure = findViewById(R.id.textHeure);
        checkRecurrente = findViewById(R.id.checkRecurrente);
        TextView labelMontant = findViewById(R.id.labelMontant);
        labelMontant.setText(getString(R.string.label_montant)
                + " (" + TransactionUtils.devise(this) + ")");
        TextView btnSave = findViewById(R.id.btnSave);
        View btnCancel = findViewById(R.id.btnCancel);

        ArrayAdapter<CharSequence> adapterCategories = ArrayAdapter.createFromResource(
                this, R.array.categories, R.layout.item_spinner);
        adapterCategories.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerCategorie.setAdapter(adapterCategories);

        btnSave.setText(modeModification ? R.string.btn_update : R.string.btn_save);

        // Premier affichage : on remplit le formulaire.
        // Après une rotation : Android restaure lui-même les champs, on récupère seulement la date et l’heure.
        if (savedInstanceState == null) {
            remplirFormulaire();
        } else {
            calendrier.setTimeInMillis(savedInstanceState.getLong(STATE_DATE, System.currentTimeMillis()));
            afficherDateHeure();
        }

        textDate.setOnClickListener(v -> choisirDate());
        textHeure.setOnClickListener(v -> choisirHeure());
        btnSave.setOnClickListener(v -> enregistrer());
        btnCancel.setOnClickListener(v -> finish());
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart() - l’écran devient visible");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume() - l’écran est interactif");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause() - l’écran perd le focus");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop() - l’écran n’est plus visible");
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
        Log.d(TAG, "onDestroy() - changement de configuration (rotation) : " + isChangingConfigurations());
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong(STATE_DATE, calendrier.getTimeInMillis());
        Log.d(TAG, "onSaveInstanceState() - date et heure sauvegardées avant la rotation");
    }

    // ================================================================== formulaire

    /** Préremplit les champs en modification, ou les remet à zéro pour un ajout. */
    private void remplirFormulaire() {
        if (modeModification && aModifier != null) {
            editTitre.setText(aModifier.titre);
            editMontant.setText(BigDecimal.valueOf(Math.abs(aModifier.montantCentimes), 2).toPlainString());
            if (aModifier.montantCentimes > 0) {
                radioRevenu.setChecked(true);
            } else {
                radioDepense.setChecked(true);
            }
            spinnerCategorie.setSelection(indexCategorie(aModifier.categorie));
            checkRecurrente.setChecked(aModifier.recurrente);
            calendrier.setTimeInMillis(aModifier.date);
        } else {
            editTitre.setText("");
            editMontant.setText("");
            radioDepense.setChecked(true);
            spinnerCategorie.setSelection(0);
            checkRecurrente.setChecked(false);
            calendrier.setTimeInMillis(System.currentTimeMillis());
        }
        editTitre.setError(null);
        editMontant.setError(null);
        afficherDateHeure();
    }

    private int indexCategorie(String categorie) {
        String[] categories = getResources().getStringArray(R.array.categories);
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(categorie)) {
                return i;
            }
        }
        return categories.length - 1;   // « Autre »
    }

    private void afficherDateHeure() {
        textDate.setText(TransactionUtils.formaterDate(calendrier.getTimeInMillis()));
        textHeure.setText(TransactionUtils.formaterHeure(calendrier.getTimeInMillis()));
    }

    private void choisirDate() {
        new DatePickerDialog(this, (picker, annee, mois, jour) -> {
            calendrier.set(annee, mois, jour);
            afficherDateHeure();
        }, calendrier.get(Calendar.YEAR), calendrier.get(Calendar.MONTH),
                calendrier.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void choisirHeure() {
        new TimePickerDialog(this, (picker, heure, minute) -> {
            calendrier.set(Calendar.HOUR_OF_DAY, heure);
            calendrier.set(Calendar.MINUTE, minute);
            calendrier.set(Calendar.SECOND, 0);
            calendrier.set(Calendar.MILLISECOND, 0);
            afficherDateHeure();
        }, calendrier.get(Calendar.HOUR_OF_DAY), calendrier.get(Calendar.MINUTE), true).show();
    }

    /**
     * Convertit la saisie en centimes sans passer par un double (35,50 devient 3550).
     * Retourne -1 si la saisie est vide, invalide ou négative ou nulle.
     */
    private long lireMontantCentimes() {
        String saisie = editMontant.getText().toString().trim().replace(',', '.').replace(" ", "");
        if (saisie.isEmpty()) {
            return -1L;
        }
        try {
            BigDecimal montant = new BigDecimal(saisie);
            if (montant.signum() <= 0) {
                return -1L;
            }
            return montant.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
        } catch (NumberFormatException | ArithmeticException e) {
            return -1L;
        }
    }

    private void enregistrer() {
        String titre = editTitre.getText().toString().trim();
        if (titre.isEmpty()) {
            editTitre.setError(getString(R.string.error_titre));
            editTitre.requestFocus();
            return;
        }

        long centimes = lireMontantCentimes();
        if (centimes <= 0) {
            editMontant.setError(getString(R.string.error_montant));
            editMontant.requestFocus();
            return;
        }
        if (radioDepense.isChecked()) {
            centimes = -centimes;   // une dépense est stockée en négatif
        }

        String categorie = String.valueOf(spinnerCategorie.getSelectedItem());
        long date = calendrier.getTimeInMillis();
        boolean recurrente = checkRecurrente.isChecked();

        long id = modeModification ? aModifier.id : -1;
        Transaction t = new Transaction(id, titre, categorie, centimes, date, recurrente);

        if (depasseBudget(t)) {
            // show() n'attend pas la réponse : on enregistre DANS le bouton positif.
            new AlertDialog.Builder(this)
                    .setTitle("Budget dépassé")
                    .setMessage("Avec cette dépense, vous dépassez le budget mensuel « "
                            + categorie + " ». Enregistrer quand même ?")
                    .setPositiveButton("Enregistrer", (dialog, which) -> sauvegarder(t))
                    .setNegativeButton("Annuler", null)
                    .show();
        } else {
            sauvegarder(t);
        }
    }

    /** Vrai si l'alerte est activée dans Paramètres et si la dépense dépasse le budget du mois. */
    private boolean depasseBudget(Transaction t) {
        boolean alerteActive = getSharedPreferences(SettingsActivity.PREFS, MODE_PRIVATE)
                .getBoolean("budget_alert", true);
        if (!alerteActive || t.montantCentimes >= 0) {
            return false;
        }
        long budget = databaseHelper.chercherBudget(t.categorie);
        if (budget == 0) {
            return false;   // pas de budget pour cette catégorie
        }
        Calendar debut = TransactionUtils.debutDuMois(t.date);
        Calendar fin = TransactionUtils.debutDuMois(t.date);
        fin.add(Calendar.MONTH, 1);
        // En modification, l'ancienne valeur de la transaction ne doit pas compter.
        long dejaDepense = databaseHelper.depensesCategorie(
                t.categorie, debut.getTimeInMillis(), fin.getTimeInMillis(), t.id);
        return dejaDepense - t.montantCentimes > budget;
    }

    private void sauvegarder(Transaction t) {
        boolean ok = modeModification
                ? databaseHelper.modifierTransaction(t) > 0      // UPDATE
                : databaseHelper.ajouterTransaction(t) != -1;    // INSERT
        if (!ok) {
            Toast.makeText(this, R.string.toast_error, Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, modeModification ? R.string.toast_updated : R.string.toast_saved,
                Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();   // l’écran précédent relit la base dans son onResume()
    }

    // ================================================================== menu d’options

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_add_transaction, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        }
        if (id == R.id.action_reset) {
            remplirFormulaire();
            return true;
        }
        if (id == R.id.action_now) {
            calendrier.setTimeInMillis(System.currentTimeMillis());
            afficherDateHeure();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ================================================================== barres système (targetSdk 35+)

    private void gererInsets(View racine, Toolbar toolbar) {
        ViewCompat.setOnApplyWindowInsetsListener(racine, (v, insets) -> {
            Insets barres = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            Insets clavier = insets.getInsets(WindowInsetsCompat.Type.ime());
            toolbar.setPadding(toolbar.getPaddingLeft(), barres.top, toolbar.getPaddingRight(), 0);
            v.setPadding(barres.left, 0, barres.right, Math.max(barres.bottom, clavier.bottom));
            return insets;
        });
    }
}