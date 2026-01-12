package com.tbcesportes.lotomais.util;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;

import com.tbcesportes.lotomais.api.models.Bilhete;
import com.tbcesportes.lotomais.R;
public class BilheteAdapter  extends RecyclerView.Adapter {

    private ArrayList<Bilhete> bilhetes;
    private Context context;


    public BilheteAdapter(ArrayList<Bilhete> bilhetes, Context context){
        this.bilhetes = bilhetes;
        this.context = context;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_bilhete, parent, false);
        BilheteViewHolder holder = new BilheteViewHolder(view);

        return holder;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int position) {

        Locale localeBR = new Locale( "pt", "BR" );
        NumberFormat nf = NumberFormat.getCurrencyInstance(localeBR);

        BilheteViewHolder holder = (BilheteViewHolder) viewHolder;
        Bilhete bilhete = bilhetes.get(position);

        String titulo = bilhete.getCotacao().getTipo_aposta() + " - " + bilhete.getConcurso().getNumero_id();
        String aposta = nf.format(bilhete.getValor());
        String premio = nf.format(bilhete.getValor() * bilhete.getCotacao().getValor_normal());
        String numeros = "";

        for(int i = 0; i < bilhete.getNumeros().size(); i++){
            if(i == 0){
                numeros += String.format("%02d", bilhete.getNumeros().get(i));
            }else{
                numeros += " - " ;
                numeros += String.format("%02d", bilhete.getNumeros().get(i)) ;
            }
        }
        Log.e("lotomais", numeros);
        String cotacao = bilhete.getCotacao().getQuantidade_numeros() + " Números";
        String dataApuracao = bilhete.getConcurso().getData_fim();

        holder.tvTitulo.setText(titulo);
        holder.tvAposta.setText(aposta);
        holder.tvPremio.setText(premio);
        holder.tvNumeros.setText(numeros);
        holder.tvCotacao.setText(cotacao);
        holder.tvDataApuracao.setText(dataApuracao);

    }

    @Override
    public int getItemCount() {
        return bilhetes.size();
    }
}
