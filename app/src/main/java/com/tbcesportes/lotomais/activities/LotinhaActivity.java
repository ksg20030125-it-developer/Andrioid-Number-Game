package com.tbcesportes.lotomais.activities;

import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ToggleButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import com.tbcesportes.lotomais.R;
import com.tbcesportes.lotomais.api.cliente.ReqRetrofit;
import com.tbcesportes.lotomais.api.models.Bilhete;
import com.tbcesportes.lotomais.api.models.Cotacao;
import com.tbcesportes.lotomais.api.models.Requisicao;
import com.tbcesportes.lotomais.api.services.ConcursosService;
import com.tbcesportes.lotomais.api.services.CotacaoService;
import com.tbcesportes.lotomais.util.Session;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class LotinhaActivity extends AppCompatActivity {

    private int quantidadeNumerosEscolhidos;
    private List<Integer> numerosEscolhidos;
    private ArrayList<Bilhete> bilhetes;
    private String[] concursos, cotacoes;
    private Requisicao obj_concursos;
    private Requisicao obj_cotacoes;

    private Spinner spinnerConcurso;
    private Spinner spinnerCotacao;
    private Spinner spinnerTeimosinha;

    private Session session;

    private TextView tvContadorJogos;
    private ImageView botaoCarrinho;

    private ProgressDialog mProgressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bolao);

        mProgressDialog = new ProgressDialog(this);
        mProgressDialog.setIndeterminate(true);
        mProgressDialog.setMessage("Carregando...");

        session = new Session();

        tvContadorJogos = (TextView) findViewById(R.id.tvContadorJogos);

        String numero_jogos;

        if (session.get("jogos") == null) {
            bilhetes = new ArrayList<>();
        } else {
            bilhetes = (ArrayList<Bilhete>) session.get("jogos");
        }

        int jogos = bilhetes.size();
        numero_jogos = String.format("%02d", jogos);

        tvContadorJogos.setText(numero_jogos);

        botaoCarrinho = (ImageView) findViewById(R.id.botaoCarrinho);
        botaoCarrinho.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent carrinho = new Intent(LotinhaActivity.this, CarrinhoActivity.class);
                startActivity(carrinho);
                finish();
            }
        });

        quantidadeNumerosEscolhidos = 0;
        numerosEscolhidos = new ArrayList<>();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(ReqRetrofit.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        mProgressDialog.show();

        final ConcursosService service = retrofit.create(ConcursosService.class);
        Call<Requisicao> request = service.obterConcursos(3);
        request.enqueue(new Callback<Requisicao>() {
            @Override
            public void onResponse(Call<Requisicao> call, Response<Requisicao> response) {
                mProgressDialog.dismiss();
                if (!response.isSuccessful()) {
                    Toast.makeText(getApplicationContext(), "Falha na comunicação com o servidor! - ",
                            Toast.LENGTH_LONG).show();
                } else {
                    obj_concursos = response.body();
                    if (!obj_concursos.Error) {
                        popularConcursos();
                    } else {
                        Toast.makeText(getApplicationContext(), obj_concursos.Message, Toast.LENGTH_LONG).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<Requisicao> call, Throwable t) {
                mProgressDialog.dismiss();
                Toast.makeText(getApplicationContext(), "Falha na comunicação com o servidor! - ", Toast.LENGTH_LONG)
                        .show();
            }
        });

        mProgressDialog.show();

        final CotacaoService service2 = retrofit.create(CotacaoService.class);
        Call<Requisicao> request2 = service2.obterCotacoes(3);
        request2.enqueue(new Callback<Requisicao>() {
            @Override
            public void onResponse(Call<Requisicao> call, Response<Requisicao> response) {
                mProgressDialog.dismiss();
                if (!response.isSuccessful()) {
                    Toast.makeText(getApplicationContext(), "Falha na comunicação com o servidor!", Toast.LENGTH_LONG)
                            .show();
                } else {
                    obj_cotacoes = response.body();
                    if (!obj_cotacoes.Error) {
                        popularCotacoes();
                    } else {
                        Toast.makeText(getApplicationContext(), obj_cotacoes.Message, Toast.LENGTH_LONG).show();
                    }
                }
            }

            @Override
            public void onFailure(Call<Requisicao> call, Throwable t) {
                mProgressDialog.dismiss();
                Toast.makeText(getApplicationContext(), "Falha na comunicação com o servidor!", Toast.LENGTH_LONG)
                        .show();
            }
        });

        spinnerConcurso = (Spinner) findViewById(R.id.spinner_concurso);
        spinnerCotacao = (Spinner) findViewById(R.id.spinner_cotacao);
        spinnerTeimosinha = (Spinner) findViewById(R.id.spinner_teimosinha);

        spinnerConcurso.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                popularTeimosinhas();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        spinnerCotacao.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                limparNumeros(true);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    public void onRestore() {
        tvContadorJogos = (TextView) findViewById(R.id.tvContadorJogos);

        String numero_jogos;

        if (session.get("jogos") == null) {
            bilhetes = new ArrayList<>();
        } else {
            bilhetes = (ArrayList<Bilhete>) session.get("jogos");
        }

        int jogos = bilhetes.size();
        numero_jogos = String.format("%02d", jogos);

        tvContadorJogos.setText(numero_jogos);
    }

    private void popularConcursos() {
        String[] concursos = new String[obj_concursos.concursos.size()];
        for (int i = 0; i < obj_concursos.concursos.size(); i++) {
            concursos[i] = obj_concursos.concursos.get(i).getTexto_select();
        }

        ArrayAdapter<String> adapterConcurso;
        adapterConcurso = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, concursos);
        adapterConcurso.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerConcurso.setAdapter(adapterConcurso);

        popularTeimosinhas();
    }

    private void popularCotacoes() {
        String[] cotacoes = new String[obj_cotacoes.cotacoes.size()];
        for (int i = 0; i < obj_cotacoes.cotacoes.size(); i++) {
            cotacoes[i] = obj_cotacoes.cotacoes.get(i).getTexto_select();
        }

        ArrayAdapter<String> adapterCotacao;
        adapterCotacao = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, cotacoes);
        adapterCotacao.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerCotacao.setAdapter(adapterCotacao);
    }

    private void popularTeimosinhas() {
        int qtde_concursos = obj_concursos.concursos.size();
        int index_selecionado = spinnerConcurso.getSelectedItemPosition();

        int qtde_teimosinhas = qtde_concursos - index_selecionado;

        String[] teimosinhas = new String[qtde_teimosinhas];
        for (int i = 0; i < qtde_teimosinhas; i++) {
            teimosinhas[i] = "Teimosinha " + i;
        }

        ArrayAdapter<String> adapterTeimosinha;

        adapterTeimosinha = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, teimosinhas);
        adapterTeimosinha.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTeimosinha.setAdapter(adapterTeimosinha);
    }

    /**
     * Método
     * Realizar a captura do número selecionado pelo usuário
     * 
     * @param view botão clicado pelo usuário
     * @version 1.0
     */
    public void selecionarNumero(View view) {
        ToggleButton toggleButton;
        toggleButton = (ToggleButton) findViewById(view.getId());

        if (spinnerConcurso.getSelectedItemPosition() == -1) {
            toggleButton.setChecked(false);
            Toast.makeText(getApplicationContext(), "Selecione um concurso!", Toast.LENGTH_LONG).show();
        } else if (spinnerCotacao.getSelectedItemPosition() == -1) {
            toggleButton.setChecked(false);
            Toast.makeText(getApplicationContext(), "Selecione uma cotação!", Toast.LENGTH_LONG).show();
        } else {
            int numero;
            TextView tvContador;
            tvContador = (TextView) findViewById(R.id.tvContador);

            if (toggleButton.isChecked()) {
                if (quantidadeNumerosEscolhidos < limiteNumeros()) {
                    quantidadeNumerosEscolhidos++;
                    String contador = String.format("%02d", quantidadeNumerosEscolhidos);
                    tvContador.setText("[ " + contador + " ]");
                    numero = Integer.parseInt(toggleButton.getTextOn().toString());
                    numerosEscolhidos.add(numero);
                } else {
                    toggleButton.setChecked(false);
                    Toast.makeText(this, "Escolhido o máximo de números", Toast.LENGTH_LONG).show();
                }

            } else {
                quantidadeNumerosEscolhidos--;
                String contador = String.format("%02d", quantidadeNumerosEscolhidos);
                tvContador.setText("[ " + contador + " ]");
                numero = Integer.parseInt(toggleButton.getTextOn().toString());

                for (Iterator<Integer> i = numerosEscolhidos.iterator(); i.hasNext();) {
                    if (i.next() == numero)
                        i.remove();
                }
            }
        }
    }

    /**
     * Método
     * Verificar se foi atingido o limite de números que o usuário deve selecionar,
     * definido de
     * acordo com o spinner da cotação escolhida pelo usuário
     * 
     * @return escolha quantidade de numeros definido pela cotação escolhida
     * @version 1.0
     */
    public int limiteNumeros() {
        int i;
        String escolha;

        escolha = spinnerCotacao.getSelectedItem().toString();
        i = escolha.indexOf(" ");
        escolha = escolha.substring(0, i);

        return Integer.parseInt(escolha);
    }

    /**
     * Método
     * Realizar a criação do jogo e o adicionar ao carrinho
     */
    public void criarJogo(View view) {
        if (spinnerConcurso.getSelectedItemPosition() == -1) {
            Toast.makeText(getApplicationContext(), "Selecione um concurso!", Toast.LENGTH_LONG).show();
        } else if (spinnerCotacao.getSelectedItemPosition() == -1) {
            Toast.makeText(getApplicationContext(), "Selecione uma cotação!", Toast.LENGTH_LONG).show();
        } else {
            if (quantidadeNumerosEscolhidos == limiteNumeros()) {
                final Cotacao cotacao = obj_cotacoes.cotacoes.get(spinnerCotacao.getSelectedItemPosition());

                LayoutInflater layoutInflater = LayoutInflater.from(LotinhaActivity.this);
                View promptView = layoutInflater.inflate(R.layout.bilhete_valor, null);

                AlertDialog.Builder builder = new AlertDialog.Builder(LotinhaActivity.this);
                builder.setMessage("Escolha o Valor. \nMínimo: " + cotacao.getMin_aposta() + "\nMáximo: "
                        + cotacao.getMax_aposta());
                builder.setView(promptView);

                final EditText input = (EditText) promptView.findViewById(R.id.edit_bilhete_valor);

                builder.setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        double valor = Double.parseDouble(input.getText().toString());
                        if (valor > cotacao.getMax_aposta()) {
                            Toast.makeText(getApplicationContext(), "Valor acima do máximo permitido!",
                                    Toast.LENGTH_SHORT).show();
                        } else if (valor < cotacao.getMin_aposta()) {
                            Toast.makeText(getApplicationContext(), "Valor abaixo do mínimo permitido!",
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            int teimosinha = spinnerTeimosinha.getSelectedItemPosition();

                            for (int i = 0; i <= teimosinha; i++) {
                                Bilhete bilhete = new Bilhete();
                                bilhete.setConcurso(
                                        obj_concursos.concursos.get(spinnerConcurso.getSelectedItemPosition() + i));
                                bilhete.setCotacao(cotacao);
                                bilhete.setValor(valor);
                                bilhete.setNumeros(numerosEscolhidos);

                                bilhetes.add(bilhete);
                            }

                            session.set("jogos", bilhetes);

                            String numero_jogos = String.format("%02d", bilhetes.size());
                            tvContadorJogos.setText(numero_jogos);

                            dialog.dismiss();
                            Toast.makeText(getApplicationContext(), "Jogo Adicionado!", Toast.LENGTH_SHORT).show();
                            limparNumeros(false);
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
                Toast.makeText(getApplicationContext(), "Escolha " + limiteNumeros() + " números!", Toast.LENGTH_LONG)
                        .show();
            }
        }
    }

    public void limparNumeros(boolean keep) {
        TextView tvContador = (TextView) findViewById(R.id.tvContador);
        tvContador.setText("[00]");

        quantidadeNumerosEscolhidos = 0;
        if (keep == false) {
            numerosEscolhidos = new ArrayList<>();
        } else {
            if (numerosEscolhidos.size() > limiteNumeros()) {
                for (int i = numerosEscolhidos.size() - 1; i >= limiteNumeros(); i--) {
                    numerosEscolhidos.remove(i);
                }
            }
            quantidadeNumerosEscolhidos = numerosEscolhidos.size();
            String contador = String.format("%02d", quantidadeNumerosEscolhidos);
            tvContador.setText("[ " + contador + " ]");
        }

        for (int i = 1; i <= 12; i++) {
            ToggleButton button = (ToggleButton) findViewById(getResources().getIdentifier("btn_lotinha" + i, "id",
                    this.getPackageName()));
            if (numerosEscolhidos.contains(i))
                button.setChecked(true);
            else
                button.setChecked(false);
        }
    }

    /**
     * Método
     * Selecionar a quantidade de números escolhida aleatoriamente
     */
    public void supresinha(View view) {
        limparNumeros(false);

        if (spinnerConcurso.getSelectedItemPosition() == -1) {
            Toast.makeText(getApplicationContext(), "Selecione um concurso!", Toast.LENGTH_LONG).show();
        } else if (spinnerCotacao.getSelectedItemPosition() == -1) {
            Toast.makeText(getApplicationContext(), "Selecione uma cotação!", Toast.LENGTH_LONG).show();
        } else {
            TextView tvContador = (TextView) findViewById(R.id.tvContador);
            tvContador.setText("[ " + limiteNumeros() + " ]");

            ArrayList<Integer> list = new ArrayList<Integer>();
            for (int i = 1; i < 12 + 1; i++) {
                list.add(new Integer(i));
            }

            Collections.shuffle(list);
            for (int i = 0; i < limiteNumeros(); i++) {
                quantidadeNumerosEscolhidos++;
                numerosEscolhidos.add(list.get(i));

                ToggleButton button = (ToggleButton) findViewById(
                        getResources().getIdentifier("btn_lotinha" + list.get(i), "id",
                                this.getPackageName()));
                button.setChecked(true);
            }
        }
    }
}
