package com.example.projet_mobile_gestion_budget_personnel;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;

public class SettingsActivity extends AppCompatActivity {

    public static final String PREFS = "pocketledger_prefs";

    private TextView tvAvatar, tvName, tvCurrencyValue;
    private SwitchCompat swNotifications, swBudgetAlert, swDarkMode;
    private SharedPreferences prefs;

    private String userName = "";
    private String currency = "MAD";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE);

        tvAvatar = findViewById(R.id.tvAvatar);
        tvName = findViewById(R.id.tvName);
        tvCurrencyValue = findViewById(R.id.tvCurrencyValue);
        swNotifications = findViewById(R.id.swNotifications);
        swBudgetAlert = findViewById(R.id.swBudgetAlert);
        swDarkMode = findViewById(R.id.swDarkMode);

        loadSettings();

        findViewById(R.id.tvEditProfile).setOnClickListener(v -> editProfile());
        findViewById(R.id.rowCurrency).setOnClickListener(v -> chooseCurrency());
        findViewById(R.id.rowLanguage).setOnClickListener(v ->
                Toast.makeText(this, "Disponible prochainement", Toast.LENGTH_SHORT).show());
        ((Button) findViewById(R.id.btnSaveSettings)).setOnClickListener(v -> saveSettings());
        findViewById(R.id.btnLogout).setOnClickListener(v -> logout());
    }

    private void loadSettings() {
        userName = prefs.getString("user_name", "");
        currency = prefs.getString("currency", "MAD");
        swNotifications.setChecked(prefs.getBoolean("notifications", true));
        swBudgetAlert.setChecked(prefs.getBoolean("budget_alert", true));
        swDarkMode.setChecked(prefs.getBoolean("dark_mode", false));
        tvCurrencyValue.setText(currency);
        showName();
    }

    private void showName() {
        if (userName.isEmpty()) {
            tvName.setText("Votre nom");
            tvAvatar.setText("U");
        } else {
            tvName.setText(userName);
            tvAvatar.setText(userName.substring(0, 1).toUpperCase());
        }
    }

    private void editProfile() {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setHint("Votre nom");
        input.setText(userName);
        FrameLayout container = new FrameLayout(this);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad / 2, pad, 0);
        container.addView(input);

        new AlertDialog.Builder(this)
                .setTitle("Nom d'utilisateur")
                .setView(container)
                .setPositiveButton("OK", (d, w) -> {
                    userName = input.getText().toString().trim();
                    showName();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void chooseCurrency() {
        final String[] list = getResources().getStringArray(R.array.currencies);
        int checked = 0;
        for (int i = 0; i < list.length; i++) {
            if (list[i].equals(currency)) checked = i;
        }
        new AlertDialog.Builder(this)
                .setTitle("Devise")
                .setSingleChoiceItems(list, checked, (d, which) -> {
                    currency = list[which];
                    tvCurrencyValue.setText(currency);
                    d.dismiss();
                })
                .show();
    }

    private void saveSettings() {
        boolean dark = swDarkMode.isChecked();

        prefs.edit()
                .putString("user_name", userName)
                .putString("currency", currency)
                .putBoolean("notifications", swNotifications.isChecked())
                .putBoolean("budget_alert", swBudgetAlert.isChecked())
                .putBoolean("dark_mode", dark)
                .apply();

        AppCompatDelegate.setDefaultNightMode(dark
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO);

        Toast.makeText(this, "Paramètres enregistrés", Toast.LENGTH_SHORT).show();
    }

    private void logout() {
        prefs.edit().putBoolean("logged_in", false).apply();
        Intent i = new Intent(this, Login.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
