package com.tbcesportes.lotomais.util;

import android.app.Dialog;
import android.app.ProgressDialog;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.tbcesportes.lotomais.R;
import com.tbcesportes.lotomais.api.cliente.ReqRetrofit;
import com.tbcesportes.lotomais.api.models.Requisicao;
import com.tbcesportes.lotomais.api.services.BilheteService;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class HistoricoViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener{
    final TextView tvData;
    final TextView tvTipo;
    final TextView tvCodigo;
    final TextView tvStatus;
    final TextView tvConcurso;
    final Button btnCancelar;

    private Requisicao pule;
    private ProgressDialog mProgressDialog;
    private SessionPersistence session_persistence;

    public HistoricoViewHolder(View view) {
        super(view);
        tvTipo = (TextView) view.findViewById(R.id.item_pule_tipo);
        tvCodigo = (TextView) view.findViewById(R.id.item_pule_codigo);
        tvStatus = (TextView) view.findViewById(R.id.item_pule_status);
        tvData = (TextView) view.findViewById(R.id.item_pule_data);
        tvConcurso = (TextView) view.findViewById(R.id.item_pule_concurso);
        btnCancelar = (Button) view.findViewById(R.id.btn_cancelar);
        btnCancelar.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        this.cancelar(v);

    }


    public void cancelar(final View view){
        final Dialog dialog = new Dialog( view.getContext());
        final String codigo_bilhete = tvCodigo.getText().toString();
        session_persistence = new SessionPersistence(view.getContext());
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

        mProgressDialog = new ProgressDialog(view.getContext());
        mProgressDialog.setIndeterminate(true);
        mProgressDialog.setMessage("Carregando...");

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
                            Toast.makeText(view.getContext(),"Falha na comunicação com o servidor!",Toast.LENGTH_LONG).show();
                        } else {
                            pule = response.body();
                            if(!pule.Error){
                                Toast.makeText(view.getContext(),pule.Message,Toast.LENGTH_LONG).show();
                                btnCancelar.setVisibility(View.INVISIBLE);
                                tvStatus.setText("Cancelada ");
                                dialog.dismiss();
                            }
                            else{ Toast.makeText(view.getContext(),pule.Message,Toast.LENGTH_LONG).show();}
                        }
                    }
                    @Override
                    public void onFailure(Call<Requisicao> call, Throwable t) {
                        mProgressDialog.dismiss();
                        Toast.makeText(view.getContext(),"Falha na comunicação com o servidor!",Toast.LENGTH_LONG).show();
                    }
                });
            }
        });

        dialog.show();
    }
}
