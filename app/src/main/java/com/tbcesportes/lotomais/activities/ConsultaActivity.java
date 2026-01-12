package com.tbcesportes.lotomais.activities;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Locale;

import com.tbcesportes.lotomais.R;
import com.tbcesportes.lotomais.api.cliente.ReqRetrofit;
import com.tbcesportes.lotomais.api.models.Bilhete;
import com.tbcesportes.lotomais.api.models.Requisicao;
import com.tbcesportes.lotomais.api.services.BilheteService;
import com.tbcesportes.lotomais.util.SessionPersistence;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ConsultaActivity extends AppCompatActivity {

    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
    Locale localeBR = new Locale( "pt", "BR" );
    NumberFormat nf = NumberFormat.getCurrencyInstance(localeBR);

    private EditText edtStringBusca;
    private Button btnConsultar;
    private Button btnCancelar;
    private Button btnPagar;

    private LinearLayout layoutPule;
    private LinearLayout layoutBolao;
    private Requisicao pule;
    private Bilhete bilhete;
    private boolean showLayout;
    private String codigoBilhete;
    private TextView tvTipo,
            tvData,
            tvValor,
            tvCodigo,
            tvStatus,
            tvPremio,
            tvNumeros,
            tvUsuario,
            tvConcurso,
            tvLote,
            tvQtdNumeros;
    private LinearLayout llLote;
    private ProgressDialog mProgressDialog;
    private SessionPersistence session_persistence;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consulta);

        session_persistence = new SessionPersistence(getApplicationContext());

        layoutPule = (LinearLayout) findViewById(R.id.layout_jogos);
        btnConsultar = (Button) findViewById(R.id.btn_consultar);
        btnCancelar = (Button) findViewById(R.id.btn_cancelar);
        btnPagar = (Button) findViewById(R.id.btn_pagar);
        edtStringBusca = (EditText) findViewById(R.id.edt_string_consulta);

        layoutPule.setVisibility(View.INVISIBLE);
        btnCancelar.setVisibility(View.INVISIBLE);
        //btnPagar.setVisibility(View.INVISIBLE);

        mProgressDialog = new ProgressDialog(this);
        mProgressDialog.setIndeterminate(true);
        mProgressDialog.setMessage("Carregando...");
    }

    public void consultaBilhete(View view) {
        int tipoAposta = 0;

        tvTipo = (TextView) findViewById(R.id.tv_tipo);
        tvData = (TextView) findViewById(R.id.tv_data);
        tvValor = (TextView) findViewById(R.id.tv_valor);
        tvCodigo = (TextView) findViewById(R.id.tv_codigo);
        tvStatus = (TextView) findViewById(R.id.tv_status);
        tvPremio = (TextView) findViewById(R.id.tv_premio);
        tvNumeros = (TextView) findViewById(R.id.tv_numeros);
        tvUsuario = (TextView) findViewById(R.id.tv_usuario);
        tvConcurso = (TextView) findViewById(R.id.tv_concurso);
        tvLote = (TextView) findViewById(R.id.tv_lote);
        tvQtdNumeros = (TextView) findViewById(R.id.tv_qtd_numeros);
        llLote = (LinearLayout) findViewById(R.id.ll_lote);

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
            Call<Requisicao> request = service.getPule(codigoBilhete);

            mProgressDialog.show();

            request.enqueue(new Callback<Requisicao>() {
                @Override
                public void onResponse(Call<Requisicao> call, Response<Requisicao> response) {
                    mProgressDialog.dismiss();

                    if (!response.isSuccessful()){
                        Toast.makeText(getApplicationContext(),"Falha na comunicação com o servidor!",Toast.LENGTH_LONG).show();
                    } else {
                        pule = response.body();

                        if(!pule.Error){ popularTela(pule.bilhete); }
                        else{ layoutPule.setVisibility(View.INVISIBLE); Toast.makeText(getApplicationContext(),pule.Message,Toast.LENGTH_LONG).show();}
                    }
                }
                @Override
                public void onFailure(Call<Requisicao> call, Throwable t) {
                    mProgressDialog.dismiss();

                    Toast.makeText(getApplicationContext(),"Falha na comunicação com o servidor!",Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    public void popularTela(Bilhete bilhete){
        this.bilhete = bilhete;

        if (bilhete != null) {
            double premio = bilhete.getValor() * bilhete.getCotacao().getValor_normal();

            tvTipo.setText(bilhete.getCotacao().getTipo_aposta());
            tvData.setText(bilhete.getData());
            tvValor.setText(nf.format(bilhete.getValor()));
            tvCodigo.setText(bilhete.getCodigo());
            tvStatus.setText(bilhete.getStatus());
            tvPremio.setText(nf.format(premio));
            if(bilhete.getLote() > 0) {
                llLote.setVisibility(View.VISIBLE);
                tvLote.setText(bilhete.getNum_lote());
            }
            else {
                llLote.setVisibility(View.GONE);
            }
            String numeros = "";

            for (int i = 0; i < bilhete.getNumeros().size(); i++) {
                if (i == 0) {
                    numeros += String.format("%02d", bilhete.getNumeros().get(i));
                } else {
                    numeros += " - " + String.format("%02d", bilhete.getNumeros().get(i));
                }
            }

            tvNumeros.setText(numeros);

            tvUsuario.setText(bilhete.getUsuario());
            tvConcurso.setText(bilhete.getConcurso().getNumero_id());
            tvQtdNumeros.setText(bilhete.getCotacao().getQuantidade_numeros() + " Números");

            Log.e("lotomais", bilhete.getStatus());

            if (bilhete.getStatus().equalsIgnoreCase("Premiada") || bilhete.getStatus().equalsIgnoreCase("Teste - Premiada") ){
                ViewGroup layout = (ViewGroup) btnCancelar.getParent();
                if (null != layout)
                    layout.removeView(btnCancelar);
                btnPagar.setVisibility(View.VISIBLE);
            }else if(bilhete.getStatus().equalsIgnoreCase("Cancelada") || bilhete.getStatus().equalsIgnoreCase("Prêmio Retirado")
                    || bilhete.getStatus().equalsIgnoreCase("Teste - Prêmio Retirado") || bilhete.getStatus().equalsIgnoreCase("Teste - Cancelada") ){
                btnPagar.setVisibility(View.INVISIBLE);
                btnCancelar.setVisibility(View.INVISIBLE);
            }else {
                ViewGroup layout = (ViewGroup) btnPagar.getParent();
                if(null != layout)
                    layout.removeView(btnPagar);
                //btnCancelar.setVisibility(View.VISIBLE);
            }

            layoutPule.setVisibility(View.VISIBLE);
        }
    }

    public void pagar(View view){
        final Dialog dialog = new Dialog( this);
        final String codigo_bilhete = this.bilhete.getCodigo();
        double premio = this.bilhete.getValor() * this.bilhete.getCotacao().getValor_normal();

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.alert_pagar_pule);
        TextView text = (TextView) dialog.findViewById(R.id.tv_dialog_pule);
        TextView textPremio = (TextView) dialog.findViewById(R.id.tv_dialog_premio);
        text.setText(codigo_bilhete);
        textPremio.setText(nf.format(premio));

        Button fecharDialog = (Button) dialog.findViewById(R.id.btn_cancelar);
        fecharDialog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        Button cancelarPule = (Button) dialog.findViewById(R.id.btn_confirmar);
        cancelarPule.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Retrofit retrofit = new Retrofit.Builder()
                        .baseUrl(ReqRetrofit.BASE_URL)
                        .addConverterFactory(GsonConverterFactory.create())
                        .build();

                final BilheteService service = retrofit.create(BilheteService.class);
                Call<Requisicao> request = service.pagarPule(codigo_bilhete, session_persistence.get("usuario_id").toString());

                mProgressDialog.show();

                request.enqueue(new Callback<Requisicao>() {
                    @Override
                    public void onResponse(Call<Requisicao> call, Response<Requisicao> response) {
                        mProgressDialog.dismiss();
                        if (!response.isSuccessful()){
                            Toast.makeText(getApplicationContext(),"Falha na comunicação com o servidor!",Toast.LENGTH_LONG).show();
                        } else {
                            pule = response.body();
                            if(!pule.Error){
                                Toast.makeText(getApplicationContext(),pule.Message,Toast.LENGTH_LONG).show();
                                layoutPule.setVisibility(View.INVISIBLE);
                                dialog.dismiss();
                            }
                            else{ Toast.makeText(getApplicationContext(),pule.Message,Toast.LENGTH_LONG).show();}
                        }
                    }
                    @Override
                    public void onFailure(Call<Requisicao> call, Throwable t) {
                        mProgressDialog.dismiss();
                        Toast.makeText(getApplicationContext(),"Falha na comunicação com o servidor!",Toast.LENGTH_LONG).show();
                    }
                });
            }
        });

        dialog.show();

    }

    public void compartilhar(View view){
        String mensagem;

        Intent share = new Intent(android.content.Intent.ACTION_SEND);
        share.setType("text/plain");
        share.addFlags(Intent.FLAG_ACTIVITY_CLEAR_WHEN_TASK_RESET);

        share.putExtra(Intent.EXTRA_SUBJECT, "Compartilhar Bilhete");
        double premio = this.bilhete.getValor() * this.bilhete.getCotacao().getValor_normal();
        String numeros = "";
        for(int i = 0; i < this.bilhete.getNumeros().size(); i++){

            if(i == 0){
                numeros += String.format("%02d", this.bilhete.getNumeros().get(i));
            }else{
                numeros += " - " + String.format("%02d", this.bilhete.getNumeros().get(i)) ;
            }
        }
        mensagem = "*LOTO+* \n\n" +
                   "*Código..:* " + this.bilhete.getCodigo() +"\n" +
                   "*Tipo....:* " + this.bilhete.getCotacao().getTipo_aposta() +"\n" +
                   "*Concurso:* " + this.bilhete.getConcurso().getNumero_id() +"\n" +
                   "*Cotação.:* " + this.bilhete.getCotacao().getQuantidade_numeros() + " Números \n" +
                   "*Prêmio..:* " + nf.format(premio)+ "\n" +
                   "*Usuario.:* " + this.bilhete.getUsuario()+ "\n" +
                   "*Data....:* " + this.bilhete.getData() +"\n" +
                   "*Aposta..:* " + nf.format(this.bilhete.getValor())+ "\n" +
                   "*Status..:* " + this.bilhete.getStatus() + "\n" +
                   "*Números.:* " + numeros +"\n";

        share.putExtra(Intent.EXTRA_TEXT, mensagem);

        startActivity(Intent.createChooser(share, "Compartilhar"));
    }

    public void cancelar(View view){
        final Dialog dialog = new Dialog( this);
        final String codigo_bilhete = this.bilhete.getCodigo();

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.alert_cancelar_pule);
        TextView text = (TextView) dialog.findViewById(R.id.tv_dialog_pule);
        text.setText(codigo_bilhete);

        Button fecharDialog = (Button) dialog.findViewById(R.id.btn_cancelar);
        fecharDialog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        Button cancelarPule = (Button) dialog.findViewById(R.id.btn_confirmar);
        cancelarPule.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Retrofit retrofit = new Retrofit.Builder()
                        .baseUrl(ReqRetrofit.BASE_URL)
                        .addConverterFactory(GsonConverterFactory.create())
                        .build();

                final BilheteService service = retrofit.create(BilheteService.class);
                Call<Requisicao> request = service.cancelarPule(codigo_bilhete, session_persistence.get("usuario_id").toString());

                mProgressDialog.show();

                request.enqueue(new Callback<Requisicao>() {
                    @Override
                    public void onResponse(Call<Requisicao> call, Response<Requisicao> response) {
                        mProgressDialog.dismiss();
                        if (!response.isSuccessful()){
                            Toast.makeText(getApplicationContext(),"Falha na comunicação com o servidor!",Toast.LENGTH_LONG).show();
                        } else {
                            pule = response.body();
                            if(!pule.Error){
                                Toast.makeText(getApplicationContext(),pule.Message,Toast.LENGTH_LONG).show();
                                layoutPule.setVisibility(View.INVISIBLE);
                                dialog.dismiss();
                            }
                            else{ Toast.makeText(getApplicationContext(),pule.Message,Toast.LENGTH_LONG).show();}
                        }
                    }
                    @Override
                    public void onFailure(Call<Requisicao> call, Throwable t) {
                        mProgressDialog.dismiss();
                        Toast.makeText(getApplicationContext(),"Falha na comunicação com o servidor!",Toast.LENGTH_LONG).show();
                    }
                });
            }
        });

        dialog.show();
    }

    public void imprimir(){

    }

}
