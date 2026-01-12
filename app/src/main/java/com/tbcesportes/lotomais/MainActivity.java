package com.tbcesportes.lotomais;

import android.content.Intent;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;

import com.tbcesportes.lotomais.activities.HomeActivity;
import com.tbcesportes.lotomais.activities.LoginActivity;
import com.tbcesportes.lotomais.util.SessionPersistence;

public class MainActivity extends AppCompatActivity {

    SessionPersistence session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        session = new SessionPersistence(getApplicationContext());
        final Intent intent;

        Log.d("session", session.get("usuario").toString());

        if(session.get("usuario").toString() == ""){
            intent = new Intent(this, LoginActivity.class);
        }else{
            intent = new Intent(this, HomeActivity.class);
        }

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {

                startActivity(intent);
                finish();
            }
        },3000);

    }
}
