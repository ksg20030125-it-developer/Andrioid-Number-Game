package com.tbcesportes.lotomais.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import com.tbcesportes.lotomais.util.Printer;

import java.text.SimpleDateFormat;

import com.tbcesportes.lotomais.R;
import com.tbcesportes.lotomais.api.cliente.ReqRetrofit;
import com.tbcesportes.lotomais.api.models.Bilhete;
import com.tbcesportes.lotomais.api.models.Concurso;
import com.tbcesportes.lotomais.api.models.Requisicao;
import com.tbcesportes.lotomais.api.services.ConcursosService;
import com.tbcesportes.lotomais.util.SessionPersistence;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ResultadoActivity extends AppCompatActivity {

    private Spinner spinnerTipoAposta;
    private EditText edtStringBusca;
    private Concurso concurso;
    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
    private LinearLayout layoutResultado;
    private Requisicao pule;
    private Bilhete bilhete;
    private TextView tvTitulo,
            tvData,
            tvNumeros;

    private ProgressDialog mProgressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resultado);

        spinnerTipoAposta = (Spinner) findViewById(R.id.spinner_tipo);
        String[] tipos = {"Tipo de Aposta", "Seninha", "Quininha", "Lotinha"};

        ArrayAdapter<String> adapterTipo;
        adapterTipo = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, tipos);
        adapterTipo.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerTipoAposta.setAdapter(adapterTipo);
        tvTitulo = (TextView) findViewById(R.id.tv_titulo);
        tvData = (TextView) findViewById(R.id.tv_data);
        tvNumeros = (TextView) findViewById(R.id.tv_numeros);
        layoutResultado = (LinearLayout) findViewById(R.id.layout_resultado);
        edtStringBusca = (EditText) findViewById(R.id.edt_string_consulta);
        layoutResultado.setVisibility(View.INVISIBLE);

        mProgressDialog = new ProgressDialog(this);
        mProgressDialog.setIndeterminate(true);
        mProgressDialog.setMessage("Carregando...");
    }


    public void consultar(View view) {
        // Busca pela string digitada
        String codigoConcurso = edtStringBusca.getText().toString();
        int posicao = spinnerTipoAposta.getSelectedItemPosition();

        if (posicao == 0) {
            Toast.makeText(getApplicationContext(), "Escolha o Tipo de Aposta!", Toast.LENGTH_SHORT).show();
        } else if (codigoConcurso.equals("")) {
            Toast.makeText(getApplicationContext(), "Código do Concurso obrigatório!", Toast.LENGTH_SHORT).show();
        } else {
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(ReqRetrofit.BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            final ConcursosService service = retrofit.create(ConcursosService.class);
            Call<Requisicao> request = service.getResultado(posicao, codigoConcurso);

            mProgressDialog.show();

            request.enqueue(new Callback<Requisicao>() {
                @Override
                public void onResponse(Call<Requisicao> call, Response<Requisicao> response) {
                    mProgressDialog.dismiss();

                    if (!response.isSuccessful()) {
                        Toast.makeText(getApplicationContext(), "Falha na comunicação com o servidor!", Toast.LENGTH_LONG).show();
                    } else {
                        pule = response.body();

                        if (!pule.Error) {
                            popularTela(pule.bilhete);
                        } else {
                            layoutResultado.setVisibility(View.INVISIBLE);
                            Toast.makeText(getApplicationContext(), pule.Message, Toast.LENGTH_LONG).show();
                        }
                    }
                }

                @Override
                public void onFailure(Call<Requisicao> call, Throwable t) {
                    mProgressDialog.dismiss();

                    Toast.makeText(getApplicationContext(), "Falha na comunicação com o servidor!", Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    public void popularTela(Bilhete bilhete) {
        this.bilhete = bilhete;
        String numeros;
        if (bilhete != null) {
            tvTitulo.setText(bilhete.getCotacao().getTipo_aposta() + " - " + bilhete.getConcurso().getNumero_id());
            tvData.setText(bilhete.getConcurso().getData_fim());

            numeros = bilhete.getStatus().replace(",", " - ");

            tvNumeros.setText(numeros);

            layoutResultado.setVisibility(View.VISIBLE);
        }
    }

    public void compartilharResultado(View view) {
        String mensagem;

        Intent share = new Intent(android.content.Intent.ACTION_SEND);
        share.setType("text/plain");
        share.addFlags(Intent.FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET);

        share.putExtra(Intent.EXTRA_SUBJECT, "Compartilhar Resultado");

        mensagem = "*LOTO+* \n\n" +
                "*Concurso..:* " + bilhete.getConcurso().getNumero_id() + "\n" +
                "*Tipo......:* " + bilhete.getCotacao().getTipo_aposta() + "\n" +
                "*Data......:* " + bilhete.getConcurso().getData_fim() + "\n" +
                "*Resultado.:* " + bilhete.getStatus() + "\n";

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
        SessionPersistence session = new SessionPersistence(getApplicationContext());

        String separador = "================================\n";
        // Inicia o arquivo
        String mensagem = new String(Printer.START);

        // Titulo
        mensagem += new String(Printer.CHAR_SIZE_2);
        mensagem += espacos(10, 2) + "LOTO+" + "\n";
        mensagem += new String(Printer.CHAR_SIZE_1);
        mensagem += separador;

        // Cabeçalho
        mensagem += espacos(4, 1) + bilhete.getCotacao().getTipo_aposta() + " - " + bilhete.getConcurso().getNumero_id() + "\n";
        mensagem += "Data: " + bilhete.getConcurso().getData_fim() + "\n";

        // Numeros
        mensagem += new String(Printer.CHAR_SIZE_1);
        mensagem += separador;
        mensagem += espacos(9, 1) + "RESULTADO\n\n";
        mensagem += new String(Printer.CHAR_SIZE_2);
        String numeros = bilhete.getStatus().replace(",", "|");
        mensagem += espacos(1, 2) + numeros + "\n\n";

        // Instrucoes
        mensagem += new String(Printer.CHAR_SIZE_1);
        mensagem += separador;
        mensagem += espacos(6, 1) + "CONFIRA SEU BILHETE\n";
        mensagem += espacos(4, 1) + "PREMIO VALIDO SOMENTE COM\n";
        mensagem += espacos(3, 1) + "APRESENTACAO DO COMPROVANTE\n";

        mensagem += new String(Printer.CORTAR);
        Log.i("teste-msg", mensagem);
        try {
            session = new SessionPersistence(getApplicationContext());
            String impressora = session.get("impressora").toString();
            Intent telaImpressora = new Intent(this, ImpressoraActivity.class);
            if (impressora == SessionPersistence.VALOR_DEFAULT) {
                Toast.makeText(getApplicationContext(), "Selecione uma impressora antes de imprimir!", Toast.LENGTH_SHORT).show();
                startActivity(telaImpressora);
            } else {
                Printer printer = new Printer(impressora);
                printer.sendData(mensagem);
                Toast.makeText(getApplicationContext(), "Resultado enviado para impressora!", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {

        }


    }
}
