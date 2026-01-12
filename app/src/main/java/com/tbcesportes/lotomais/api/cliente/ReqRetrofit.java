package com.tbcesportes.lotomais.api.cliente;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ReqRetrofit {

    public static final String BASE_URL = "https://loto.tbcesportes.com/api/";
//    public static final String BASE_URL = "http://10.10.17.142:8000/api/";
    private static ReqRetrofit mInstance;
    private Retrofit retrofit;

    private ReqRetrofit(){
        retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
    }

    public static synchronized ReqRetrofit getRequisicao(){
        if (mInstance == null) {
            mInstance = new ReqRetrofit();
        }
        return mInstance;
    }

}
