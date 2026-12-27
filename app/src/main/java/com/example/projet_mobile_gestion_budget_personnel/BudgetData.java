package com.example.projet_mobile_gestion_budget_personnel;

/** Modèle : un objet Transaction = une ligne de la table « transactions ». */
public class BudgetData {

    public static class Transaction {
        public long id;                // clé primaire, générée par SQLite
        public String titre;
        public String categorie;
        public long montantCentimes;   // positif = revenu, négatif = dépense
        public long date;              // date et heure en millisecondes
        public boolean recurrente;

        /** Nouvelle transaction : pas encore d'id. */
        public Transaction(String titre, String categorie,
                           long montantCentimes, long date, boolean recurrente) {
            this(-1, titre, categorie, montantCentimes, date, recurrente);
        }

        /** Transaction déjà enregistrée dans la base. */
        public Transaction(long id, String titre, String categorie,
                           long montantCentimes, long date, boolean recurrente) {
            this.id = id;
            this.titre = titre;
            this.categorie = categorie;
            this.montantCentimes = montantCentimes;
            this.date = date;
            this.recurrente = recurrente;
        }
    }
}
