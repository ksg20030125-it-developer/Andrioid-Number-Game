package com.tbcesportes.lotomais.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

import com.tbcesportes.lotomais.R;
import com.tbcesportes.lotomais.api.cliente.ReqRetrofit;
import com.tbcesportes.lotomais.api.models.Bilhete;
import com.tbcesportes.lotomais.api.models.Requisicao;
import com.tbcesportes.lotomais.api.services.BilheteService;
import com.tbcesportes.lotomais.util.BilheteAdapter;
import com.tbcesportes.lotomais.util.Session;
import com.tbcesportes.lotomais.util.SessionPersistence;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class CarrinhoActivity extends AppCompatActivity {

    private Session session;
    private SessionPersistence session_persistence;

    private ArrayList<Bilhete> bilhetes;

    private RecyclerView recyclerView;

    private Requisicao obj_requisicao;

    private int max_jogos;

    private ArrayList<String> pules;

    private ProgressDialog mProgressDialog;

    private Button btnLimpar, btnFinalizar;
    private TextView carrinho_vazio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_carrinho);

        recyclerView = (RecyclerView) findViewById(R.id.recycler_bilhetes);
        RecyclerView.LayoutManager layout = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);

        btnLimpar = (Button) findViewById(R.id.btn_limpar_carrinho);
        btnFinalizar = (Button) findViewById(R.id.btn_finalizar);
        carrinho_vazio = (TextView) findViewById(R.id.label_carrinho_vazio);

        session = new Session();
        session_persistence = new SessionPersistence(getApplicationContext());

        pules = new ArrayList<String>();

        if (session.get("jogos") == null) {
            bilhetes = new ArrayList<>();
        } else {
            bilhetes = (ArrayList<Bilhete>) session.get("jogos");
        }

        max_jogos = bilhetes.size();

        if (max_jogos == 0) {
            btnLimpar.setVisibility(View.INVISIBLE);
            btnFinalizar.setVisibility(View.INVISIBLE);
            carrinho_vazio.setVisibility(View.VISIBLE);
        } else {
            btnLimpar.setVisibility(View.VISIBLE);
            btnFinalizar.setVisibility(View.VISIBLE);
            carrinho_vazio.setVisibility(View.INVISIBLE);
        }

        recyclerView.setLayoutManager(layout);
        recyclerView.setAdapter(new BilheteAdapter(bilhetes, this));

        mProgressDialog = new ProgressDialog(this);
        mProgressDialog.setIndeterminate(true);
        mProgressDialog.setMessage("Criando Jogos...");
    }

    public void limparCarrinho(View v) {
        bilhetes = new ArrayList<>();
        session.set("jogos", bilhetes);
        recyclerView.setAdapter(new BilheteAdapter(bilhetes, this));

        startActivity(new Intent(this, HomeActivity.class));
        finish();
    }

    public void telaPules() {
        bilhetes = new ArrayList<>();
        session.set("jogos", bilhetes);
        recyclerView.setAdapter(new BilheteAdapter(bilhetes, this));

        startActivity(new Intent(this, PulesActivity.class));
        finish();
    }

    public void criarPule(View v) {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        OkHttpClient client = new OkHttpClient.Builder()
                .readTimeout(60, TimeUnit.SECONDS)
                .connectTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .addInterceptor(interceptor)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(ReqRetrofit.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .client(client)
                .build();

        mProgressDialog.show();

        final BilheteService service = retrofit.create(BilheteService.class);

        Gson gson = new Gson();

        // Save original bilhetes with numeros list before sending to server
        session.set("original_bilhetes", bilhetes);

        for (int b = 0; b < bilhetes.size(); b++) {
            if (bilhetes.get(b).getLote() > 0) {

            } else {
                bilhetes.get(b).setLote(0);
            }
            bilhetes.get(b).setUsuario_id(session_persistence.get("usuario_id").toString());
            bilhetes.get(b).setTerminal_id(session_persistence.get("terminal_id").toString());
        }

        String json = gson.toJson(bilhetes);
        android.util.Log.d("CarrinhoActivity", "JSON being sent to server: " + json);
        Call<Requisicao> request = service.criarBilhete(json);

        request.enqueue(new Callback<Requisicao>() {
            @Override
            public void onResponse(Call<Requisicao> call, Response<Requisicao> response) {
                mProgressDialog.dismiss();

                if (!response.isSuccessful()) {
                    Toast.makeText(getApplicationContext(), "Falha na comunicação com o servidor!", Toast.LENGTH_SHORT)
                            .show();
                } else {
                    obj_requisicao = response.body();
                    if (!obj_requisicao.Error) {
                        String codigos = obj_requisicao.bilhete.getCodigo();
                        String[] separated = codigos.split(",");
                        for (String item : separated) {
                            pules.add(item);
                        }

                        Toast.makeText(getApplicationContext(), "Jogos Criados", Toast.LENGTH_SHORT).show();
                        session.set("pules", pules);

                        telaPules();
                    } else {
                        Toast.makeText(getApplicationContext(), obj_requisicao.Message, Toast.LENGTH_SHORT).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<Requisicao> call, Throwable t) {
                mProgressDialog.dismiss();

                Toast.makeText(getApplicationContext(), "Falha na comunicação com o servidor!", Toast.LENGTH_SHORT)
                        .show();
            }
        });
    }
}
