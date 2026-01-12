package com.tbcesportes.lotomais.activities;

import android.app.ProgressDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.widget.Toast;

import java.util.ArrayList;

import com.tbcesportes.lotomais.R;
import com.tbcesportes.lotomais.api.cliente.ReqRetrofit;
import com.tbcesportes.lotomais.api.models.Cotacao;
import com.tbcesportes.lotomais.api.models.Requisicao;
import com.tbcesportes.lotomais.api.services.CotacaoService;
import com.tbcesportes.lotomais.util.CotacaoAdapter;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class CotacoesActivity extends AppCompatActivity {

    private ArrayList<Cotacao> cotacoes;
    private Requisicao obj_cotacoes;
    private RecyclerView recyclerView;

    private ProgressDialog mProgressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cotacoes);

        cotacoes = new ArrayList<>();

        mProgressDialog = new ProgressDialog(this);
        mProgressDialog.setIndeterminate(true);
        mProgressDialog.setMessage("Carregando...");

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(ReqRetrofit.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        final CotacaoService service2 = retrofit.create(CotacaoService.class);
        Call<Requisicao> request2 = service2.obterCotacoesTela(1);

        mProgressDialog.show();

        request2.enqueue(new Callback<Requisicao>() {
            @Override
            public void onResponse(Call<Requisicao> call, Response<Requisicao> response) {
                mProgressDialog.dismiss();

                if (!response.isSuccessful()){
                    Toast.makeText(getApplicationContext(),"Falha na comunicação com o servidor!",Toast.LENGTH_LONG).show();
                } else {
                    obj_cotacoes = response.body();
                    if(!obj_cotacoes.Error){ popularCotacoes(); }
                    else{ Toast.makeText(getApplicationContext(),obj_cotacoes.Message,Toast.LENGTH_LONG).show();}
                }
            }
            @Override
            public void onFailure(Call<Requisicao> call, Throwable t) {
                mProgressDialog.dismiss();
                Toast.makeText(getApplicationContext(),"Falha na comunicação com o servidor!",Toast.LENGTH_LONG).show();
            }
        });
    }

    private void popularCotacoes() {
        RecyclerView.LayoutManager layout = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);

        for(int i = 0; i < obj_cotacoes.cotacoes.size(); i++){
            cotacoes.add(obj_cotacoes.cotacoes.get(i));
        }

        recyclerView = (RecyclerView) findViewById(R.id.recycler_cotacoes);
        recyclerView.setLayoutManager(layout);
        recyclerView.setAdapter(new CotacaoAdapter(cotacoes,this));
    }
}
