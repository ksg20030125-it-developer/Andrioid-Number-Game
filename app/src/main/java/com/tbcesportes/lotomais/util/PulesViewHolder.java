package com.tbcesportes.lotomais.util;

import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.tbcesportes.lotomais.R;


class PulesViewHolder extends RecyclerView.ViewHolder{

    final TextView tvTipo;
    final TextView tvAposta;
    final TextView tvCodigo;
    final TextView tvPremio;
    final TextView tvCotacao;
    final TextView tvNumeros;
    final TextView tvConcurso;
    final TextView tvLote;
    final LinearLayout llLote;

    public PulesViewHolder(View view) {
        super(view);
        tvTipo = (TextView) view.findViewById(R.id.item_pule_tipo);
        tvCodigo = (TextView) view.findViewById(R.id.item_pule_codigo);
        tvPremio = (TextView) view.findViewById(R.id.item_pule_premio);
        tvAposta = (TextView) view.findViewById(R.id.item_pule_aposta);
        tvNumeros = (TextView) view.findViewById(R.id.item_pule_numeros);
        tvCotacao = (TextView) view.findViewById(R.id.item_pule_cotacao);
        tvConcurso = (TextView) view.findViewById(R.id.item_pule_concurso);
        tvLote = (TextView) view.findViewById(R.id.item_pule_lote);
        llLote = (LinearLayout) view.findViewById(R.id.layout_pule_lote);

    }
}
