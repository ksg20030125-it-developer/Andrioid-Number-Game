package com.tbcesportes.lotomais.util;

import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.widget.TextView;
import com.tbcesportes.lotomais.R;
class BilheteViewHolder extends RecyclerView.ViewHolder{

    final TextView tvTitulo;
    final TextView tvAposta;
    final TextView tvPremio;
    final TextView tvNumeros;
    final TextView tvCotacao;
    final TextView tvDataApuracao;

    public BilheteViewHolder(View view) {
        super(view);
        tvTitulo = (TextView) view.findViewById(R.id.item_bilhete_titulo);
        tvAposta = (TextView) view.findViewById(R.id.item_bilhete_aposta);
        tvPremio = (TextView) view.findViewById(R.id.item_bilhete_premio);
        tvNumeros = (TextView) view.findViewById(R.id.item_bilhete_numeros);
        tvCotacao = (TextView) view.findViewById(R.id.item_bilhete_cotacao);
        tvDataApuracao = (TextView) view.findViewById(R.id.item_bilhete_apuracao);
    }
}
