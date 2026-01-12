package com.tbcesportes.lotomais.activities;

import android.app.ProgressDialog;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Locale;

import com.tbcesportes.lotomais.api.cliente.ReqRetrofit;
import com.tbcesportes.lotomais.api.models.Bilhete;
import com.tbcesportes.lotomais.api.models.Requisicao;
import com.tbcesportes.lotomais.api.services.BilheteService;
import com.tbcesportes.lotomais.util.Printer;
import com.tbcesportes.lotomais.util.PulesAdapter;
import com.tbcesportes.lotomais.R;
import com.tbcesportes.lotomais.util.Session;
import com.tbcesportes.lotomais.util.SessionPersistence;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class PulesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ArrayList<Bilhete> pules;
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    Locale localeBR = new Locale("pt", "BR");
    NumberFormat nf = NumberFormat.getCurrencyInstance(localeBR);

    private String jogos;
    private Session session;
    private Requisicao obj_pules;
    private ProgressDialog mProgressDialog;
    private ArrayList<String> temporaria;
    private RecyclerView.LayoutManager layout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pules);

        layout = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);

        pules = new ArrayList<>();
        jogos = "";

        mProgressDialog = new ProgressDialog(this);
        mProgressDialog.setIndeterminate(true);
        mProgressDialog.setMessage("Carregando Jogos...");

        if (session.get("pules") != null) {
            temporaria = (ArrayList<String>) session.get("pules");
            if (temporaria.isEmpty()) {
                Toast.makeText(getApplicationContext(), "Não existem Pules!", Toast.LENGTH_SHORT).show();

                Intent i = new Intent(this, HomeActivity.class);
                startActivity(i);

                finish();
            } else {
                for (int cont = 0; cont < temporaria.size(); cont++) {
                    jogos += temporaria.get(cont);

                    if ((cont + 1) != temporaria.size()) {
                        jogos += ",";
                    }
                }
            }

            HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
            interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(interceptor)
                    .build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(ReqRetrofit.BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .client(client)
                    .build();

            final BilheteService service = retrofit.create(BilheteService.class);
            Call<Requisicao> request2 = service.getPules(jogos);

            mProgressDialog.show();

            request2.enqueue(new Callback<Requisicao>() {
                @Override
                public void onResponse(Call<Requisicao> call, Response<Requisicao> response) {
                    mProgressDialog.dismiss();

                    if (!response.isSuccessful()) {
                        Toast.makeText(getApplicationContext(), "Falha na comunicação com o servidor!",
                                Toast.LENGTH_LONG).show();
                    } else {
                        obj_pules = response.body();
                        if (!obj_pules.Error) {
                            // Restore original numeros list from saved bilhetes
                            restoreOriginalNumeros(obj_pules.bilhetes);
                            popularTela(obj_pules.bilhetes);
                        } else {
                            Toast.makeText(getApplicationContext(), obj_pules.Message, Toast.LENGTH_LONG).show();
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
        } else {
            Toast.makeText(getApplicationContext(), "Não existem Pules!", Toast.LENGTH_SHORT).show();

            Intent i = new Intent(this, HomeActivity.class);
            startActivity(i);

            finish();
        }
    }

    public void popularTela(ArrayList<Bilhete> pules_) {
        this.pules = pules_;

        recyclerView = (RecyclerView) findViewById(R.id.recycler_pules);
        recyclerView.setLayoutManager(layout);
        recyclerView.setAdapter(new PulesAdapter(pules_, this));

        session.set("pules", new ArrayList<>());
        // Clear saved original bilhetes after use
        session.set("original_bilhetes", null);
    }

    /**
     * Restore original numeros list from saved bilhetes
     * This preserves the user-selected numbers even after server response
     */
    private void restoreOriginalNumeros(ArrayList<Bilhete> serverBilhetes) {
        if (session.get("original_bilhetes") != null) {
            ArrayList<Bilhete> originalBilhetes = (ArrayList<Bilhete>) session.get("original_bilhetes");

            // Match server bilhetes with original bilhetes and restore numeros
            for (int i = 0; i < serverBilhetes.size() && i < originalBilhetes.size(); i++) {
                if (originalBilhetes.get(i).getNumeros() != null) {
                    serverBilhetes.get(i).setNumeros(originalBilhetes.get(i).getNumeros());
                }
            }
        }
    }

    public void compartilhar(View view) {
        String mensagem = "*LOTO+* \n\n\n";

        Intent share = new Intent(android.content.Intent.ACTION_SEND);
        share.setType("text/plain");
        share.addFlags(Intent.FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET);

        share.putExtra(Intent.EXTRA_SUBJECT, "Compartilhar Bilhete");
        for (Bilhete bilhete : this.pules) {
            double premio = bilhete.getValor() * bilhete.getCotacao().getValor_normal();

            // Use the original selected numbers (numeros) instead of server response
            // (numbers)
            String numeros = "";
            if (bilhete.getNumeros() != null && !bilhete.getNumeros().isEmpty()) {
                // Convert List<Integer> to formatted string
                for (int i = 0; i < bilhete.getNumeros().size(); i++) {
                    if (i == 0) {
                        numeros += String.format("%02d", bilhete.getNumeros().get(i));
                    } else {
                        numeros += " - ";
                        numeros += String.format("%02d", bilhete.getNumeros().get(i));
                    }
                }
            } else {
                // Fallback to server response - filter to only show numbers 1-12
                String serverNumbers = bilhete.getNumbers();
                if (serverNumbers != null && !serverNumbers.isEmpty()) {
                    String[] numberArray = serverNumbers.split(" - ");
                    for (int i = 0; i < numberArray.length; i++) {
                        try {
                            int num = Integer.parseInt(numberArray[i].trim());
                            // Only include numbers between 1 and 12
                            if (num >= 1 && num <= 12) {
                                if (!numeros.isEmpty()) {
                                    numeros += " - ";
                                }
                                numeros += String.format("%02d", num);
                            }
                        } catch (NumberFormatException e) {
                            // Skip invalid numbers
                        }
                    }
                }
            }

            mensagem += "*Código...:* " + bilhete.getCodigo() + "\n" +
                    "*Tipo.....:* " + bilhete.getCotacao().getTipo_aposta() + "\n" +
                    "*Concurso.:* " + bilhete.getConcurso().getNumero_id() + "\n" +
                    "*Resultado:* " + bilhete.getConcurso().getData_fim() + "\n" +
                    "*Cotação..:* " + bilhete.getCotacao().getQuantidade_numeros() + " Números \n" +
                    "*Prêmio...:* " + nf.format(premio) + "\n" +
                    "*Usuario..:* " + bilhete.getUsuario() + "\n" +
                    "*Data.....:* " + bilhete.getData() + "\n" +
                    "*Aposta...:* " + nf.format(bilhete.getValor()) + "\n" +
                    "*Status...:* " + bilhete.getStatus() + "\n" +
                    (bilhete.getLote() > 0 ? "*Lote.....:* " + bilhete.getNum_lote() + "\n" : "") +
                    "*Números..:* " + numeros + "\n" +
                    "*URL......:* http://loto.tbcesportes.com/ticket/" + bilhete.getCodigo() + "\n" +
                    "====================\n\n";
        }
        share.putExtra(Intent.EXTRA_TEXT, mensagem);

        startActivity(Intent.createChooser(share, "Compartilhar"));
    }

    public String espacos(int quantidade, int tam_fonte) {
        String espaco = "";
        for (int i = 0; i < (quantidade / tam_fonte); i++)
            espaco += " ";

        return espaco;
    }

    public void imprimir(View view) {
        DecimalFormat fmt = new DecimalFormat("0.00");
        SessionPersistence session = new SessionPersistence(getApplicationContext());
        String terminal = session.get("terminal").toString();

        session = new SessionPersistence(getApplicationContext());
        String impressora = session.get("impressora").toString();
        Intent telaImpressora = new Intent(this, ImpressoraActivity.class);
        Intent home = new Intent(this, HomeActivity.class);
        if (impressora == SessionPersistence.VALOR_DEFAULT) {
            Toast.makeText(getApplicationContext(), "Selecione uma impressora antes de imprimir!", Toast.LENGTH_SHORT)
                    .show();
            startActivity(telaImpressora);
            return;
        }
        Printer printer = new Printer(impressora);
        // printGames(printer, fmt, terminal, 0);
        printGamesAtOnce(printer, fmt, terminal);
    }

    private void printGames(Printer printer, DecimalFormat fmt, String terminal, int index) {
        final Runnable r = new Runnable() {
            @Override
            public void run() {
                printGames(printer, fmt, terminal, index + 1);
            }
        };
        final Handler handler = new Handler();
        if (index < this.pules.size()) {
            Bilhete bilhete = pules.get(index);
            double premio = bilhete.getValor() * bilhete.getCotacao().getValor_normal();

            ArrayList<String> linhas_numeros = bilhete.getNumbers(5);

            String qtdeNumeros = String.valueOf(bilhete.getQtdeNumeros());
            String tipo_concurso = bilhete.getCotacao().getTipo_aposta() + " N " + bilhete.getConcurso().getNumero_id();
            String terminal_operador = "TERMINAL: " + terminal + " " + bilhete.getUsuario();
            String data = "EMISSAO: " + bilhete.getData();
            String resultado = "RESULTADO: " + bilhete.getConcurso().getData_fim();
            String valor_apostado = "R$  " + fmt.format(bilhete.getValor());
            String valor_premio = "R$  " + fmt.format(premio);
            String codigo_bilhete = bilhete.getCodigo();
            String separador = "================================\n";

            // Inicia o arquivo
            String mensagem = new String(Printer.START);
            // Titulo
            mensagem += new String(Printer.CHAR_SIZE_2);
            mensagem += espacos(10, 2) + "LOTO+" + "\n";
            mensagem += new String(Printer.CHAR_SIZE_1);
            mensagem += separador;

            // Cabeçalho
            mensagem += espacos(8, 1) + tipo_concurso.toUpperCase() + "\n";
            mensagem += terminal_operador + "\n";
            mensagem += data + "\n";
            mensagem += resultado + "\n";

            // Numeros
            mensagem += new String(Printer.CHAR_SIZE_1);
            mensagem += separador;
            mensagem += espacos(9, 1) + qtdeNumeros + " DEZENAS\n\n";
            mensagem += new String(Printer.CHAR_SIZE_2);
            for (int i = 0; i < linhas_numeros.size(); i++) {
                mensagem += espacos(2, 2) + linhas_numeros.get(i) + "\n";
            }
            mensagem += "\n";

            // Valor Apostado
            mensagem += new String(Printer.CHAR_SIZE_1);
            mensagem += separador;
            mensagem += espacos(6, 1) + "VALOR APOSTADO\n";
            mensagem += new String(Printer.CHAR_SIZE_2);
            mensagem += (espacos(6, 2) + valor_apostado + "\n").replace(" ", "");

            // Valor Premio
            mensagem += new String(Printer.CHAR_SIZE_1);
            mensagem += espacos(10, 1) + "PREMIO\n";
            mensagem += new String(Printer.CHAR_SIZE_2);
            mensagem += (espacos(6, 2) + valor_premio + "\n").replace(" ", "");

            // Codigo Bilhete
            mensagem += new String(Printer.CHAR_SIZE_1);
            mensagem += separador;
            mensagem += espacos(8, 1) + "CODIGO DO BILHETE\n\n";
            mensagem += new String(Printer.CHAR_SIZE_2);
            mensagem += espacos(6, 2) + codigo_bilhete + "\n\n";
            mensagem += new String(Printer.CHAR_SIZE_1);
            mensagem += espacos(0, 1) + "http://loto.tbcesportes.com/ticket/" + codigo_bilhete + "\n\n";

            // Codigo Lote
            if (bilhete.getLote() > 0) {
                mensagem += new String(Printer.CHAR_SIZE_1);
                mensagem += separador;
                mensagem += espacos(8, 1) + "CODIGO DO LOTE\n\n";
                mensagem += new String(Printer.CHAR_SIZE_2);
                mensagem += espacos(6, 2) + bilhete.getNum_lote() + "\n\n";
            }

            // Instrucoes
            mensagem += new String(Printer.CHAR_SIZE_1);
            mensagem += espacos(6, 1) + "CONFIRA SEU BILHETE\n";
            mensagem += espacos(4, 1) + "PREMIO VALIDO SOMENTE COM\n";
            mensagem += espacos(3, 1) + "APRESENTACAO DO COMPROVANTE\n";

            mensagem += new String(Printer.CORTAR);
            Log.i("teste-msg", mensagem);
            try {
                printer.sendData(mensagem);
                handler.postDelayed(r, 1000);
            } catch (Exception e) {
                Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_LONG).show();
            }

        } else {
            Intent home = new Intent(this, HomeActivity.class);
            startActivity(home);
        }

    }

    private void printGamesAtOnce(Printer printer, DecimalFormat fmt, String terminal) {
        String printData = "";
        for (int index = 0; index < this.pules.size(); index++) {
            Bilhete bilhete = pules.get(index);
            double premio = bilhete.getValor() * bilhete.getCotacao().getValor_normal();

            ArrayList<String> linhas_numeros = bilhete.getNumbers(5);

            String qtdeNumeros = String.valueOf(bilhete.getQtdeNumeros());
            String tipo_concurso = bilhete.getCotacao().getTipo_aposta() + " N " + bilhete.getConcurso().getNumero_id();
            String terminal_operador = "TERMINAL: " + terminal + " " + bilhete.getUsuario();
            String data = "EMISSAO: " + bilhete.getData();
            String resultado = "RESULTADO: " + bilhete.getConcurso().getData_fim();
            String valor_apostado = "R$  " + fmt.format(bilhete.getValor());
            String valor_premio = "R$  " + fmt.format(premio);
            String codigo_bilhete = bilhete.getCodigo();
            String separador = "================================\n";

            // Inicia o arquivo
            String mensagem = new String(Printer.START);
            // Titulo
            mensagem += new String(Printer.CHAR_SIZE_2);
            mensagem += espacos(10, 2) + "LOTO+" + "\n";
            mensagem += new String(Printer.CHAR_SIZE_1);
            mensagem += separador;

            // Cabeçalho
            mensagem += espacos(8, 1) + tipo_concurso.toUpperCase() + "\n";
            mensagem += terminal_operador + "\n";
            mensagem += data + "\n";
            mensagem += resultado + "\n";

            // Numeros
            mensagem += new String(Printer.CHAR_SIZE_1);
            mensagem += separador;
            mensagem += espacos(9, 1) + qtdeNumeros + " DEZENAS\n\n";
            mensagem += new String(Printer.CHAR_SIZE_2);
            for (int i = 0; i < linhas_numeros.size(); i++) {
                mensagem += espacos(2, 2) + linhas_numeros.get(i) + "\n";
            }
            mensagem += "\n";

            // Valor Apostado
            mensagem += new String(Printer.CHAR_SIZE_1);
            mensagem += separador;
            mensagem += espacos(6, 1) + "VALOR APOSTADO\n";
            mensagem += new String(Printer.CHAR_SIZE_2);
            mensagem += (espacos(6, 2) + valor_apostado + "\n").replace(" ", "");

            // Valor Premio
            mensagem += new String(Printer.CHAR_SIZE_1);
            mensagem += espacos(10, 1) + "PREMIO\n";
            mensagem += new String(Printer.CHAR_SIZE_2);
            mensagem += (espacos(6, 2) + valor_premio + "\n").replace(" ", "");

            // Codigo Bilhete
            mensagem += new String(Printer.CHAR_SIZE_1);
            mensagem += separador;
            mensagem += espacos(8, 1) + "CODIGO DO BILHETE\n\n";
            mensagem += new String(Printer.CHAR_SIZE_2);
            mensagem += espacos(6, 2) + codigo_bilhete + "\n\n";
            mensagem += new String(Printer.CHAR_SIZE_1);
            mensagem += espacos(0, 1) + "http://loto.tbcesportes.com/ticket/" + codigo_bilhete + "\n\n";

            // Codigo Lote
            if (bilhete.getLote() > 0) {
                mensagem += new String(Printer.CHAR_SIZE_1);
                mensagem += separador;
                mensagem += espacos(8, 1) + "CODIGO DO LOTE\n\n";
                mensagem += new String(Printer.CHAR_SIZE_2);
                mensagem += espacos(6, 2) + bilhete.getNum_lote() + "\n\n";
            }

            // Instrucoes
            mensagem += new String(Printer.CHAR_SIZE_1);
            mensagem += espacos(6, 1) + "CONFIRA SEU BILHETE\n";
            mensagem += espacos(4, 1) + "PREMIO VALIDO SOMENTE COM\n";
            mensagem += espacos(3, 1) + "APRESENTACAO DO COMPROVANTE\n";

            mensagem += new String(Printer.CORTAR);

            printData += mensagem;
        }
        if (printData != null) {
            try {
                printer.sendData(printData);
            } catch (Exception e) {
                Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_LONG).show();
            }
        } else {
            Intent home = new Intent(this, HomeActivity.class);
            startActivity(home);
        }
    }
}
