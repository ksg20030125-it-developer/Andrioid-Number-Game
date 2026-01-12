package com.tbcesportes.lotomais.util;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.pm.PackageManager;
import android.os.Handler;

import androidx.core.app.ActivityCompat;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Set;
import java.util.UUID;

public class Printer {

    String impressora;

    BluetoothAdapter mBluetoothAdapter;
    BluetoothSocket mmSocket;
    BluetoothDevice mmDevice;

    OutputStream mmOutputStream;
    InputStream mmInputStream;
    Thread workerThread;

    byte[] readBuffer;
    int readBufferPosition;
    volatile boolean stopWorker;

    public static final char[] START = new char[]{0x1B, '@'};
    public static final char[] CORTAR = new char[]{0x1B, 'm'};
    public static final byte[] CHAR_SIZE_0 = {0x1B, 0x21, 0x00};
    public static final byte[] CHAR_SIZE_1 = {0x1B, 0x21, 0x01};
    public static final byte[] CHAR_SIZE_2 = {0x1B, 0x21, 0x30};
    public static final byte[] CHAR_SIZE_3 = {0x1B, 0x21, 0x31};
    public static final byte[] AVANCA = {0x19};
    public static final byte[] POSESQUEDA = {0x1B, 'j', '0'};
    public static final byte[] POSCENTRO = {0x1B, 'j', '1'};

    public static final byte[] TXT_ALIGN_LT = {0x1b, 0x61, 0x00}; // Left justification
    public static final byte[] TXT_ALIGN_CT = {0x1b, 0x61, 0x01}; // Centering
    public static final byte[] TXT_ALIGN_RT = {0x1b, 0x61, 0x02}; // Right justification

    public static final byte[] POSDIREITA = {0x1B, 'j', '2'};
    public static final byte[] TABHORIZONTAL = {0x09};
    public static final byte[] startTextCondensado = {0x1B, 0x0F};
    public static final byte[] endTextCondensado = {0x12};
    public static final byte[] startTextExpandido = {0x1B, 'W', '1'};
    public static final byte[] endtTextExpandido = {0x1B, 'W', '0'};
    public static final char[] QRCODE_PREFIX = new char[]{0x1B, 0x81};
    public static final char[] ESPACOHORIZONTAL = new char[]{0x20};
    public static final byte[] SET_LINE_SPACING_24 = {0x1B, 0x33, (byte) 24};
    public static final byte[] SET_LINE_SPACING_30 = {0x1B, 0x33, (byte) 30};
    public static final byte[] PRINT_AND_FEED_PAPER = {0x1B, 0x4A, 0x00};
    public static final byte[] REVERSAO = {0x10, 0x4D, 0x01};
    public static final byte[] comecoNegrito = {0x1B, 0x45};
    public static final byte[] fimNegrito = {0x1B, 0x46};
    public static final byte[] comecoExp = {0x1B, 0x0E};
    public static final byte[] fimExp = {0x1B, 0x14};
    public static final byte[] comecoCond = {0x1B, 0x0F};
    public static final byte[] fimCond = {0x1B, 0x12};
    public static final byte[] comecoNorm = {0x1B, 0x4D};
    public static final byte[] comecoItal = {0x1B, 0x34};
    public static final byte[] fimItal = {0x1B, 0x35};
    public static final byte[] comecoElite = {0x1B, 0x50};
    public static final byte[] subinhado = {0x1B, 0x2D};

    public Printer(String impressora) {
        this.impressora = impressora;
    }

    void findBT() {

        try {
            mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

            if (mBluetoothAdapter == null) {
                ErrorApp.sendError(ErrorApp.PRINTER_BLUETOOTH, ErrorApp.PB_NO_ADAPTER_BLUETOOTH, "Nenhuma interface bluetooth encontrada no dispositivo!");
            }

            if (!mBluetoothAdapter.isEnabled()) {
                ErrorApp.sendError(ErrorApp.PRINTER_BLUETOOTH, ErrorApp.PB_BLUETOOTH_DISABLE, "Bluetooth desativado!");
            }

            Set<BluetoothDevice> pairedDevices = mBluetoothAdapter.getBondedDevices();

            if (pairedDevices.size() == 0) {
                ErrorApp.sendError(ErrorApp.PRINTER_BLUETOOTH, ErrorApp.PB_NO_PAIRED_DEVICE, "Nao existem dispositivos pareados!");
            } else if (pairedDevices.size() > 0) {
                boolean encontrou = false;
                for (BluetoothDevice device : pairedDevices) {

                    if (device.getName().equals(this.impressora)) {
                        encontrou = true;
                        mmDevice = device;
                        break;
                    }
                }
                if (encontrou == false) {
                    ErrorApp.sendError(ErrorApp.PRINTER_BLUETOOTH, ErrorApp.PB_FIND_BT, "Impressora salva em sessao (" + this.impressora + ") nao encontrada!");
                }
            }

        } catch (Exception e) {
            ErrorApp.sendError(ErrorApp.PRINTER_BLUETOOTH, ErrorApp.PB_FIND_BT, e.getMessage());
            e.printStackTrace();
        }
    }

    void openBT() throws IOException {
        try {
            // Standard SerialPortService ID
            UUID uuid = UUID.fromString("00001101-0000-1000-8000-00805f9b34fb");

            mmSocket = mmDevice.createRfcommSocketToServiceRecord(uuid);
            mmSocket.connect();
            mmOutputStream = mmSocket.getOutputStream();
            mmInputStream = mmSocket.getInputStream();

            beginListenForData();

        } catch (Exception e) {
            ErrorApp.sendError(ErrorApp.PRINTER_BLUETOOTH, ErrorApp.PB_OPEN_BT, e.getMessage());
        }
    }

    void beginListenForData() {
        try {
            final Handler handler = new Handler();

            // this is the ASCII code for a newline character
            final byte delimiter = 10;

            stopWorker = false;
            readBufferPosition = 0;
            readBuffer = new byte[1024];

            workerThread = new Thread(new Runnable() {
                public void run() {

                    while (!Thread.currentThread().isInterrupted() && !stopWorker) {

                        try {

                            int bytesAvailable = mmInputStream.available();

                            if (bytesAvailable > 0) {

                                byte[] packetBytes = new byte[bytesAvailable];
                                mmInputStream.read(packetBytes);

                                for (int i = 0; i < bytesAvailable; i++) {

                                    byte b = packetBytes[i];
                                    if (b == delimiter) {

                                        byte[] encodedBytes = new byte[readBufferPosition];
                                        System.arraycopy(
                                                readBuffer, 0,
                                                encodedBytes, 0,
                                                encodedBytes.length
                                        );

                                        // specify US-ASCII encoding
                                        final String data = new String(encodedBytes, "US-ASCII");
                                        readBufferPosition = 0;

                                        // tell the user data were sent to bluetooth printer device
                                        handler.post(new Runnable() {
                                            public void run() {
                                                //myLabel.setText(data);
                                            }
                                        });

                                    } else {
                                        readBuffer[readBufferPosition++] = b;
                                    }
                                }
                            }

                        } catch (IOException ex) {
                            stopWorker = true;
                            ErrorApp.sendError(ErrorApp.PRINTER_BLUETOOTH, ErrorApp.PB_THREAD_END, ex.getMessage());
                        }

                    }
                }
            });

            workerThread.start();

        } catch (Exception e) {
            e.printStackTrace();
            ErrorApp.sendError(ErrorApp.PRINTER_BLUETOOTH, ErrorApp.PB_LISTEN_DATA, e.getMessage());
        }
    }
    private void setTimeout(Runnable runnable, int delay){
        new Thread(() -> {
            try {
                Thread.sleep(delay);
                runnable.run();
            }
            catch (Exception e){
                System.err.println(e);
            }
        }).start();
    }
    public void sendData(String msg) throws IOException {
        try {
            findBT();
            openBT();
            mmOutputStream.write(msg.getBytes());
//            closeBT();
//            setTimeout(new Runnable() {
//                @Override
//                public void run() {
//                    try {
//                        closeBT();
//                    } catch (IOException e) {
//                        throw new RuntimeException(e);
//                    }
//                }
//            }, 1000);
        } catch (Exception e) {
            e.printStackTrace();
            ErrorApp.sendError(ErrorApp.PRINTER_BLUETOOTH, ErrorApp.PB_SEND_DATA, e.getMessage());
        }
    }

    void closeBT() throws IOException {
        try {
            stopWorker = true;
            mmOutputStream.close();
            mmInputStream.close();
            mmSocket.close();
            //myLabel.setText("Bluetooth Closed");
        } catch (Exception e) {
            e.printStackTrace();
            ErrorApp.sendError(ErrorApp.PRINTER_BLUETOOTH, ErrorApp.PB_CLOSE_BT, e.getMessage());
        }
    }

}