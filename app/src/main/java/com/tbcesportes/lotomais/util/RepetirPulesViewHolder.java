package com.tbcesportes.lotomais.util;

import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.widget.TextView;

import com.tbcesportes.lotomais.R;


class RepetirPulesViewHolder extends RecyclerView.ViewHolder{

    final TextView tvTipo;
    final TextView tvCodigo;
    final TextView tvAposta;
    final TextView tvPremio;
    final TextView tvCotacao;
    final TextView tvNumeros;

    public RepetirPulesViewHolder(View view) {
        super(view);
        tvTipo = (TextView) view.findViewById(R.id.item_pule_tipo);
        tvCodigo = (TextView) view.findViewById(R.id.item_pule_codigo);
        tvPremio = (TextView) view.findViewById(R.id.item_pule_premio);
        tvAposta = (TextView) view.findViewById(R.id.item_pule_aposta);
        tvNumeros = (TextView) view.findViewById(R.id.item_pule_numeros);
        tvCotacao = (TextView) view.findViewById(R.id.item_pule_cotacao);

    }
}
