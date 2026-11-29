package com.example.projet_mobile_gestion_budget_personnel;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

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
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_AMOUNT = "amount";
    public static final String EXTRA_IS_EXPENSE = "is_expense";
    public static final String EXTRA_CATEGORY = "category";
    public static final String EXTRA_DATE = "date";
    public static final String EXTRA_TIME = "time";
    public static final String EXTRA_RECURRING = "recurring";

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

    public static void openDetail(Context context, long id, String title, double amount,
                                  boolean isExpense, String category, String date,
                                  String time, boolean recurring) {
        Intent i = new Intent(context, TransactionDetailActivity.class);
        i.putExtra(EXTRA_ID, id);
        i.putExtra(EXTRA_TITLE, title);
        i.putExtra(EXTRA_AMOUNT, amount);
        i.putExtra(EXTRA_IS_EXPENSE, isExpense);
        i.putExtra(EXTRA_CATEGORY, category);
        i.putExtra(EXTRA_DATE, date);
        i.putExtra(EXTRA_TIME, time);
        i.putExtra(EXTRA_RECURRING, recurring);
        context.startActivity(i);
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
