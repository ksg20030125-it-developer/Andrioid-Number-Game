package com.tbcesportes.lotomais.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import com.google.android.material.navigation.NavigationView;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;

import com.tbcesportes.lotomais.R;
import com.tbcesportes.lotomais.util.Session;
import com.tbcesportes.lotomais.util.SessionPersistence;

public class HomeActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener,View.OnClickListener {

    private SessionPersistence session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        toolbar.setTitle("Dashboard");
        setSupportActionBar(toolbar);

        session = new SessionPersistence(getApplicationContext());
        Session.set("usuario",session.get("usuario").toString());

        Button btnNsu = (Button) findViewById(R.id.card_center_right);
        Button btnBolao = (Button) findViewById(R.id.card_center_left);
        Button btnSeninha = (Button) findViewById(R.id.card_top_right);
        Button btnCotacoes = (Button) findViewById(R.id.card_bottom_left);
        Button btnQuininha = (Button) findViewById(R.id.card_top_left);
        Button btnResultados = (Button) findViewById(R.id.card_bottom_right);

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        NavigationView navigationView = (NavigationView) findViewById(R.id.nav_view);
        navigationView.setItemIconTintList(null);
        navigationView.setNavigationItemSelectedListener(this);

        View headerView = navigationView.getHeaderView(0);

        TextView nomeUsuario    = (TextView) headerView.findViewById(R.id.usuarioMenu);
        TextView codigoTerminal = (TextView) headerView.findViewById(R.id.terminalMenu);

        nomeUsuario.setText(session.get("usuario").toString());
        codigoTerminal.setText(session.get("terminal").toString());

        btnNsu.setOnClickListener(this);
        btnBolao.setOnClickListener(this);
        btnSeninha.setOnClickListener(this);
        btnCotacoes.setOnClickListener(this);
        btnQuininha.setOnClickListener(this);
        btnResultados.setOnClickListener(this);
    }

    @Override
    public void onBackPressed() {
        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        if (drawer.isDrawerOpen(GravityCompat.START)) {
            drawer.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
            finish();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.home, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_sair) {
            session.clear();
            Intent intentLogin = new Intent(HomeActivity.this, LoginActivity.class );
            startActivity(intentLogin);

            finish();
        }

        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_quininha) {
            Intent intentQuininha = new Intent(HomeActivity.this, QuininhaActivity.class );
            startActivity(intentQuininha);
        } else if (id == R.id.nav_seninha) {
            Intent intentSeninha = new Intent(HomeActivity.this, SeninhaActivity.class );
            startActivity(intentSeninha);
        } else if (id == R.id.nav_bolao) {
            Intent intentLotinha = new Intent(HomeActivity.this, LotinhaActivity.class );
            startActivity(intentLotinha);
        } else if (id == R.id.nav_find) {
            Intent intentConsulta = new Intent(HomeActivity.this, ConsultaActivity.class );
            startActivity(intentConsulta);
        } else if (id == R.id.nav_resultados) {
            Intent intentResultado = new Intent(HomeActivity.this, ResultadoActivity.class );
            startActivity(intentResultado);
        } else if (id == R.id.nav_tabelas) {
            Intent intentCotacoes = new Intent(HomeActivity.this, CotacoesActivity.class );
            startActivity(intentCotacoes);
        } else if (id == R.id.nav_impressora) {
            Intent IntentImpressora = new Intent(HomeActivity.this, ImpressoraActivity.class );
            startActivity(IntentImpressora);
        } else if (id == R.id.nav_repeat) {
            Intent IntentRepetir = new Intent(HomeActivity.this, RepetirJogosActivity.class );
            startActivity(IntentRepetir);
        } else if (id == R.id.nav_random) {
            Intent IntentGerar = new Intent(HomeActivity.this, GerarJogosActivity.class );
            startActivity(IntentGerar);
        } else if (id == R.id.nav_movimentacoes) {
            Intent IntentRepeticoes = new Intent(HomeActivity.this, MovimentacoesActivity.class );
            startActivity(IntentRepeticoes);
        }else if (id == R.id.nav_historico) {
            Intent IntentRepeticoes = new Intent(HomeActivity.this, HistoricoActivity.class );
            startActivity(IntentRepeticoes);
        } else if (id == R.id.nav_sair){
            session.clear();
            Intent intentLogin = new Intent(HomeActivity.this, LoginActivity.class );
            startActivity(intentLogin);

            finish();
        }

        DrawerLayout drawer = (DrawerLayout) findViewById(R.id.drawer_layout);
        drawer.closeDrawer(GravityCompat.START);
        return true;
    }

    @Override
    public void onClick(View view) {
        Intent intent;
        switch(view.getId()){
            case R.id.card_top_left:
                intent =  new Intent(this, QuininhaActivity.class);
                startActivity(intent);
                break;
            case R.id.card_top_right:
                intent =  new Intent(this, SeninhaActivity.class);
                startActivity(intent);
                break;
            case R.id.card_center_left:
                Intent intentLotinha = new Intent(HomeActivity.this, LotinhaActivity.class );
                startActivity(intentLotinha);
                break;
            case R.id.card_center_right:
                intent =  new Intent(this, ConsultaActivity.class);
                startActivity(intent);
                break;
            case R.id.card_bottom_left:
                intent = new Intent(HomeActivity.this, RepetirJogosActivity.class);
                startActivity(intent);
                break;
            case R.id.card_bottom_right:
                intent = new Intent(HomeActivity.this, GerarJogosActivity.class);
                startActivity(intent);
                break;
        }
    }


}
