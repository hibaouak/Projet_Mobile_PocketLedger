/*
 * Projet : PocketLedger
 * Fichier : Transaction.java
 * Description : Modèle d’une transaction (PROPOSITION commune à valider avec Hiba : ajoute l’identifiant stable et la récurrence)
 * Responsable(s) :
 * - Nom Prénom
 */
package com.example.projet_mobile_gestion_budget_personnel;

/**
 * Une opération d’argent : revenu (montant positif) ou dépense (montant négatif).
 * Les montants sont stockés en centimes dans un long (35,50 MAD de dépense = -3550).
 * La date est exprimée en millisecondes depuis 1970.
 */
public class Transaction {

    private final long id;           // identifiant stable : ne change jamais, même si la liste est filtrée ou triée
    private String titre;
    private String categorie;
    private long montantCentimes;
    private long date;
    private boolean recurrente;

    public Transaction(long id, String titre, String categorie,
                       long montantCentimes, long date, boolean recurrente) {
        this.id = id;
        this.titre = titre;
        this.categorie = categorie;
        this.montantCentimes = montantCentimes;
        this.date = date;
        this.recurrente = recurrente;
    }

    public long getId() { return id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }

    public long getMontantCentimes() { return montantCentimes; }
    public void setMontantCentimes(long montantCentimes) { this.montantCentimes = montantCentimes; }

    public long getDate() { return date; }
    public void setDate(long date) { this.date = date; }

    public boolean isRecurrente() { return recurrente; }
    public void setRecurrente(boolean recurrente) { this.recurrente = recurrente; }

    /** Vrai pour un revenu (montant strictement positif). */
    public boolean isRevenu() { return montantCentimes > 0; }
}
