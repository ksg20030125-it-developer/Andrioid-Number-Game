package com.tbcesportes.lotomais.api.services;

import com.tbcesportes.lotomais.api.models.Requisicao;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

public interface CotacaoService {

    @FormUrlEncoded
    @POST("cotacoes")
    Call<Requisicao> obterCotacoes(
            @Field("tipo_aposta_id") Integer tipo_aposta_id
    );


    @FormUrlEncoded
    @POST("cotacoes_all")
    Call<Requisicao> obterCotacoesTela(
            @Field("tipo_aposta_id") Integer tipo_aposta_id
    );
}
