package com.tbcesportes.lotomais.util;

import android.content.Context;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;


import com.tbcesportes.lotomais.R;
import com.tbcesportes.lotomais.api.models.ResumoBilhete;

public class HistoricoAdapter extends RecyclerView.Adapter{

        private ArrayList<ResumoBilhete> pules;
        private Context context;


        public HistoricoAdapter(ArrayList<ResumoBilhete> pules, Context context){
            this.pules = pules;
            this.context = context;
        }

        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_historico, parent, false);
            HistoricoViewHolder holder = new HistoricoViewHolder(view);

            return holder;
        }

        @Override
        public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int position) {

            HistoricoViewHolder holder = (HistoricoViewHolder) viewHolder;
            ResumoBilhete resumo = pules.get(position);
            holder.btnCancelar.setVisibility(View.GONE);
            holder.tvTipo.setText(resumo.getTipo());
            holder.tvCodigo.setText(resumo.getCodigo());
            holder.tvData.setText(resumo.getData());
            holder.tvStatus.setText(resumo.getStatus());
            holder.tvConcurso.setText(resumo.getConcurso_id());
            if(resumo.getStatus().trim().equalsIgnoreCase("Aberta"))
                holder.btnCancelar.setVisibility(View.GONE);
        }

        @Override
        public int getItemCount() {
            return pules.size();
        }

        public ResumoBilhete getItem(int position)
        {
            return pules.get(position);
        }

}
