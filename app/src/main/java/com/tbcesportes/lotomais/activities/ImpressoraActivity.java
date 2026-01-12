package com.tbcesportes.lotomais.activities;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import android.content.pm.PackageManager;
import android.os.Bundle;

import androidx.core.app.ActivityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Set;

import com.tbcesportes.lotomais.R;
import com.tbcesportes.lotomais.util.DeviceAdapter;
import com.tbcesportes.lotomais.util.ErrorApp;
import com.tbcesportes.lotomais.util.SessionPersistence;

public class ImpressoraActivity extends AppCompatActivity {

    private Button btnSalvar;
    BluetoothAdapter mBluetoothAdapter;
    ArrayList<BluetoothDevice> devices;
    private RecyclerView recyclerView;
    public static BluetoothDevice device;

    static final int PICK_CONTACT_REQUEST = 0;
    private final int BT_REQ_CODE = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_impressora);

        try {
            mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

            if (mBluetoothAdapter == null) {
                ErrorApp.sendError(ErrorApp.PRINTER_BLUETOOTH, ErrorApp.PB_NO_ADAPTER_BLUETOOTH, "Nenhuma interface bluetooth encontrada no dispositivo!");
            }

            if (!mBluetoothAdapter.isEnabled()) {
                ErrorApp.sendError(ErrorApp.PRINTER_BLUETOOTH, ErrorApp.PB_BLUETOOTH_DISABLE, "Bluetooth desativado!");
                Intent enableBluetooth = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_CONNECT}, BT_REQ_CODE);
                }
                startActivityForResult(enableBluetooth, 0);
            } else {
                listarImpressoras();
            }


        } catch (Exception e) {
//            ErrorApp.sendError(ErrorApp.PRINTER_BLUETOOTH, ErrorApp.PB_FIND_BT, e.getMessage());
            e.printStackTrace();
        }
    }

    public void salvarImpressora(View view) {
        if (ImpressoraActivity.device != null) {
            SessionPersistence session = new SessionPersistence(getApplicationContext());
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_CONNECT}, BT_REQ_CODE);
            }
            session.set("impressora", ImpressoraActivity.device.getName());
            ErrorApp.sendError(ErrorApp.CONFIG_PRINTER, ErrorApp.CP_PRINTER_SAVED, "Impressora salva: " + session.get("impressora").toString());

            Toast.makeText(getApplicationContext(), "Impressora " + session.get("impressora").toString() + " selecionada!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(getApplicationContext(), "Para imprimir bilhete precisa escolher uma impressora!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.i("result-bluetooth", String.valueOf(requestCode) + " - " + String.valueOf(resultCode));
        if (requestCode == PICK_CONTACT_REQUEST) {
            if (resultCode == RESULT_OK) {
                listarImpressoras();
            }
        }
    }

    public void listarImpressoras() {
        devices = new ArrayList<>();
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.BLUETOOTH_CONNECT}, BT_REQ_CODE);
        }
        Set<BluetoothDevice> pairedDevices = mBluetoothAdapter.getBondedDevices();

        if(pairedDevices.size() == 0) {
            ErrorApp.sendError(ErrorApp.PRINTER_BLUETOOTH, ErrorApp.PB_NO_PAIRED_DEVICE, "Nao existem dispositivos pareados!");
        } else if(pairedDevices.size() > 0) {
            for (BluetoothDevice device : pairedDevices) {
                devices.add(device);
            }
        }

        recyclerView = (RecyclerView) findViewById(R.id.recycler_devices);
        RecyclerView.LayoutManager layout = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        recyclerView.setLayoutManager(layout);
        recyclerView.setAdapter(new DeviceAdapter(devices,this));
    }
}
