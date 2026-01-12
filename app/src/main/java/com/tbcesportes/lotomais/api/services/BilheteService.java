package com.tbcesportes.lotomais.api.services;

import com.tbcesportes.lotomais.api.models.Requisicao;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface BilheteService {
    @Headers("Content-type: application/json")
    @FormUrlEncoded
    @POST("lote/create")
    Call<String> criarLote(
        //@Header("Authorization") String autorizathion,
        @Field("lote") int lote
    );

    @FormUrlEncoded
    @POST("bilhete/obterHistoricos")
    Call<Requisicao> obterHistoricos(
            //@Header("Authorization") String autorizathion,
            @Field("dt_inicial") String dataInicial,
            @Field("dt_final") String dataFinal,
            @Field("terminal") String terminal
    );

    @FormUrlEncoded
    @POST("bilhete/obterMovimentacoes")
    Call<Requisicao> obterMovimentacoes(
            //@Header("Authorization") String autorizathion,
            @Field("dt_inicial") String dataInicial,
            @Field("dt_final") String dataFinal,
            @Field("terminal") String terminal
    );

    @FormUrlEncoded
    @POST("bilhete/historicoPules")
    Call<Requisicao> historicoPules(
            //@Header("Authorization") String autorizathion,
            @Field("dt_inicial") String dataInicial,
            @Field("dt_final") String dataFinal,
            @Field("terminal") String terminal
    );

    @FormUrlEncoded
    @POST("bilhete/create")
    Call<Requisicao> criarBilhete(
            //@Header("Authorization") String autorizathion,
            @Field("bilhetes") String bilhetes
    );

    @FormUrlEncoded
    @POST("bilhete/get-repetir")
    Call<Requisicao> getPuleRepetir(
            //@Header("Authorization") String autorizathion,
            @Field("codigo") String codigo
    );

    @FormUrlEncoded
    @POST("bilhete/get-carrinho")
    Call<Requisicao> getPules(
            //@Header("Authorization") String autorizathion,
            @Field("codigo") String codigos
    );

    @FormUrlEncoded
    @POST("bilhete/get")
    Call<Requisicao> getPule(
            //@Header("Authorization") String autorizathion,
            @Field("codigo") String codigo
    );

    @FormUrlEncoded
    @POST("bilhete/cancelar")
    Call<Requisicao> cancelarPule(
            //@Header("Authorization") String autorizathion,
            @Field("codigo") String codigo,
            @Field("userid") String userid
    );

    @FormUrlEncoded
    @POST("bilhete/pagar")
    Call<Requisicao> pagarPule(
            //@Header("Authorization") String autorizathion,
            @Field("codigo") String codigo,
            @Field("userid") String userid
    );
}