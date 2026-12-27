package com.example.projet_mobile_gestion_budget_personnel;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Petite animation : les textes montent en apparaissant.
        animer(findViewById(R.id.txtNomApp), 0);
        animer(findViewById(R.id.txtSlogan), 300);

        // Écran d'accueil : la connexion s'ouvre après 1,5 seconde.
        findViewById(R.id.main).postDelayed(() -> {
            if (!isFinishing() && !isDestroyed()) {
                startActivity(new Intent(this, Login.class));
                finish();
            }
        }, 1500);
    }

    private void animer(View vue, long delai) {
        vue.setAlpha(0f);
        vue.setTranslationY(40f);
        vue.animate().alpha(1f).translationY(0f).setStartDelay(delai).setDuration(700).start();
    }
}