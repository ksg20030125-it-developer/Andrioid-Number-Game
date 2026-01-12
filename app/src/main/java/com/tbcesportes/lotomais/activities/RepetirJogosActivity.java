package com.tbcesportes.lotomais.activities;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import com.tbcesportes.lotomais.R;
import com.tbcesportes.lotomais.api.cliente.ReqRetrofit;
import com.tbcesportes.lotomais.api.models.Bilhete;
import com.tbcesportes.lotomais.api.models.Cotacao;
import com.tbcesportes.lotomais.api.models.Requisicao;
import com.tbcesportes.lotomais.api.services.BilheteService;
import com.tbcesportes.lotomais.api.services.ConcursosService;
import com.tbcesportes.lotomais.api.services.CotacaoService;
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

public class RepetirJogosActivity extends AppCompatActivity {

    private Spinner spinnerConcurso;
    private Spinner spinnerCotacao;
    private Spinner spinnerTeimosinha;

    private TextView tvContadorJogos;
    private ImageView botaoCarrinho;

    private Button btnRepetir;
    private int quantidadeNumerosEscolhidos;
    private List<Integer> numerosEscolhidos;
    private EditText edtStringBusca;
    private Button btnConsultar;
    private ConstraintLayout layoutTipo;
    private ScrollView layoutNumber;
    private RecyclerView recyclerView;
    private ArrayList<Bilhete> bilhetes;
    private ArrayList<Bilhete> bilhetes_new;
    private ProgressDialog mProgressDialog;
    private String codigoBilhete;
    private SessionPersistence session_persistence;
    private Requisicao pule;
    private int lote;
    private Bilhete bilhete;
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    Locale localeBR = new Locale( "pt", "BR" );
    NumberFormat nf = NumberFormat.getCurrencyInstance(localeBR);
    private Requisicao obj_concursos;
    private Requisicao obj_cotacoes;

    private Session session;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_repetir_jogos);

        bilhetes = new ArrayList<>();

        spinnerConcurso     = (Spinner) findViewById(R.id.spinner_concurso);
        spinnerCotacao      = (Spinner) findViewById(R.id.spinner_cotacao);
        spinnerTeimosinha   = (Spinner) findViewById(R.id.spinner_teimosinha);
        btnConsultar        = (Button)   findViewById(R.id.btn_consultar);
        edtStringBusca      = (EditText) findViewById(R.id.edt_string_consulta);
        layoutTipo          = (ConstraintLayout) findViewById(R.id.layout_tipo);
        layoutNumber        = (ScrollView) findViewById(R.id.number_pules_repetir);
        btnRepetir          = (Button) findViewById(R.id.btn_repetir);
        recyclerView        = (RecyclerView) findViewById(R.id.recycler_pules_repetir);

        layoutTipo.setVisibility(View.INVISIBLE);
        layoutNumber.setVisibility(View.INVISIBLE);
        btnRepetir.setVisibility(View.INVISIBLE);
        recyclerView.setVisibility(View.INVISIBLE);

        ArrayAdapter<String> adapterConcurso;
        ArrayAdapter<String> adapterTeimosinha;
        numerosEscolhidos = new ArrayList<>();
        ArrayList<String> concursos = new ArrayList<>();
        ArrayList<String> teimosinha = new ArrayList<>();

        adapterConcurso = new ArrayAdapter<String> (this,android.R.layout.simple_spinner_item,concursos);
        adapterTeimosinha = new ArrayAdapter<String> (this,android.R.layout.simple_spinner_item,teimosinha);

        adapterConcurso.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        adapterTeimosinha.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        session_persistence = new SessionPersistence(getApplicationContext());
        mProgressDialog = new ProgressDialog(this);
        mProgressDialog.setIndeterminate(true);
        mProgressDialog.setMessage("Carregando...");
        btnRepetir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                criarJogo(v);
            }
        });

    }

    private void clearRecycler(){
        recyclerView.setVisibility(View.INVISIBLE);

        bilhetes.clear();
        RecyclerView.LayoutManager layout = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        recyclerView.setLayoutManager(layout);
        recyclerView.setAdapter(new BilheteAdapter(bilhetes,this));
    }

    public void consultar(View view){

        // Busca pela string digitada
        codigoBilhete = edtStringBusca.getText().toString();

        // Busca e retorna o bilhete
        if(codigoBilhete.equals("")){
            Toast.makeText(getApplicationContext(),"Campo obrigatório!",Toast.LENGTH_SHORT).show();
        }else{
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(ReqRetrofit.BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            final BilheteService service = retrofit.create(BilheteService.class);
            Call<Requisicao> request = service.getPuleRepetir(codigoBilhete);

            mProgressDialog.show();

            request.enqueue(new Callback<Requisicao>() {
                @Override
                public void onResponse(Call<Requisicao> call, Response<Requisicao> response) {
                    mProgressDialog.dismiss();

                    if (!response.isSuccessful()){
                        Toast.makeText(getApplicationContext(),"Falha na comunicação com o servidor!1"+response.message() ,Toast.LENGTH_LONG).show();
                    } else {
                        pule = response.body();

                        if(!pule.Error){
                            limparNumeros();
                            popularCards();
                        }
                        else{Toast.makeText(getApplicationContext(),pule.Message,Toast.LENGTH_LONG).show();}
                    }
                }
                @Override
                public void onFailure(Call<Requisicao> call, Throwable t) {
                    mProgressDialog.dismiss();

                    Toast.makeText(getApplicationContext(),"Falha na comunicação com o servidor!2"+t.getMessage(),Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    private void popularTeimosinhas(){
        int qtde_concursos = obj_concursos.concursos.size();
        int index_selecionado = spinnerConcurso.getSelectedItemPosition();

        int qtde_teimosinhas = qtde_concursos - index_selecionado;

        String [] teimosinhas = new String[qtde_teimosinhas];
        for(int i = 0; i < qtde_teimosinhas; i++){
            teimosinhas[i] = "Teimosinha "+i;
        }

        ArrayAdapter<String> adapterTeimosinha;

        adapterTeimosinha = new ArrayAdapter<String> (this,android.R.layout.simple_spinner_item,teimosinhas);
        adapterTeimosinha.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTeimosinha.setAdapter(adapterTeimosinha);
    }

    protected void popularCards() {
        bilhetes = new ArrayList<>();
        TextView tvContador;
        RecyclerView.LayoutManager layout = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        //clearRecycler();

        for(int i = 0; i < pule.bilhetes.size(); i++){
            bilhetes.add(pule.bilhetes.get(i));
        }

        int tipo;

        if(bilhetes.size() == 0) {
            Toast.makeText(getApplicationContext(),"Sem resultado do servidor!",Toast.LENGTH_LONG).show();
            return;
        }

        if (bilhetes.get(0).getCotacao().getTipo_aposta().equalsIgnoreCase("Seninha")) {
            tipo = 1;
        } else if (bilhetes.get(0).getCotacao().getTipo_aposta().equalsIgnoreCase("Quininha")) {
            tipo = 2;
        } else {
            tipo = 3;
        }

        if(bilhetes.size() == 1) {
            LinearLayout ln1        = (LinearLayout) findViewById(R.id.ln1);
            LinearLayout ln2        = (LinearLayout) findViewById(R.id.ln2);
            LinearLayout ln3        = (LinearLayout) findViewById(R.id.ln3);
            LinearLayout ln4        = (LinearLayout) findViewById(R.id.ln4);
            LinearLayout ln5        = (LinearLayout) findViewById(R.id.ln5);
            LinearLayout ln6        = (LinearLayout) findViewById(R.id.ln6);
            LinearLayout ln7        = (LinearLayout) findViewById(R.id.ln7);
            LinearLayout ln8        = (LinearLayout) findViewById(R.id.ln8);
            LinearLayout ln9        = (LinearLayout) findViewById(R.id.ln9);
            LinearLayout ln10        = (LinearLayout) findViewById(R.id.ln10);
            LinearLayout ln11        = (LinearLayout) findViewById(R.id.ln11);

            if (bilhetes.get(0).getCotacao().getTipo_aposta().equalsIgnoreCase("Seninha")) {
                tipo = 1;

                ln1.setVisibility(View.GONE);
                ln2.setVisibility(View.GONE);
                ln3.setVisibility(View.GONE);
                ln4.setVisibility(View.GONE);

                ln5.setVisibility(View.VISIBLE);
                ln6.setVisibility(View.VISIBLE);
                ln7.setVisibility(View.VISIBLE);
                ln8.setVisibility(View.VISIBLE);
                ln9.setVisibility(View.VISIBLE);
                ln10.setVisibility(View.VISIBLE);
                ln11.setVisibility(View.VISIBLE);

            } else if (bilhetes.get(0).getCotacao().getTipo_aposta().equalsIgnoreCase("Quininha")) {
                tipo = 2;
                ln1.setVisibility(View.VISIBLE);
                ln2.setVisibility(View.VISIBLE);
                ln3.setVisibility(View.VISIBLE);
                ln4.setVisibility(View.VISIBLE);
                ln5.setVisibility(View.VISIBLE);

                ln6.setVisibility(View.VISIBLE);
                ln7.setVisibility(View.VISIBLE);
                ln8.setVisibility(View.VISIBLE);
                ln9.setVisibility(View.VISIBLE);
                ln10.setVisibility(View.VISIBLE);
                ln11.setVisibility(View.VISIBLE);
            } else {
                tipo = 3;
                ln1.setVisibility(View.GONE);
                ln2.setVisibility(View.GONE);
                ln3.setVisibility(View.GONE);
                ln4.setVisibility(View.GONE);

                ln5.setVisibility(View.GONE);
                ln6.setVisibility(View.GONE);
                ln7.setVisibility(View.GONE);
                ln8.setVisibility(View.GONE);
                ln9.setVisibility(View.GONE);
                ln10.setVisibility(View.GONE);
                ln11.setVisibility(View.GONE);
            }

            quantidadeNumerosEscolhidos = bilhetes.get(0).getCotacao().getQuantidade_numeros();
            numerosEscolhidos = new ArrayList<Integer>();
            String[] numeros = bilhetes.get(0).getNumbers().split("-");

            for (int i = 0; i < quantidadeNumerosEscolhidos; i++) {
                int numero = Integer.parseInt(numeros[i].trim());
                numerosEscolhidos.add(numero);
                ToggleButton button = (ToggleButton) findViewById(getResources().getIdentifier("btn_repetir" + numero, "id",
                        this.getPackageName()));
                button.setChecked(true);
            }
            layoutNumber.setVisibility(View.VISIBLE);
        }
        else {
            RecyclerView.LayoutManager layoutRecyclerView = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
            recyclerView.setLayoutManager(layoutRecyclerView);
            recyclerView.setAdapter(new BilheteAdapter(bilhetes,this));
            recyclerView.setVisibility(View.VISIBLE);
        }

        popularConcurso(tipo);
        popularCotacao(tipo);

        tvContador = (TextView) findViewById(R.id.tvContador);


        String contador = String.format ("%02d", quantidadeNumerosEscolhidos);
        tvContador.setText("[ " + contador + " ]");

        if(bilhetes.size() > 0) {
            layoutTipo.setVisibility(View.VISIBLE);
            btnRepetir.setVisibility(View.VISIBLE);
        }

    }

    protected void popularCotacao(int tipo){

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(ReqRetrofit.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        mProgressDialog.show();

        final CotacaoService service2 = retrofit.create(CotacaoService.class);
        Call<Requisicao> request2 = service2.obterCotacoes(tipo);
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
    protected void popularConcurso(int posicao){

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
        spinnerConcurso.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                popularTeimosinhas();

            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        popularTeimosinhas();
    }

    public void criarJogo(View view){
        if(spinnerConcurso.getSelectedItemPosition() == -1){
            Toast.makeText(getApplicationContext(),"Selecione um concurso!",Toast.LENGTH_LONG).show();
        }else if(spinnerCotacao.getSelectedItemPosition() == -1){
            Toast.makeText(getApplicationContext(),"Selecione uma cotação!",Toast.LENGTH_LONG).show();
        }else {
            if(layoutNumber.getVisibility() == View.VISIBLE) {
                if (quantidadeNumerosEscolhidos == limiteNumeros()) {
                    final Cotacao cotacao = obj_cotacoes.cotacoes.get(spinnerCotacao.getSelectedItemPosition());

                    LayoutInflater layoutInflater = LayoutInflater.from(RepetirJogosActivity.this);
                    View promptView = layoutInflater.inflate(R.layout.bilhete_valor, null);

                    AlertDialog.Builder builder = new AlertDialog.Builder(RepetirJogosActivity.this);
                    builder.setMessage("Escolha o Valor. \nMínimo: " + cotacao.getMin_aposta() + "\nMáximo: " + cotacao.getMax_aposta());
                    builder.setView(promptView);

                    final EditText input = (EditText) promptView.findViewById(R.id.edit_bilhete_valor);
                    input.setText(String.valueOf(pule.bilhetes.get(0).getValor()));
                    builder.setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            double valor = Double.parseDouble(input.getText().toString());
                            if (valor > cotacao.getMax_aposta()) {
                                Toast.makeText(getApplicationContext(), "Valor acima do máximo permitido!", Toast.LENGTH_SHORT).show();
                            } else if (valor < cotacao.getMin_aposta()) {
                                Toast.makeText(getApplicationContext(), "Valor abaixo do mínimo permitido!", Toast.LENGTH_SHORT).show();
                            } else {
                                int teimosinha = spinnerTeimosinha.getSelectedItemPosition();

                                if (session.get("jogos") == null) {
                                    bilhetes = new ArrayList<>();
                                } else {
                                    bilhetes = (ArrayList<Bilhete>) session.get("jogos");
                                }

                                for (int i = 0; i <= teimosinha; i++) {
                                    Bilhete bilhete = new Bilhete();
                                    bilhete.setConcurso(obj_concursos.concursos.get(spinnerConcurso.getSelectedItemPosition() + i));
                                    bilhete.setCotacao(cotacao);
                                    bilhete.setValor(valor);
                                    bilhete.setNumeros(numerosEscolhidos);

                                    bilhetes.add(bilhete);
                                }

                                session.set("jogos", bilhetes);

//                            String numero_jogos = String.format("%02d", bilhetes.size());
//                            tvContadorJogos.setText(numero_jogos);
                                Intent carrinho = new Intent(RepetirJogosActivity.this, CarrinhoActivity.class);
                                startActivity(carrinho);
                                finish();
                                dialog.dismiss();
                                Toast.makeText(getApplicationContext(), "Jogo Adicionado!", Toast.LENGTH_SHORT).show();
//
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
                } else {
                    Toast.makeText(getApplicationContext(), "Escolha " + limiteNumeros() + " números!", Toast.LENGTH_LONG).show();
                }
            }
            else if(recyclerView.getVisibility() == View.VISIBLE) {
                final Cotacao cotacao = obj_cotacoes.cotacoes.get(spinnerCotacao.getSelectedItemPosition());

                LayoutInflater layoutInflater = LayoutInflater.from(RepetirJogosActivity.this);
                View promptView = layoutInflater.inflate(R.layout.bilhete_valor, null);

                AlertDialog.Builder builder = new AlertDialog.Builder(RepetirJogosActivity.this);
                builder.setMessage("Escolha o Valor. \nMínimo: " + cotacao.getMin_aposta() + "\nMáximo: " + cotacao.getMax_aposta());
                builder.setView(promptView);

                final EditText input = (EditText) promptView.findViewById(R.id.edit_bilhete_valor);

                builder.setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        double valor = Double.parseDouble(input.getText().toString());
                        if (valor > cotacao.getMax_aposta()) {
                            Toast.makeText(getApplicationContext(), "Valor acima do máximo permitido!", Toast.LENGTH_SHORT).show();
                        } else if (valor < cotacao.getMin_aposta()) {
                            Toast.makeText(getApplicationContext(), "Valor abaixo do mínimo permitido!", Toast.LENGTH_SHORT).show();
                        } else {
                            int teimosinha = spinnerTeimosinha.getSelectedItemPosition();

                            bilhetes_new = new ArrayList<>();

                            for (int j = 0; j < bilhetes.size(); j++) {
                                for (int i = 0; i <= teimosinha; i++) {
                                    Bilhete bilhete = new Bilhete();
                                    bilhete.setConcurso(obj_concursos.concursos.get(spinnerConcurso.getSelectedItemPosition() + i));
                                    bilhete.setCotacao(cotacao);
                                    bilhete.setValor(valor);
                                    bilhete.setNumeros(bilhetes.get(j).getNumeros());

                                    bilhetes_new.add(bilhete);
                                }
                            }

                            session.set("jogos", bilhetes_new);

    //                            String numero_jogos = String.format("%02d", bilhetes.size());
    //                            tvContadorJogos.setText(numero_jogos);
                            Intent carrinho = new Intent(RepetirJogosActivity.this, CarrinhoActivity.class);
                            startActivity(carrinho);
                            finish();
                            dialog.dismiss();
                            Toast.makeText(getApplicationContext(), "Jogo Adicionado!", Toast.LENGTH_SHORT).show();
    //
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
        }
    }

    public void repetir(){

        if(bilhetes.size() > 1){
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
            lote = 0;

            mProgressDialog.setMessage("Preparando lotes...");
            mProgressDialog.show();

            Call<String> requestLote = service.criarLote(1);

            requestLote.enqueue(new Callback<String>() {
                @Override
                public void onResponse(Call<String> call, Response<String> response) {
                    if (!response.isSuccessful()){
                        Toast.makeText(getApplicationContext(),"Falha na comunicação com o servidor!",Toast.LENGTH_SHORT).show();
                    } else {
                        lote = Integer.parseInt(response.body().toString());
                        for (int i = 0; i < bilhetes.size() ; i++ ) {
                            Bilhete bilhete = new Bilhete();
                            bilhete.setConcurso(obj_concursos.concursos.get(spinnerConcurso.getSelectedItemPosition()));
                            bilhete.setCotacao(bilhetes.get(i).getCotacao());
                            bilhete.setValor(bilhetes.get(i).getValor());
                            bilhete.setLote(lote);
                            bilhete.setUsuario_id(session_persistence.get("usuario_id").toString());
                            bilhete.setTerminal_id(session_persistence.get("terminal_id").toString());

                            String[] numeros = bilhetes.get(i).getNumbers().split(" - ");
                            List<Integer> numerosEscolhidos = new ArrayList<>();

                            for (int x = 0; x < numeros.length; x++) {
                                int numero = Integer.parseInt(numeros[x]);
                                numerosEscolhidos.add(numero);
                            }
                            bilhete.setNumeros(numerosEscolhidos);
                            bilhetes.set(i,bilhete);
                        }

                        session.set("jogos", bilhetes);

                        Intent carrinho = new Intent(RepetirJogosActivity.this, CarrinhoActivity.class);
                        startActivity(carrinho);
                        finish();
                    }
                }
                @Override
                public void onFailure(Call<String> call, Throwable t) {
                    mProgressDialog.dismiss();
                    Toast.makeText(getApplicationContext(),"2 Falha na comunicação com o servidor!",Toast.LENGTH_SHORT).show();
                }
            });

        }else{
            for (int i = 0; i < bilhetes.size() ; i++ ) {
                Bilhete bilhete = new Bilhete();
                bilhete.setConcurso(obj_concursos.concursos.get(spinnerConcurso.getSelectedItemPosition()));
                bilhete.setCotacao(bilhetes.get(i).getCotacao());
                bilhete.setValor(bilhetes.get(i).getValor());
                bilhete.setLote(lote);
                bilhete.setUsuario_id(session_persistence.get("usuario_id").toString());
                bilhete.setTerminal_id(session_persistence.get("terminal_id").toString());

                String[] numeros = bilhetes.get(i).getNumbers().split(" - ");
                List<Integer> numerosEscolhidos = new ArrayList<>();

                for (int x = 0; x < numeros.length; x++) {
                    int numero = Integer.parseInt(numeros[x]);
                    numerosEscolhidos.add(numero);
                }
                bilhete.setNumeros(numerosEscolhidos);
                bilhetes.set(i,bilhete);
            }

            session.set("jogos", bilhetes);

            Intent carrinho = new Intent(RepetirJogosActivity.this, CarrinhoActivity.class);
            startActivity(carrinho);
            finish();
        }

    }

    private void clearAll(){

        ArrayAdapter<String> adapterConcurso;
        adapterConcurso   = new ArrayAdapter<String> (this,android.R.layout.simple_spinner_item, new String[] {""});
        adapterConcurso.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerConcurso.setAdapter(adapterConcurso);

        ArrayAdapter<String> adapterCotacao;
        adapterCotacao = new ArrayAdapter<String> (this,android.R.layout.simple_spinner_item, new String[] {""});
        adapterCotacao.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
    }

    private void popularCotacoes(){
        String [] cotacoes = new String[obj_cotacoes.cotacoes.size()];
        String cotSelected = "";
        String escolha;
        int x;
        for(int i = 0; i < obj_cotacoes.cotacoes.size(); i++){
            escolha = obj_cotacoes.cotacoes.get(i).getTexto_select();
            x = escolha.indexOf(" ");
            escolha = escolha.substring(0, x);
            if(Integer.parseInt(escolha) == quantidadeNumerosEscolhidos){
                cotSelected = obj_cotacoes.cotacoes.get(i).getTexto_select();
            }
            cotacoes[i] = obj_cotacoes.cotacoes.get(i).getTexto_select();
        }

        ArrayAdapter<String> adapterCotacao;
        adapterCotacao = new ArrayAdapter<String> (this,android.R.layout.simple_spinner_item,cotacoes);
        adapterCotacao.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerCotacao.setAdapter(adapterCotacao);
        spinnerCotacao.setSelection(adapterCotacao.getPosition(cotSelected));
    }



    /**
     * Método
     * Realizar a captura do número selecionado pelo usuário
     * @param view botão clicado pelo usuário
     * @version 1.0
     * */
    public void selecionarNumero(View view) {
        ToggleButton toggleButton;
        toggleButton = (ToggleButton) findViewById(view.getId());

        if(spinnerConcurso.getSelectedItemPosition() == -1){
            toggleButton.setChecked(false);
            Toast.makeText(getApplicationContext(),"Selecione um concurso!",Toast.LENGTH_LONG).show();
        }else if(spinnerCotacao.getSelectedItemPosition() == -1){
            toggleButton.setChecked(false);
            Toast.makeText(getApplicationContext(),"Selecione uma cotação!",Toast.LENGTH_LONG).show();
        }else {
            int numero;
            TextView tvContador;

            tvContador = (TextView) findViewById(R.id.tvContador);

            if(toggleButton.isChecked()){

                if(quantidadeNumerosEscolhidos < limiteNumeros()) {
                    quantidadeNumerosEscolhidos++;
                    String contador = String.format("%02d", quantidadeNumerosEscolhidos);
                    tvContador.setText("[ " + contador + " ]");
                    numero = Integer.parseInt(toggleButton.getTextOn().toString());
                    numerosEscolhidos.add(numero);
                }else{
                    toggleButton.setChecked(false);
                    Toast.makeText(this, "Escolhido o máximo de números", Toast.LENGTH_LONG).show();
                }

            }else{
                quantidadeNumerosEscolhidos--;
                String contador = String.format ("%02d", quantidadeNumerosEscolhidos);
                tvContador.setText("[ " + contador + " ]");
                numero = Integer.parseInt(toggleButton.getTextOn().toString());

                for (Iterator<Integer> i = numerosEscolhidos.iterator(); i.hasNext();){
                    if(i.next() == numero)
                        i.remove();
                }
            }
        }
    }


    /**
     * Método
     * Verificar se foi atingido o limite de números que o usuário deve selecionar, definido de
     * acordo com o spinner da cotação escolhida pelo usuário
     * @return escolha quantidade de numeros definido pela cotação escolhida
     * @version 1.0
     * */
    public int limiteNumeros(){
        int i;
        String escolha;

        escolha = spinnerCotacao.getSelectedItem().toString();
        i = escolha.indexOf(" ");
        escolha = escolha.substring(0, i);
        return Integer.parseInt(escolha);
    }

    public void limparNumeros(){
        TextView tvContador = (TextView) findViewById(R.id.tvContador);
        tvContador.setText("[00]");

        quantidadeNumerosEscolhidos = 0;
        numerosEscolhidos = new ArrayList<>();

        for (int i = 1; i <= 80; i++) {
            ToggleButton button = (ToggleButton) findViewById(getResources().getIdentifier("btn_repetir" + i, "id",
                    this.getPackageName()));
            button.setChecked(false);
        }
    }
}
