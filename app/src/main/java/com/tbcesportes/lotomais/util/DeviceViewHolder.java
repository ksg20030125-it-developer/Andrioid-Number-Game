package com.tbcesportes.lotomais.util;

import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.tbcesportes.lotomais.R;


class DeviceViewHolder extends RecyclerView.ViewHolder{

    final TextView tvNome;
    final ImageView imgMarcado;

    public DeviceViewHolder(View view) {
        super(view);
        tvNome = (TextView) view.findViewById(R.id.item_nome_device);
        imgMarcado = (ImageView) view.findViewById(R.id.img_config);
    }
}
