package com.example.projet_mobile_gestion_budget_personnel;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class Login extends AppCompatActivity {

    private EditText editUsername;
    private EditText editPassword;
    private CheckBox checkRememberMe;
    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Relier les composants Java à ceux de activity_login.xml.
        editUsername = findViewById(R.id.editUsername);
        editPassword = findViewById(R.id.editPassword);
        checkRememberMe = findViewById(R.id.checkRememberMe);
        Button btnLogin = findViewById(R.id.btnLogin);

        preferences = getSharedPreferences("pocketledger_login", MODE_PRIVATE);

        // Préremplir le nom si l'utilisateur l'a mémorisé.
        if (savedInstanceState == null) {
            String nomMemorise = preferences.getString("username", "");
            editUsername.setText(nomMemorise);
            checkRememberMe.setChecked(!nomMemorise.isEmpty());
        }

        btnLogin.setOnClickListener(v -> seConnecter());

        // Le bouton « Terminé » du clavier permet aussi de se connecter.
        editPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                seConnecter();
                return true;
            }
            return false;
        });
    }

    private void seConnecter() {
        String username = editUsername.getText().toString().trim();
        String password = editPassword.getText().toString();

        if (username.isEmpty()) {
            editUsername.setError("Saisissez votre nom d’utilisateur");
            editUsername.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            editPassword.setError("Saisissez votre mot de passe");
            editPassword.requestFocus();
            return;
        }

        // Compte fictif pour la démonstration du projet.
        if (!username.equalsIgnoreCase("hiba") || !password.equals("1234")) {
            editPassword.setError("Nom d’utilisateur ou mot de passe incorrect");
            editPassword.requestFocus();
            return;
        }

        if (checkRememberMe.isChecked()) {
            preferences.edit().putString("username", username).apply();
        } else {
            preferences.edit().remove("username").apply();
        }

        // Premier accès : ce nom devient celui du profil (modifiable dans Paramètres).
        SharedPreferences profil = getSharedPreferences(SettingsActivity.PREFS, MODE_PRIVATE);
        if (profil.getString("user_name", "").isEmpty()) {
            profil.edit().putString("user_name", username).apply();
        }

        // Le dashboard récupère le nom grâce à la clé "username".
        Intent intent = new Intent(Login.this, DashboardActivity.class);
        intent.putExtra("username", username);
        startActivity(intent);
        finish();
    }
}