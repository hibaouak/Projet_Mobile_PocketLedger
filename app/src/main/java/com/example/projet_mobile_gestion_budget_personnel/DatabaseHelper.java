/*
 * Projet : PocketLedger
 * Fichier : DatabaseHelper.java
 * Description : Base SQLite locale (tables transactions et budgets) et opérations CRUD
 * Responsables :
 * - Structure de la base : toute l'équipe
 * - INSERT : Fatima azzehra
 * - SELECT : Hiba
 * - UPDATE : Fatima
 * - DELETE : Salma
 */
package com.example.projet_mobile_gestion_budget_personnel;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.projet_mobile_gestion_budget_personnel.BudgetData.Transaction;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "pocketledger.db";
    private static final int DB_VERSION = 1;

    // =============================================== structure de la base (toute l'équipe)

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE transactions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "titre TEXT NOT NULL, " +
                "categorie TEXT NOT NULL, " +
                "montantCentimes INTEGER NOT NULL, " +
                "date INTEGER NOT NULL, " +
                "recurrente INTEGER NOT NULL DEFAULT 0)");

        db.execSQL("CREATE TABLE budgets (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "categorie TEXT NOT NULL UNIQUE, " +
                "montantCentimes INTEGER NOT NULL)");

        // Budgets de départ : l'écran Budgets les modifie ensuite avec UPDATE.
        db.execSQL("INSERT INTO budgets (categorie, montantCentimes) VALUES " +
                "('Alimentation', 50000), ('Transport', 35000), ('Logement', 80000)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Version 1 : aucune migration nécessaire.
    }

    // =============================================== INSERT - Responsable : Fatima azzehra

    /** Ajoute une transaction. Retourne l'id de la nouvelle ligne, ou -1 en cas d'échec. */
    public long ajouterTransaction(Transaction t) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("titre", t.titre);
        values.put("categorie", t.categorie);
        values.put("montantCentimes", t.montantCentimes);
        values.put("date", t.date);
        values.put("recurrente", t.recurrente ? 1 : 0);
        return db.insert("transactions", null, values);
    }

    /** Ajoute le budget d'une catégorie qui n'en a pas encore. Retourne -1 en cas d'échec. */
    public long ajouterBudget(String categorie, long montantCentimes) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("categorie", categorie);
        values.put("montantCentimes", montantCentimes);
        return db.insert("budgets", null, values);
    }
}
