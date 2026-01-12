package com.tbcesportes.lotomais.api.services;

import com.tbcesportes.lotomais.api.models.Requisicao;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

public interface ErrorService {

    @FormUrlEncoded
    @POST("erro/informar")
    Call<Requisicao> sendError(
            //@Header("Authorization") String autorizathion,
            @Field("tipo") String tipo,
            @Field("erro") String erro,
            @Field("descricao") String descricao,
            @Field("usuario") String usuario
    );

}
