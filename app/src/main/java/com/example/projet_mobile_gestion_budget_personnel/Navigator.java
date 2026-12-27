package com.example.projet_mobile_gestion_budget_personnel;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public final class Navigator {

    private static final String PKG = "com.example.projet_mobile_gestion_budget_personnel.";

    public static final String LOGIN = "Login";
    public static final String DASHBOARD = "DashboardActivity";
    public static final String TRANSACTION_LIST = "TransactionListActivity";
    public static final String ADD_TRANSACTION = "AddTransactionActivity";
    public static final String TRANSACTION_DETAIL = "TransactionDetailActivity";
    public static final String BUDGET = "BudgetActivity";
    public static final String STATS = "StatsActivity";
    public static final String SETTINGS = "SettingsActivity";
    public static final String EXTRA_ID = "transaction_id";

    private Navigator() {}
    public static void open(Context context, String screen) {
        Intent intent = intentFor(context, screen);
        if (intent != null) context.startActivity(intent);
    }

    public static void openAsRoot(Context context, String screen) {
        Intent intent = intentFor(context, screen);
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            context.startActivity(intent);
        }
    }

    /** Garde le contenu de l'en-tête bordeaux sous la barre d'état (heure, batterie) du téléphone. */
    public static void ajusterEntete(View entete) {
        int espace = entete.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(entete, (v, insets) -> {
            v.setPadding(v.getPaddingLeft(),
                    espace + insets.getInsets(WindowInsetsCompat.Type.systemBars()).top,
                    v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });
    }

    // ------------------------------------------------------------------ barre du bas (nav_bar.xml)

    /** À appeler dans onCreate(), après setContentView(). ecranActuel : par exemple Navigator.BUDGET. */
    public static void installerBarre(AppCompatActivity activite, String ecranActuel) {
        relier(activite, R.id.navAccueil, DASHBOARD, ecranActuel);
        relier(activite, R.id.navListe, TRANSACTION_LIST, ecranActuel);
        relier(activite, R.id.navBudgets, BUDGET, ecranActuel);
        relier(activite, R.id.navStats, STATS, ecranActuel);
        relier(activite, R.id.navParametres, SETTINGS, ecranActuel);

        // Laisser la place des boutons (ou du trait) de navigation du téléphone.
        View barre = activite.findViewById(R.id.navBar);
        ViewCompat.setOnApplyWindowInsetsListener(barre, (v, insets) -> {
            v.setPadding(0, 0, 0, insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom);
            return insets;
        });
    }

    private static void relier(AppCompatActivity activite, int idBouton,
                               String ecran, String ecranActuel) {
        TextView bouton = activite.findViewById(idBouton);
        boolean actif = ecran.equals(ecranActuel);
        int couleur = ContextCompat.getColor(activite,
                actif ? R.color.pl_primary : R.color.pl_text_subtitle);
        bouton.setTextColor(couleur);
        bouton.setCompoundDrawableTintList(ColorStateList.valueOf(couleur));

        if (actif) {
            bouton.setTypeface(Typeface.DEFAULT_BOLD);
            bouton.setSelected(true);
            return;   // déjà sur cet écran
        }

        bouton.setOnClickListener(v -> {
            Intent intent = intentFor(activite, ecran);
            if (intent == null) return;
            // CLEAR_TOP + SINGLE_TOP : revenir au dashboard déjà ouvert, sans en créer un deuxième.
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            activite.startActivity(intent);
            // Le dashboard reste ouvert : le bouton Retour y ramène toujours.
            if (!DASHBOARD.equals(ecranActuel) && !DASHBOARD.equals(ecran)) {
                activite.finish();
            }
        });
    }

    public static Intent intentFor(Context context, String screen) {
        try {
            return new Intent(context, Class.forName(PKG + screen));
        } catch (ClassNotFoundException e) {
            Toast.makeText(context, "Écran non disponible pour le moment", Toast.LENGTH_SHORT).show();
            return null;
        }
    }
}
