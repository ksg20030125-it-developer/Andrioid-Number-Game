package com.tbcesportes.lotomais.activities;

import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

import com.tbcesportes.lotomais.R;
import com.tbcesportes.lotomais.api.cliente.ReqRetrofit;
import com.tbcesportes.lotomais.api.models.Bilhete;
import com.tbcesportes.lotomais.api.models.Requisicao;
import com.tbcesportes.lotomais.api.services.BilheteService;
import com.tbcesportes.lotomais.util.PulesAdapter;
import com.tbcesportes.lotomais.util.SessionPersistence;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MovimentacoesActivity extends AppCompatActivity {

    private SessionPersistence session_persistence;
    private Button btn_pesquisar;
    private EditText dataInicial, dataFinal;
    private Requisicao obj_pules;
    private final Calendar myCalendar = Calendar.getInstance();
    private ProgressDialog mProgressDialog;

    private RecyclerView recyclerView;
    private ArrayList<Bilhete> pules;
    private RecyclerView.LayoutManager layout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movimentacoes);

        mProgressDialog = new ProgressDialog(this);
        mProgressDialog.setIndeterminate(true);
        mProgressDialog.setMessage("Carregando...");

        layout = new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false);
        pules = new ArrayList<>();

        btn_pesquisar = (Button) findViewById(R.id.btn_pesquisar);
        dataInicial = (EditText) findViewById(R.id.dt_inicial);
        dataFinal = (EditText) findViewById(R.id.dt_final);

        session_persistence = new SessionPersistence(getApplicationContext());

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
                new DatePickerDialog(MovimentacoesActivity.this, date, myCalendar
                        .get(Calendar.YEAR), myCalendar.get(Calendar.MONTH),
                        myCalendar.get(Calendar.DAY_OF_MONTH)).show();
            }
        });

        dataFinal.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                new DatePickerDialog(MovimentacoesActivity.this, date2, myCalendar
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
            Call<Requisicao> request = service.obterMovimentacoes(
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
                        obj_pules = response.body();
                        if(!obj_pules.Error){ popularTela(obj_pules.bilhetes); }
                        else{ Toast.makeText(getApplicationContext(),obj_pules.Message,Toast.LENGTH_LONG).show();}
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


    public void popularTela(ArrayList<Bilhete> pules_){
        this.pules = pules_;

        recyclerView = (RecyclerView) findViewById(R.id.recycler_pules);
        recyclerView.setLayoutManager(layout);
        recyclerView.setAdapter(new PulesAdapter(pules_,this));
    }


}