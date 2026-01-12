package com.tbcesportes.lotomais.util;

import com.tbcesportes.lotomais.api.cliente.ReqRetrofit;
import com.tbcesportes.lotomais.api.models.Requisicao;
import com.tbcesportes.lotomais.api.services.ErrorService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ErrorApp {

    // Error
    public static String UNKNOWN = "UNKNOWN";
    public static String PRINTER_BLUETOOTH = "PRINTER_BLUETOOTH";
    public static String CONFIG_PRINTER = "CONFIG_PRINTER";

    //Error Printer Bluetooth
    public static String PB_UNKNOWN = "PB_UNKNOWN";
    public static String PB_EXCEPTION = "PB_EXCEPTION";
    public static String PB_FIND_BT = "PB_FIND_BT";
    public static String PB_OPEN_BT = "PB_OPEN_BT";
    public static String PB_CLOSE_BT = "PB_CLOSE_BT";
    public static String PB_SEND_DATA = "PB_SEND_DATA";
    public static String PB_LISTEN_DATA = "PB_LISTEN_DATA";
    public static String PB_THREAD_END = "PB_THREAD_END";
    public static String PB_NO_ADAPTER_BLUETOOTH = "PB_NO_ADAPTER_BLUETOOTH";
    public static String PB_BLUETOOTH_DISABLE = "PB_BLUETOOTH_DISABLE";
    public static String PB_NO_PAIRED_DEVICE = "PB_NO_PAIRED_DEVICE";

    //INFO CONFIG PRINTER
    public static String CP_PRINTER_SAVED = "CP_PRINTER_SAVED";
    public static String CP_PRINTER_USED = "CP_PRINTER_USED";

    public static void sendError(String tipo, String error, String description){
        String usuario = "";
        if (Session.get("usuario") != null) usuario = Session.get("usuario").toString();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(ReqRetrofit.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        final ErrorService service = retrofit.create(ErrorService.class);
        Call<Requisicao> request2 = service.sendError(tipo,error,description,usuario);

        request2.enqueue(new Callback<Requisicao>() {
            @Override
            public void onResponse(Call<Requisicao> call, Response<Requisicao> response) {

            }
            @Override
            public void onFailure(Call<Requisicao> call, Throwable t) {

            }
        });
    }
}
