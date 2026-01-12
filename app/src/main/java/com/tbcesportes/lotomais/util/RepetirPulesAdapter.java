package com.tbcesportes.lotomais.util;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

import com.tbcesportes.lotomais.R;
import com.tbcesportes.lotomais.api.models.Bilhete;

public class RepetirPulesAdapter extends RecyclerView.Adapter {

    private final ArrayList<Bilhete> pules;
    private final Context context;

    public RepetirPulesAdapter(ArrayList<Bilhete> pules, Context context){
        this.pules = pules;
        this.context = context;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_repetir_bilhete, parent, false);

        return new RepetirPulesViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder viewHolder, int position) {
        Locale localeBR = new Locale( "pt", "BR" );
        NumberFormat nf = NumberFormat.getCurrencyInstance(localeBR);

        RepetirPulesViewHolder holder = (RepetirPulesViewHolder) viewHolder;
        Bilhete bilhete = pules.get(position);

        String codigo = bilhete.getCodigo();
        String aposta = nf.format(bilhete.getValor());
        String premio = nf.format(bilhete.getValor() * bilhete.getCotacao().getValor_normal());
        String tipo = bilhete.getCotacao().getTipo_aposta();
        String numeros = bilhete.getNumbers();

        String cotacao = bilhete.getCotacao().getQuantidade_numeros() + " Números";

        holder.tvTipo.setText(tipo);
        holder.tvAposta.setText(aposta);
        holder.tvCodigo.setText(codigo);
        holder.tvPremio.setText(premio);
        holder.tvNumeros.setText(numeros);
        holder.tvCotacao.setText(cotacao);
    }

    @Override
    public int getItemCount() {
        return pules.size();
    }
}
