package com.tbcesportes.lotomais.activities;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.os.Bundle;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import com.tbcesportes.lotomais.R;
import com.tbcesportes.lotomais.api.cliente.ReqRetrofit;
import com.tbcesportes.lotomais.api.models.Requisicao;
import com.tbcesportes.lotomais.api.services.BilheteService;
import com.tbcesportes.lotomais.util.SessionPersistence;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class HistoricoActivity extends AppCompatActivity {

    private SessionPersistence session_persistence;
    private Button btn_pesquisar;
    private ConstraintLayout layout_buttons;
    private EditText dataInicial, dataFinal;
    private Requisicao obj_concursos;
    private final Calendar myCalendar = Calendar.getInstance();
    private TextView tv_arrecadado, tv_comissoes, tv_premios, tv_saldo;
    private ConstraintLayout cl_card3, cl_card4;
    private ProgressDialog mProgressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historico);

        mProgressDialog = new ProgressDialog(this);
        mProgressDialog.setIndeterminate(true);
        mProgressDialog.setMessage("Carregando...");

        btn_pesquisar = (Button) findViewById(R.id.btn_pesquisar);
        layout_buttons = (ConstraintLayout) findViewById(R.id.layout_buttons);
        dataInicial = (EditText) findViewById(R.id.dt_inicial);
        dataFinal = (EditText) findViewById(R.id.dt_final);

        tv_arrecadado = (TextView) findViewById(R.id.tv_arrecadado);
        tv_comissoes = (TextView) findViewById(R.id.tv_comissoes);
        tv_premios = (TextView) findViewById(R.id.tv_premios);
        tv_saldo = (TextView) findViewById(R.id.tv_saldo);

        cl_card3 = (ConstraintLayout) findViewById(R.id.card3);
        cl_card4 = (ConstraintLayout) findViewById(R.id.card4);


        session_persistence = new SessionPersistence(getApplicationContext());
        if(session_persistence.get("showprize").toString().equals("0")) {
            cl_card3.setVisibility(View.INVISIBLE);
            cl_card4.setVisibility(View.INVISIBLE);
        }

        final DatePickerDialog.OnDateSetListener date = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int monthOfYear,
                                  int dayOfMonth) {
                myCalendar.set(Calendar.YEAR, year);
                myCalendar.set(Calendar.MONTH, monthOfYear);
                myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateLabel();
            }
        };

        final DatePickerDialog.OnDateSetListener date2 = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int monthOfYear,
                                  int dayOfMonth) {
                myCalendar.set(Calendar.YEAR, year);
                myCalendar.set(Calendar.MONTH, monthOfYear);
                myCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                updateLabelFinal();
            }
        };

        dataInicial.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new DatePickerDialog(HistoricoActivity.this, date, myCalendar
                        .get(Calendar.YEAR), myCalendar.get(Calendar.MONTH),
                        myCalendar.get(Calendar.DAY_OF_MONTH)).show();
            }
        });

        dataFinal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new DatePickerDialog(HistoricoActivity.this, date2, myCalendar
                        .get(Calendar.YEAR), myCalendar.get(Calendar.MONTH),
                        myCalendar.get(Calendar.DAY_OF_MONTH)).show();
            }
        });

        btn_pesquisar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pesquisarMovimentacoes();
            }
        });
    }

    private void updateLabel(){
        String myFormat = "dd/MM/yyyy"; //In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);

        dataInicial.setText(sdf.format(myCalendar.getTime()));
    }

    private void updateLabelFinal(){
        String myFormat = "dd/MM/yyyy"; //In which you need put here
        SimpleDateFormat sdf = new SimpleDateFormat(myFormat, Locale.US);

        dataFinal.setText(sdf.format(myCalendar.getTime()));
    }

    protected void pesquisarMovimentacoes() {
        if(dataInicial.getText().toString().isEmpty()){
            Toast.makeText(getApplicationContext(),"Data Inicial obrigatória!",Toast.LENGTH_LONG).show();
        }else if(dataFinal.getText().toString().isEmpty()){
            Toast.makeText(getApplicationContext(),"Data Final obrigatória!",Toast.LENGTH_LONG).show();
        }else{
            layout_buttons.setVisibility(View.INVISIBLE);
            mProgressDialog.show();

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
            Call<Requisicao> request = service.obterHistoricos(
                    dataInicial.getText().toString(),
                    dataFinal.getText().toString(),
                    session_persistence.get("terminal_id").toString()
            );

            request.enqueue(new Callback<Requisicao>() {
                @Override
                public void onResponse(Call<Requisicao> call, Response<Requisicao> response) {
                    mProgressDialog.dismiss();
                    if (!response.isSuccessful()){
                        Toast.makeText(getApplicationContext(),"Falha na comunicação com o servidor!",Toast.LENGTH_LONG).show();
                    } else {
                        obj_concursos = response.body();
                        if(!obj_concursos.Error){ popularCards(); }
                        else{ Toast.makeText(getApplicationContext(),obj_concursos.Message,Toast.LENGTH_LONG).show();}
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

    protected void popularCards() {
        layout_buttons.setVisibility(View.VISIBLE);

        JsonObject jsonObject = new JsonParser().parse(obj_concursos.Message).getAsJsonObject();

        tv_arrecadado.setText("R$ "+jsonObject.get("relatorio").getAsString());
        tv_premios.setText("R$ "+jsonObject.get("premios").getAsString());
        tv_comissoes.setText("R$ "+jsonObject.get("comissoes").getAsString());
        tv_saldo.setText("R$ "+jsonObject.get("saldo").getAsString());
    }
}