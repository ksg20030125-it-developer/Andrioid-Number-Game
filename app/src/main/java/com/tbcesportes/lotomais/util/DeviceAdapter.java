package com.tbcesportes.lotomais.util;

import android.Manifest;
import android.bluetooth.BluetoothDevice;
import android.content.Context;

import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.RecyclerView;

import android.content.pm.PackageManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;

import com.tbcesportes.lotomais.R;
import com.tbcesportes.lotomais.activities.ImpressoraActivity;

public class DeviceAdapter extends RecyclerView.Adapter {

    private ArrayList<BluetoothDevice> devices;
    public static ArrayList<DeviceViewHolder> holders;
    private Context context;

    public DeviceAdapter(ArrayList<BluetoothDevice> devices, Context context) {
        this.devices = devices;
        this.context = context;
        DeviceAdapter.holders = new ArrayList<DeviceViewHolder>();
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        final View view = LayoutInflater.from(context).inflate(R.layout.item_bluetooth, parent, false);
        final DeviceViewHolder holder = new DeviceViewHolder(view);
        this.holders.add(holder);

        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int position = holder.getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    ImpressoraActivity.device = devices.get(position);
                    DeviceAdapter.marcarItem(position);
                }
            }
        });

        return holder;
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder viewHolder, int position) {

        DeviceViewHolder holder = (DeviceViewHolder) viewHolder;
        BluetoothDevice device = devices.get(position);

        holder.tvNome.setText(device.getName());
        if (ImpressoraActivity.device != null && ImpressoraActivity.device.getName().equals(device.getName())) {
            holder.imgMarcado.setVisibility(View.VISIBLE);
        }

    }

    @Override
    public int getItemCount() {
        return devices.size();
    }

    public static void marcarItem(int position) {
        for (int i = 0; i < DeviceAdapter.holders.size(); i++) {
            if (i == position) {
                DeviceAdapter.holders.get(i).imgMarcado.setVisibility(View.VISIBLE);
            } else {
                DeviceAdapter.holders.get(i).imgMarcado.setVisibility(View.INVISIBLE);
            }
        }
    }
}
