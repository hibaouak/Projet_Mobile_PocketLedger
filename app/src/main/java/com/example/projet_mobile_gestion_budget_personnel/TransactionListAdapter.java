/*
 * Projet : PocketLedger
 * Fichier : TransactionListAdapter.java
 * Description : Adaptateur (ArrayAdapter) qui affiche une transaction par ligne de la ListView
 * Responsable(s) :
 * - Nom Prénom
 */
package com.example.projet_mobile_gestion_budget_personnel;

import com.example.projet_mobile_gestion_budget_personnel.BudgetData.Transaction;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TransactionListAdapter extends ArrayAdapter<Transaction> {

    public TransactionListAdapter(@NonNull Context context, @NonNull List<Transaction> transactions) {
        super(context, 0, new ArrayList<>(transactions));
    }

    /** Remplace le contenu affiché puis redessine la liste. */
    public void remplacer(@NonNull List<Transaction> nouvelles) {
        setNotifyOnChange(false);
        clear();
        addAll(nouvelles);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder h;
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_transaction_list, parent, false);
            h = new ViewHolder(convertView);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }

        Transaction t = getItem(position);
        if (t != null) {
            String titre = t.titre;
            h.initiale.setText(titre == null || titre.isEmpty()
                    ? "?" : titre.substring(0, 1).toUpperCase(Locale.getDefault()));
            h.titre.setText(titre);
            h.categorie.setText(t.categorie);
            h.date.setText(TransactionUtils.formaterDate(t.date));
            h.montant.setText(TransactionUtils.formaterMontant(t.montantCentimes, true));
            h.montant.setTextColor(ContextCompat.getColor(getContext(),
                    t.montantCentimes > 0 ? R.color.pl_income : R.color.pl_expense));
            h.recurrente.setVisibility(TransactionUtils.estRecurrente(t) ? View.VISIBLE : View.GONE);
        }
        return convertView;
    }

    private static class ViewHolder {
        final TextView initiale;
        final TextView titre;
        final TextView categorie;
        final TextView date;
        final TextView montant;
        final TextView recurrente;

        ViewHolder(View vue) {
            initiale = vue.findViewById(R.id.textInitiale);
            titre = vue.findViewById(R.id.textTitre);
            categorie = vue.findViewById(R.id.textCategorie);
            date = vue.findViewById(R.id.textDate);
            montant = vue.findViewById(R.id.textMontant);
            recurrente = vue.findViewById(R.id.textRecurrente);
        }
    }
}