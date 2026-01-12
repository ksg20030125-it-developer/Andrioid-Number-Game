package com.tbcesportes.lotomais.util;

import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.widget.TextView;

import com.tbcesportes.lotomais.R;

class CotacaoViewHolder extends RecyclerView.ViewHolder{

    final TextView tvTipo;
    final TextView tvQuantidade;
    final TextView tvPremio;
    final TextView tvApostaMin;
    final TextView tvApostaMax;

    public CotacaoViewHolder(View view) {
        super(view);
        tvTipo = (TextView) view.findViewById(R.id.item_cotacao_tipo);
        tvQuantidade = (TextView) view.findViewById(R.id.item_cotacao_quantidade);
        tvPremio = (TextView) view.findViewById(R.id.item_cotacao_premio);
        tvApostaMin = (TextView) view.findViewById(R.id.item_cotacao_aposta_min);
        tvApostaMax = (TextView) view.findViewById(R.id.item_cotacao_aposta_max);
    }
}
