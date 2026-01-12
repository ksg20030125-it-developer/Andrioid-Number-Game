package com.tbcesportes.lotomais.util;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

import com.tbcesportes.lotomais.R;
import com.tbcesportes.lotomais.api.models.Cotacao;

public class CotacaoAdapter extends RecyclerView.Adapter {

    private ArrayList<Cotacao> cotacoes;
    private Context context;

    public CotacaoAdapter(ArrayList<Cotacao> cotacoes, Context context){
        this.cotacoes = cotacoes;
        this.context = context;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cotacao, parent, false);
        CotacaoViewHolder holder = new CotacaoViewHolder(view);

        return holder;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int position) {

        Locale localeBR = new Locale( "pt", "BR" );
        NumberFormat nf = NumberFormat.getCurrencyInstance(localeBR);

        CotacaoViewHolder holder = (CotacaoViewHolder) viewHolder;
        Cotacao cotacao = cotacoes.get(position);

        String tipo = cotacao.getTipo_aposta();
        String quantidade = cotacao.getQuantidade_numeros() + " Números";
        String apostaMax = nf.format(cotacao.getMax_aposta());
        String apostaMin = nf.format(cotacao.getMin_aposta());
        String premio = nf.format(cotacao.getValor_normal());

        holder.tvTipo.setText(tipo);
        holder.tvQuantidade.setText(quantidade);
        holder.tvApostaMax.setText(apostaMax);
        holder.tvApostaMin.setText(apostaMin);
        holder.tvPremio.setText(premio);

    }

    @Override
    public int getItemCount() {
        return cotacoes.size();
    }
}
