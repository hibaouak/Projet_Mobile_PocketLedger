/*
 * Projet : PocketLedger
 * Fichier : TransactionListActivity.java
 * Description : F3 : liste des transactions (ListView + ArrayAdapter), filtre par Spinner, tri par menu et ouverture du détail
 * Responsable(s) :
 * - Fatima azzehra
 */
package com.example.projet_mobile_gestion_budget_personnel;

import com.example.projet_mobile_gestion_budget_personnel.BudgetData.Transaction;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.PopupMenu;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class TransactionListActivity extends AppCompatActivity {

    /** Clé d’Intent envoyée par le dashboard : « tous », « revenus » ou « depenses ». */
    public static final String EXTRA_FILTRE = "filtre";

    // Positions fixes au début du Spinner (les catégories viennent ensuite)
    private static final int FILTRE_REVENUS = 1;
    private static final int FILTRE_DEPENSES = 2;
    private static final int NB_FILTRES_TYPE = 3;

    private static final Comparator<Transaction> TRI_DATE =
            (a, b) -> Long.compare(b.date, a.date);
    private static final Comparator<Transaction> TRI_MONTANT =
            (a, b) -> Long.compare(Math.abs(b.montantCentimes), Math.abs(a.montantCentimes));

    private Spinner spinnerFiltre;
    private TextView textTotal;
    private TextView textCount;
    private TransactionListAdapter adapter;
    private DatabaseHelper databaseHelper;
    private Comparator<Transaction> triActuel = TRI_DATE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_transaction_list);
        Navigator.installerBarre(this, Navigator.TRANSACTION_LIST);

        Toolbar toolbar = findViewById(R.id.toolbar);
        TextView toolbarTitle = findViewById(R.id.toolbarTitle);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbarTitle.setText(R.string.title_transaction_list);
        gererInsets(findViewById(R.id.main), toolbar);

        databaseHelper = new DatabaseHelper(this);

        spinnerFiltre = findViewById(R.id.spinnerFiltre);
        textTotal = findViewById(R.id.textTotal);
        textCount = findViewById(R.id.textCount);
        ListView listTransactions = findViewById(R.id.listTransactions);
        TextView textEmpty = findViewById(R.id.textEmpty);
        ImageButton btnAdd = findViewById(R.id.btnAddTransaction);

        // Spinner : « Toutes / Revenus / Dépenses » puis les catégories
        List<String> options = new ArrayList<>(
                Arrays.asList(getResources().getStringArray(R.array.filtre_types)));
        options.addAll(Arrays.asList(getResources().getStringArray(R.array.categories)));
        ArrayAdapter<String> adapterFiltre = new ArrayAdapter<>(this, R.layout.item_spinner, options);
        adapterFiltre.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerFiltre.setAdapter(adapterFiltre);

        // Filtre initial reçu par Intent (getStringExtra) : seulement au premier affichage
        if (savedInstanceState == null) {
            spinnerFiltre.setSelection(positionDepuisFiltre(getIntent().getStringExtra(EXTRA_FILTRE)));
        }

        // ListView + ArrayAdapter personnalisé
        adapter = new TransactionListAdapter(this, new ArrayList<>());
        listTransactions.setAdapter(adapter);
        listTransactions.setEmptyView(textEmpty);

        spinnerFiltre.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                appliquerFiltre();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        // Toucher une ligne : ouvrir le détail avec l'id de la transaction dans la base
        // (et non sa position dans la liste filtrée ou triée)
        listTransactions.setOnItemClickListener((parent, view, position, id) -> {
            Transaction t = adapter.getItem(position);
            if (t != null) {
                Intent intent = new Intent(this, TransactionDetailActivity.class);
                intent.putExtra(Navigator.EXTRA_ID, t.id);
                startActivity(intent);
            }
        });

        // Appui long : PopupMenu Modifier / Supprimer
        listTransactions.setOnItemLongClickListener((parent, view, position, id) -> {
            Transaction t = adapter.getItem(position);
            if (t != null) ouvrirMenu(view, t);
            return true;   // clic long traité : le clic simple ne s'exécute pas
        });

        // Bouton « + » : formulaire vide
        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddTransactionActivity.class);
            intent.putExtra(AddTransactionActivity.EXTRA_MODE, AddTransactionActivity.MODE_AJOUT);
            startActivity(intent);
        });
    }

    /** Au retour d’un ajout, d’une modification ou d’une suppression, la liste est relue. */
    @Override
    protected void onResume() {
        super.onResume();
        appliquerFiltre();
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) databaseHelper.close();
        super.onDestroy();
    }

    // ------------------------------------------------------------------ PopupMenu d'une ligne

    private void ouvrirMenu(View ligne, Transaction t) {
        PopupMenu popup = new PopupMenu(this, ligne);
        popup.getMenuInflater().inflate(R.menu.menu_transaction_ligne, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_modifier) {
                Intent intent = new Intent(this, AddTransactionActivity.class);
                intent.putExtra(AddTransactionActivity.EXTRA_MODE, AddTransactionActivity.MODE_MODIFICATION);
                intent.putExtra(Navigator.EXTRA_ID, t.id);
                startActivity(intent);
                return true;
            }
            if (item.getItemId() == R.id.action_supprimer) {
                confirmerSuppression(t);
                return true;
            }
            return false;
        });
        popup.show();
    }

    private void confirmerSuppression(Transaction t) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer « " + t.titre + " » ?")
                .setMessage("Cette action est définitive.")
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    boolean ok = databaseHelper.supprimerTransaction(t.id) > 0;
                    Toast.makeText(this, ok ? R.string.toast_deleted : R.string.toast_error,
                            Toast.LENGTH_SHORT).show();
                    appliquerFiltre();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    // ------------------------------------------------------------------ filtre, tri et affichage

    private int positionDepuisFiltre(String filtre) {
        if ("revenus".equals(filtre)) {
            return FILTRE_REVENUS;
        }
        if ("depenses".equals(filtre)) {
            return FILTRE_DEPENSES;
        }
        return 0;   // « tous » ou valeur absente
    }

    private void appliquerFiltre() {
        int position = spinnerFiltre.getSelectedItemPosition();
        String categorieChoisie = position >= NB_FILTRES_TYPE
                ? String.valueOf(spinnerFiltre.getSelectedItem()) : null;

        List<Transaction> resultat = new ArrayList<>();
        long total = 0;
        for (Transaction t : databaseHelper.afficherTransactions()) {
            boolean garder;
            if (position == FILTRE_REVENUS) {
                garder = t.montantCentimes > 0;
            } else if (position == FILTRE_DEPENSES) {
                garder = t.montantCentimes < 0;
            } else if (categorieChoisie != null) {
                garder = categorieChoisie.equals(t.categorie);
            } else {
                garder = true;
            }
            if (garder) {
                resultat.add(t);
                total += t.montantCentimes;
            }
        }

        Collections.sort(resultat, triActuel);
        adapter.remplacer(resultat);

        textCount.setText(getResources().getQuantityString(
                R.plurals.nb_transactions, resultat.size(), resultat.size()));
        textTotal.setText(TransactionUtils.formaterMontant(this, total, true));
    }

    // ------------------------------------------------------------------ menu d’options

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_transaction_list, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        }
        if (id == R.id.action_sort_date) {
            triActuel = TRI_DATE;
            appliquerFiltre();
            Toast.makeText(this, R.string.toast_sorted_date, Toast.LENGTH_SHORT).show();
            return true;
        }
        if (id == R.id.action_sort_amount) {
            triActuel = TRI_MONTANT;
            appliquerFiltre();
            Toast.makeText(this, R.string.toast_sorted_amount, Toast.LENGTH_SHORT).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ------------------------------------------------------------------ barres système (targetSdk 35+)

    private void gererInsets(View racine, Toolbar toolbar) {
        ViewCompat.setOnApplyWindowInsetsListener(racine, (v, insets) -> {
            Insets barres = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            toolbar.setPadding(toolbar.getPaddingLeft(), barres.top, toolbar.getPaddingRight(), 0);
            v.setPadding(barres.left, 0, barres.right, 0);
            return insets;
        });
    }
}