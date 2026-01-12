package com.tbcesportes.lotomais.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import com.tbcesportes.lotomais.R;

import com.tbcesportes.lotomais.api.cliente.ReqRetrofit;
import com.tbcesportes.lotomais.api.models.Requisicao;
import com.tbcesportes.lotomais.api.services.AutenticacaoService;
import com.tbcesportes.lotomais.util.SessionPersistence;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class LoginActivity extends AppCompatActivity{

    private EditText edtUsername;
    private EditText edtPassword;
    private SessionPersistence session;
    private ProgressDialog mProgressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        edtUsername = (EditText) findViewById(R.id.edt_username);
        edtPassword = (EditText) findViewById(R.id.edt_password);

        session = new SessionPersistence(getApplicationContext());

        mProgressDialog = new ProgressDialog(this);
        mProgressDialog.setIndeterminate(true);
        mProgressDialog.setMessage("Carregando...");
    }

    public void login(View view){
        final String username = edtUsername.getText().toString();
        final String password = edtPassword.getText().toString();

        if(username.equals("")){
            Toast.makeText(getApplicationContext(),"Digite o usuário!",Toast.LENGTH_SHORT).show();
        }else if(password.equals("")){
            Toast.makeText(getApplicationContext(),"Digite a senha!",Toast.LENGTH_SHORT).show();
        }else{
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(ReqRetrofit.BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            final AutenticacaoService service = retrofit.create(AutenticacaoService.class);
            Call<Requisicao> request = service.validarAcesso(username, password);

            mProgressDialog.show();

            request.enqueue(new Callback<Requisicao>() {
                @Override
                public void onResponse(Call<Requisicao> call, Response<Requisicao> response) {
                    mProgressDialog.dismiss();

                    if (!response.isSuccessful()){
                        Toast.makeText(getApplicationContext(),"Falha na comunicação com o servidor!",Toast.LENGTH_LONG).show();
                    } else {
                        //Converte o objeto na classe
                        Requisicao obj = response.body();
                        if(!obj.Error){
                            session.set("usuario", obj.usuario.getLogin());
                            session.set("usuario_id", ""+obj.usuario.getId());
                            session.set("showprize", ""+obj.usuario.getShowPrize());
                            session.set("terminal", obj.terminal.getCodigo());
                            session.set("terminal_id", ""+obj.terminal.getId());
                            Intent intentHome = new Intent(LoginActivity.this,HomeActivity.class);
                            startActivity(intentHome);
                        }else{
                            Toast.makeText(getApplicationContext(),obj.Message,Toast.LENGTH_LONG).show();
                        }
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
}
