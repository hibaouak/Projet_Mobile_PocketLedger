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

    // =============================================== SELECT - Responsable : Hiba

    /** Toutes les transactions, de la plus récente à la plus ancienne. */
    public ArrayList<Transaction> afficherTransactions() {
        ArrayList<Transaction> liste = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM transactions ORDER BY date DESC, id DESC", null);
        while (c.moveToNext()) {
            liste.add(lireLigne(c));
        }
        c.close();
        return liste;
    }

    /** Une seule transaction, ou null si l'id n'existe pas. */
    public Transaction chercherTransaction(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM transactions WHERE id = ?",
                new String[]{String.valueOf(id)});
        Transaction t = null;
        if (c.moveToFirst()) {
            t = lireLigne(c);
        }
        c.close();
        return t;
    }

    /** Total des revenus entre deux dates (debut inclus, fin exclue), en centimes. */
    public long totalRevenus(long debut, long fin) {
        return lireTotal("SELECT SUM(montantCentimes) FROM transactions " +
                        "WHERE montantCentimes > 0 AND date >= ? AND date < ?",
                new String[]{String.valueOf(debut), String.valueOf(fin)});
    }

    /**
     * Dépenses regroupées par catégorie entre deux dates : colonnes « categorie » et « total ».
     * L'écran qui appelle cette méthode doit fermer le Cursor.
     */
    public Cursor depensesParCategorie(long debut, long fin) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery("SELECT categorie, SUM(-montantCentimes) AS total FROM transactions " +
                        "WHERE montantCentimes < 0 AND date >= ? AND date < ? " +
                        "GROUP BY categorie ORDER BY total DESC",
                new String[]{String.valueOf(debut), String.valueOf(fin)});
    }

    /** Les 5 dernières transactions pour SimpleCursorAdapter : la colonne _id est obligatoire. */
    public Cursor dernieresTransactions() {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery("SELECT id AS _id, titre, categorie, montantCentimes, date, recurrente " +
                "FROM transactions ORDER BY date DESC, id DESC LIMIT 5", null);
    }

    /** Solde de toutes les transactions, en centimes. */
    public long solde() {
        return lireTotal("SELECT SUM(montantCentimes) FROM transactions", null);
    }

    /** Total des dépenses entre deux dates (debut inclus, fin exclue), en centimes positifs. */
    public long totalDepenses(long debut, long fin) {
        return lireTotal("SELECT SUM(-montantCentimes) FROM transactions " +
                        "WHERE montantCentimes < 0 AND date >= ? AND date < ?",
                new String[]{String.valueOf(debut), String.valueOf(fin)});
    }

    /** Dépenses d'une catégorie, sans compter la transaction idExclu (-1 = tout compter). */
    public long depensesCategorie(String categorie, long debut, long fin, long idExclu) {
        return lireTotal("SELECT SUM(-montantCentimes) FROM transactions " +
                        "WHERE montantCentimes < 0 AND categorie = ? AND date >= ? AND date < ? AND id <> ?",
                new String[]{categorie, String.valueOf(debut), String.valueOf(fin), String.valueOf(idExclu)});
    }

    /** Budget mensuel d'une catégorie en centimes, 0 si aucun budget n'est défini. */
    public long chercherBudget(String categorie) {
        return lireTotal("SELECT montantCentimes FROM budgets WHERE categorie = ?",
                new String[]{categorie});
    }

    /** Lit un seul nombre : la première colonne de la première ligne, ou 0. */
    private long lireTotal(String sql, String[] valeurs) {
        Cursor c = getReadableDatabase().rawQuery(sql, valeurs);
        long total = c.moveToFirst() ? c.getLong(0) : 0;
        c.close();
        return total;
    }

    /** Transforme la ligne actuelle du Cursor en objet Transaction. */
    private Transaction lireLigne(Cursor c) {
        return new Transaction(
                c.getLong(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("titre")),
                c.getString(c.getColumnIndexOrThrow("categorie")),
                c.getLong(c.getColumnIndexOrThrow("montantCentimes")),
                c.getLong(c.getColumnIndexOrThrow("date")),
                c.getInt(c.getColumnIndexOrThrow("recurrente")) == 1);
    }

    // =============================================== UPDATE - Responsable : Fatima

    /** Modifie la transaction qui a l'id t.id. Retourne le nombre de lignes modifiées. */
    public int modifierTransaction(Transaction t) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("titre", t.titre);
        values.put("categorie", t.categorie);
        values.put("montantCentimes", t.montantCentimes);
        values.put("date", t.date);
        values.put("recurrente", t.recurrente ? 1 : 0);
        return db.update("transactions", values, "id = ?",
                new String[]{String.valueOf(t.id)});
    }

    /** Modifie le budget mensuel d'une catégorie. Retourne le nombre de lignes modifiées. */
    public int modifierBudget(String categorie, long montantCentimes) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("montantCentimes", montantCentimes);
        return db.update("budgets", values, "categorie = ?", new String[]{categorie});
    }

    // =============================================== DELETE - Responsable : Salma

    /** Supprime une transaction. Retourne le nombre de lignes supprimées. */
    public int supprimerTransaction(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete("transactions", "id = ?", new String[]{String.valueOf(id)});
    }
}
