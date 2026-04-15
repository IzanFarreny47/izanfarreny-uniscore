package edu.ub.projecte_2ampi.presentation.ui;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import edu.ub.projecte_2ampi.MyApplication;
import edu.ub.projecte_2ampi.R;
import edu.ub.projecte_2ampi.presentation.ViewModel.UsuariPerfilActivityViewModel;
import edu.ub.projecte_2ampi.presentation.ui.fragments.PerfilAlumneFragment;
import edu.ub.projecte_2ampi.presentation.ui.fragments.PerfilProfessorFragment;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;

public class UsuariPerfilActivity extends AppCompatActivity {

    private CompositeDisposable disposables = new CompositeDisposable();
    private UsuariPerfilActivityViewModel perfilViewmodel;
    private String status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.status = getIntent().getStringExtra("STATUS");
        setContentView(R.layout.activity_usuari_perfil);
        initViewModel();
        String IdUsuari = getIntent().getStringExtra("CLIENT_ID");
        Log.d("UsuariPerfilActivity", "ID del usuario recibido: " + IdUsuari);

        if (IdUsuari == null || IdUsuari.isEmpty()) {
            Log.e("UsuariPerfilActivity", "ID de usuario es null o vacío. Finalizando Activity.");
            finish();
            return;
        }

        disposables.add(
                perfilViewmodel.getUserById(IdUsuari)
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(usuari -> {
                            Fragment fragment;

                            if ("estudiant".equals(usuari.getStatus())) {

                                fragment = PerfilAlumneFragment.newInstance(usuari);


                            } else {
                                fragment = PerfilProfessorFragment.newInstance(usuari);
                            }

                            getSupportFragmentManager()
                                    .beginTransaction()
                                    .replace(R.id.contenedor_fragment, fragment)
                                    .commit();

                        }, throwable -> {
                            // Maneja el error aquÃ
                            Log.e("PerfilActivity", "Error al cargar usuario", throwable);
                        })
        );
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        disposables.clear(); // Cancela todas las suscripciones activas
    }
    private void initViewModel() {
        perfilViewmodel = new ViewModelProvider(this, ((MyApplication) getApplication()).appContainer.viewModelFactory)
                .get(UsuariPerfilActivityViewModel.class);
    }

}