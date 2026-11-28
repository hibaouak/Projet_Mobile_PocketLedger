package com.example.projet_mobile_gestion_budget_personnel;

import java.util.ArrayList;
import java.util.Calendar;

public class BudgetData {

    public static class Transaction {
        public String titre;
        public String categorie;
        public long montantCentimes;
        public long date;

        public Transaction(String titre, String categorie,
                           long montantCentimes, long date) {
            this.titre = titre;
            this.categorie = categorie;
            this.montantCentimes = montantCentimes;
            this.date = date;
        }
    }

    public static final ArrayList<Transaction> transactions = new ArrayList<>();

    static {
        Calendar calendrier = Calendar.getInstance();
        long maintenant = calendrier.getTimeInMillis();

        calendrier.add(Calendar.MONTH, -1);
        long moisPrecedent = calendrier.getTimeInMillis();

        transactions.add(new Transaction("Économies précédentes", "Épargne",
                50000, moisPrecedent));
        transactions.add(new Transaction("Bourse", "Études",
                180000, maintenant));
        transactions.add(new Transaction("Courses", "Alimentation",
                -25000, maintenant));
        transactions.add(new Transaction("Recharge transport", "Transport",
                -10000, maintenant));
    }
}