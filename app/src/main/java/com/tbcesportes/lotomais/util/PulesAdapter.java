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
import com.tbcesportes.lotomais.api.models.Bilhete;

public class PulesAdapter extends RecyclerView.Adapter {

    private ArrayList<Bilhete> pules;
    private Context context;

    public PulesAdapter(ArrayList<Bilhete> pules, Context context) {
        this.pules = pules;
        this.context = context;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_pule, parent, false);
        PulesViewHolder holder = new PulesViewHolder(view);

        return holder;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int position) {
        Locale localeBR = new Locale("pt", "BR");
        NumberFormat nf = NumberFormat.getCurrencyInstance(localeBR);

        PulesViewHolder holder = (PulesViewHolder) viewHolder;
        Bilhete bilhete = pules.get(position);

        String codigo = bilhete.getCodigo();
        String aposta = nf.format(bilhete.getValor());
        String premio = nf.format(bilhete.getValor() * bilhete.getCotacao().getValor_normal());
        String tipo = bilhete.getCotacao().getTipo_aposta();

        // Use the original selected numbers (numeros) instead of server response
        // (numbers)
        String numeros = "";
        if (bilhete.getNumeros() != null && !bilhete.getNumeros().isEmpty()) {
            // Convert List<Integer> to formatted string - same as BilheteAdapter
            for (int i = 0; i < bilhete.getNumeros().size(); i++) {
                if (i == 0) {
                    numeros += String.format("%02d", bilhete.getNumeros().get(i));
                } else {
                    numeros += " - ";
                    numeros += String.format("%02d", bilhete.getNumeros().get(i));
                }
            }
        } else {
            // Server response - filter to only show numbers 1-12
            String serverNumbers = bilhete.getNumbers();
            if (serverNumbers != null && !serverNumbers.isEmpty()) {
                String[] numberArray = serverNumbers.split(" - ");
                for (int i = 0; i < numberArray.length; i++) {
                    try {
                        int num = Integer.parseInt(numberArray[i].trim());
                        // Only include numbers between 1 and 12
                        if (num >= 1 && num <= 12) {
                            if (!numeros.isEmpty()) {
                                numeros += " - ";
                            }
                            numeros += String.format("%02d", num);
                        }
                    } catch (NumberFormatException e) {
                        // Skip invalid numbers
                    }
                }
            }
        }

        String cotacao = bilhete.getCotacao().getQuantidade_numeros() + " Números";
        String concurso = bilhete.getConcurso().getNumero_id();
        String lote = bilhete.getNum_lote();
        int id_lote = bilhete.getLote();

        holder.tvTipo.setText(tipo);
        holder.tvAposta.setText(aposta);
        holder.tvCodigo.setText(codigo);
        holder.tvPremio.setText(premio);
        holder.tvNumeros.setText(numeros);
        holder.tvCotacao.setText(cotacao);
        holder.tvConcurso.setText(concurso);
        if (id_lote > 0) {
            holder.llLote.setVisibility(View.VISIBLE);
            holder.tvLote.setText(lote);
        } else {
            holder.llLote.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return pules.size();
    }
}
