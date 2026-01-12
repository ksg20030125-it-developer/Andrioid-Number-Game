package com.tbcesportes.lotomais.api.services;

import com.tbcesportes.lotomais.api.models.Requisicao;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

public interface ConcursosService {

    @FormUrlEncoded
    @POST("concursos")
    Call<Requisicao> obterConcursos(
            @Field("tipo_aposta_id") Integer tipo_aposta_id
    );

    @FormUrlEncoded
    @POST("concurso/resultado")
    Call<Requisicao> getResultado(
            @Field("tipo_aposta_id") Integer tipo_aposta_id,
            @Field("codigo") String codigo
    );

}
