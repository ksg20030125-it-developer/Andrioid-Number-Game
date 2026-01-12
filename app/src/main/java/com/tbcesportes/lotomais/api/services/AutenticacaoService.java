package com.tbcesportes.lotomais.api.services;

import com.tbcesportes.lotomais.api.models.Requisicao;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

public interface AutenticacaoService {

    @FormUrlEncoded
    @POST("login-app")
    Call<Requisicao> validarAcesso(
            @Field("usuario") String usuario,
            @Field("senha") String senha
    );

}
