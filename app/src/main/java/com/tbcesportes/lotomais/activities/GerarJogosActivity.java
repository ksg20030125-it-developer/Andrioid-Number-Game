package com.tbcesportes.lotomais.activities;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.text.InputFilter;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import com.tbcesportes.lotomais.R;
import com.tbcesportes.lotomais.api.cliente.ReqRetrofit;
import com.tbcesportes.lotomais.api.models.Bilhete;
import com.tbcesportes.lotomais.api.models.Concurso;
import com.tbcesportes.lotomais.api.models.Cotacao;
import com.tbcesportes.lotomais.api.models.Requisicao;
import com.tbcesportes.lotomais.api.services.BilheteService;
import com.tbcesportes.lotomais.api.services.ConcursosService;
import com.tbcesportes.lotomais.api.services.CotacaoService;
import com.tbcesportes.lotomais.util.BilheteAdapter;
import com.tbcesportes.lotomais.util.MinMaxFilter;
import com.tbcesportes.lotomais.util.Session;
import com.tbcesportes.lotomais.util.SessionPersistence;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class GerarJogosActivity extends AppCompatActivity {

    private Session session;
    private SessionPersistence session_persistence;

    private Requisicao obj_requisicao;
    private ArrayList<String> pules;

    private int lote;

    private List<Integer> numerosEscolhidos;
    private double valor_aposta;

    private Spinner spinnerConcurso;
    private Spinner spinnerCotacao;
    private Spinner spinnerTipo;

    private EditText lotes_qtd_jogos;

    private RecyclerView recyclerView;
    private ArrayList<Bilhete> bilhetes;
    private Button btnFinalizar;
    private Button btnGerar;
    private TextView titleGerar;

    private ProgressDialog mProgressDialog;

    private Requisicao obj_concursos;
    private Requisicao obj_cotacoes;

    private int qtd_jogos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gerar_jogos);

        bilhetes = new ArrayList<>();

        spinnerTipo  = (Spinner) findViewById(R.id.spinner_tipo_gerar);
        btnFinalizar = findViewById(R.id.btn_finalizar);
        btnGerar     = (Button) findViewById(R.id.btn_gerar);
        titleGerar   = findViewById(R.id.title_gerar);
        recyclerView = (RecyclerView) findViewById(R.id.recycler_pules_gerar);

        spinnerConcurso   = (Spinner) findViewById(R.id.spinner_concurso_gerar);
        spinnerCotacao    = (Spinner) findViewById(R.id.spinner_cotacao_gerar);
        lotes_qtd_jogos = (EditText) findViewById(R.id.lotes_qtd_jogos);

        lotes_qtd_jogos.setText("1");
        lotes_qtd_jogos.setFilters(new InputFilter[]{ new MinMaxFilter("1", "10")});

        numerosEscolhidos = new ArrayList<>();
        session_persistence = new SessionPersistence(getApplicationContext());

        pules = new ArrayList<String>();

        btnFinalizar.setVisibility(View.INVISIBLE);
        titleGerar.setVisibility(View.INVISIBLE);
        recyclerView.setVisibility(View.INVISIBLE);
        btnGerar.setVisibility(View.INVISIBLE);

        ArrayAdapter<String> adapterTipo;
        String [] tipos = {"Tipo de Aposta","Seninha","Quininha", "Lotinha"};
        adapterTipo = new ArrayAdapter<String> (this,android.R.layout.simple_spinner_item,tipos);
        spinnerTipo.setAdapter(adapterTipo);

        mProgressDialog = new ProgressDialog(this);
        mProgressDialog.setIndeterminate(true);

        spinnerTipo.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                popularConcurso();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                clearAll();
            }
        });

        spinnerConcurso.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                clearRecycler();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spinnerCotacao.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                clearRecycler();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        btnGerar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                escolheValor();
            }
        });
    }

    private void clearAll(){
        btnFinalizar.setVisibility(View.INVISIBLE);
        titleGerar.setVisibility(View.INVISIBLE);
        btnGerar.setVisibility(View.INVISIBLE);

        ArrayAdapter<String> adapterConcurso;
        adapterConcurso   = new ArrayAdapter<String> (this,android.R.layout.simple_spinner_item, new String[] {""});
        adapterConcurso.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerConcurso.setAdapter(adapterConcurso);

        ArrayAdapter<String> adapterCotacao;
        adapterCotacao = new ArrayAdapter<String> (this,android.R.layout.simple_spinner_item, new String[] {""});
        adapterCotacao.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCotacao.setAdapter(adapterCotacao);

        clearRecycler();
    }

    private void clearRecycler(){
        recyclerView.setVisibility(View.INVISIBLE);

        bilhetes.clear();
        RecyclerView.LayoutManager layout = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        recyclerView.setLayoutManager(layout);
        recyclerView.setAdapter(new BilheteAdapter(bilhetes,this));
    }

    private void popularConcurso(){
        int posicao = spinnerTipo.getSelectedItemPosition();

        clearAll();

        if(posicao == 0){
            Toast.makeText(getApplicationContext(),"Escolha o Tipo de Aposta!",Toast.LENGTH_SHORT).show();
        }else{
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(ReqRetrofit.BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            mProgressDialog.setMessage("Carregando concursos...");
            mProgressDialog.show();

            final ConcursosService service = retrofit.create(ConcursosService.class);
            Call<Requisicao> request = service.obterConcursos(posicao);
            request.enqueue(new Callback<Requisicao>() {
                @Override
                public void onResponse(Call<Requisicao> call, Response<Requisicao> response) {
                    mProgressDialog.dismiss();
                    if (!response.isSuccessful()){
                        Toast.makeText(getApplicationContext(),"Falha na comunicação com o servidor! - ",Toast.LENGTH_LONG).show();
                    } else {
                        obj_concursos = response.body();
                        if(!obj_concursos.Error){
                            popularConcursos();
                            popularCotacao();
                        }
                        else{ Toast.makeText(getApplicationContext(),obj_concursos.Message,Toast.LENGTH_LONG).show();}
                    }
                }
                @Override
                public void onFailure(Call<Requisicao> call, Throwable t) {
                    mProgressDialog.dismiss();
                    Toast.makeText(getApplicationContext(),"Falha na comunicação com o servidor! - ",Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    private void popularConcursos(){
        String [] concursos = new String[obj_concursos.concursos.size()];
        for(int i = 0; i < obj_concursos.concursos.size(); i++){
            concursos[i] = obj_concursos.concursos.get(i).getTexto_select();
        }

        ArrayAdapter<String> adapterConcurso;
        adapterConcurso   = new ArrayAdapter<String> (this,android.R.layout.simple_spinner_item,concursos);
        adapterConcurso.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerConcurso.setAdapter(adapterConcurso);


    }

    private void popularCotacao(){
        int posicao = spinnerTipo.getSelectedItemPosition();
        btnGerar.setVisibility(View.VISIBLE);
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(ReqRetrofit.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        mProgressDialog.setMessage("Carregando cotações...");
        mProgressDialog.show();

        final CotacaoService service2 = retrofit.create(CotacaoService.class);
        Call<Requisicao> request2 = service2.obterCotacoes(posicao);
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

    private void popularCotacoes(){
        String [] cotacoes = new String[obj_cotacoes.cotacoes.size()];
        for(int i = 0; i < obj_cotacoes.cotacoes.size(); i++){
            cotacoes[i] = obj_cotacoes.cotacoes.get(i).getTexto_select();
        }

        ArrayAdapter<String> adapterCotacao;
        adapterCotacao = new ArrayAdapter<String> (this,android.R.layout.simple_spinner_item,cotacoes);
        adapterCotacao.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerCotacao.setAdapter(adapterCotacao);
    }

    public int limiteNumeros(){
        int i;
        String escolha;

        escolha = spinnerCotacao.getSelectedItem().toString();
        i = escolha.indexOf(" ");
        escolha = escolha.substring(0, i);

        return Integer.parseInt(escolha);
    }

    public void gerarJogos(){
        bilhetes.clear();

        qtd_jogos = Integer.parseInt(lotes_qtd_jogos.getText().toString());

        int index_tipo       = spinnerTipo.getSelectedItemPosition();
        int index_concurso   = spinnerConcurso.getSelectedItemPosition();
        int index_cotacao    = spinnerCotacao.getSelectedItemPosition();

        btnFinalizar.setVisibility(View.VISIBLE);
        titleGerar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.VISIBLE);

        Cotacao c = new Cotacao();
        Concurso con = new Concurso();

        con.setId(obj_concursos.concursos.get(index_concurso).getId());
        con.setNumero_id(obj_concursos.concursos.get(index_concurso).getNumero_id());
        con.setTipo_aposta(index_tipo == 1 ? "Seninha" : (index_tipo == 2 ? "Quininha" : "Lotinha"));
        con.setData_fim(obj_concursos.concursos.get(index_concurso).getData_fim().toString());

        c.setId(obj_cotacoes.cotacoes.get(index_cotacao).getId());
        c.setTipo_aposta(index_tipo == 1 ? "Seninha" : (index_tipo == 2 ? "Quininha" : "Lotinha"));
        c.setQuantidade_numeros(limiteNumeros());
        c.setValor_normal(obj_cotacoes.cotacoes.get(index_cotacao).getValor_normal());

        ArrayList<Integer> list = new ArrayList<Integer>();


        if(index_tipo == 1) {
            for (int y = 1; y < 61; y++) {
                list.add(new Integer(y));
            }
        }else if(index_tipo == 2) {
            for (int y = 1; y < 81; y++) {
                list.add(new Integer(y));
            }
        }else if(index_tipo == 3) {
            for (int y = 1; y < 26; y++) {
                list.add(new Integer(y));
            }
        }

        for(int i = 0; i < qtd_jogos; i++) {
            Collections.shuffle(list);
            Bilhete b = new Bilhete();

            b.setConcurso(con);
            b.setCotacao(c);
            b.setCodigo("0");
            b.setValor(valor_aposta);

            numerosEscolhidos = new ArrayList<>();

            for (int z = 1; z <= limiteNumeros(); z++) {
                numerosEscolhidos.add(list.get(z));
            }
            b.setNumeros(numerosEscolhidos);
            bilhetes.add(b);
        }

        RecyclerView.LayoutManager layout = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        recyclerView.setLayoutManager(layout);
        recyclerView.setAdapter(new BilheteAdapter(bilhetes,this));

        titleGerar.setText("Jogos Gerados: " + bilhetes.size());
    }

    private void escolheValor() {
        final Cotacao cotacao = obj_cotacoes.cotacoes.get(spinnerCotacao.getSelectedItemPosition());

        LayoutInflater layoutInflater = LayoutInflater.from(GerarJogosActivity.this);
        View promptView = layoutInflater.inflate(R.layout.bilhete_valor, null);

        AlertDialog.Builder builder = new AlertDialog.Builder(GerarJogosActivity.this);
        builder.setMessage("Escolha o Valor. \nMínimo: "+cotacao.getMin_aposta()+"\nMáximo: "+cotacao.getMax_aposta());
        builder.setView(promptView);

        final EditText input = (EditText) promptView.findViewById(R.id.edit_bilhete_valor);

        builder.setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                if(input.getText().toString().isEmpty()){
                    Toast.makeText(getApplicationContext(),"Valor obrigatório!",Toast.LENGTH_SHORT).show();
                }else{
                    double valor = Double.parseDouble(input.getText().toString());

                    if(valor > cotacao.getMax_aposta()){
                        Toast.makeText(getApplicationContext(),"Valor acima do máximo permitido!",Toast.LENGTH_SHORT).show();
                    }else if(valor < cotacao.getMin_aposta()){
                        Toast.makeText(getApplicationContext(),"Valor abaixo do mínimo permitido!",Toast.LENGTH_SHORT).show();
                    }else{
                        valor_aposta = valor;

                        dialog.dismiss();

                        gerarJogos();
                    }
                }
            }
        });
        builder.setNegativeButton(android.R.string.cancel, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        AlertDialog alert = builder.create();
        alert.show();
    }

    public void telaPules(){
        bilhetes = new ArrayList<Bilhete>();
        session.set("jogos", bilhetes);
        recyclerView.setAdapter(new BilheteAdapter(bilhetes,this));

        startActivity(new Intent(this, PulesActivity.class));
        finish();
    }

    public void criarPule(View v){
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

        final BilheteService service = retrofit.create(BilheteService.class);
        lote = 0;

        mProgressDialog.setMessage("Criando Jogos...");
        mProgressDialog.show();

        Call<String> requestLote = service.criarLote(1);

        requestLote.enqueue(new Callback<String>() {
            @Override
            public void onResponse(Call<String> call, Response<String> response) {
                if (!response.isSuccessful()){
                    Toast.makeText(getApplicationContext(),"Falha na comunicação com o servidor!",Toast.LENGTH_SHORT).show();
                } else {
                    lote = Integer.parseInt(response.body().toString());

                    Gson gson = new Gson();

                    for(int b = 0; b < bilhetes.size(); b++){
                        bilhetes.get(b).setLote(lote);
                        bilhetes.get(b).setUsuario_id(session_persistence.get("usuario_id").toString());
                        bilhetes.get(b).setTerminal_id(session_persistence.get("terminal_id").toString());
                    }

                    String json = gson.toJson(bilhetes);

                    Call<Requisicao> request = service.criarBilhete(json);

                    request.enqueue(new Callback<Requisicao>() {
                        @Override
                        public void onResponse(Call<Requisicao> call, Response<Requisicao> response) {
                            mProgressDialog.dismiss();

                            if (!response.isSuccessful()){
                                Toast.makeText(getApplicationContext(),"Falha na comunicação com o servidor!",Toast.LENGTH_SHORT).show();
                            } else {
                                obj_requisicao = response.body();
                                if(!obj_requisicao.Error){
                                    String codigos = obj_requisicao.bilhete.getCodigo();
                                    String[] separated = codigos.split(",");
                                    for (String item : separated) {
                                        pules.add(item);
                                    }

                                    Toast.makeText(getApplicationContext(),"Jogos Criados",Toast.LENGTH_SHORT).show();
                                    session.set("pules", pules);

                                    telaPules();
                                }else{
                                    Toast.makeText(getApplicationContext(),obj_requisicao.Message,Toast.LENGTH_SHORT).show();
                                }
                            }
                        }
                        @Override
                        public void onFailure(Call<Requisicao> call, Throwable t) {
                            mProgressDialog.dismiss();

                            Toast.makeText(getApplicationContext(),"Falha na comunicação com o servidor!",Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
            @Override
            public void onFailure(Call<String> call, Throwable t) {
                mProgressDialog.dismiss();

                Toast.makeText(getApplicationContext(),"2 Falha na comunicação com o servidor!",Toast.LENGTH_SHORT).show();
            }
        });
    }
}