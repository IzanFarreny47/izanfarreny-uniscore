package edu.ub.projecte_2ampi.presentation.ui;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import edu.ub.projecte_2ampi.MyApplication;
import edu.ub.projecte_2ampi.databinding.ActivityCanviarContrassenyaBinding;
import edu.ub.projecte_2ampi.databinding.ActivitySettingsBinding;
import edu.ub.projecte_2ampi.presentation.POS.UsuariPO;
import edu.ub.projecte_2ampi.presentation.ViewModel.CanviarContrassenyaViewModel;
import edu.ub.projecte_2ampi.presentation.ViewModel.MainViewModel;
import io.reactivex.rxjava3.disposables.CompositeDisposable;

public class CanviarContrassenyaActivity extends AppCompatActivity{

    private ActivityCanviarContrassenyaBinding binding;
    private String client_id;
    private CanviarContrassenyaViewModel viewModel;
    private final CompositeDisposable disposables = new CompositeDisposable();
    private UsuariPO usuariPO;

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.binding = ActivityCanviarContrassenyaBinding.inflate(getLayoutInflater());
        this.client_id = getIntent().getStringExtra("CLIENT_ID");
        setContentView(binding.getRoot());

        initViewModel();
        observeViewModel();

        binding.btnCanviarContrasenya.setOnClickListener(v -> onCanviarContrasenyaClicked());
    }

    private void initViewModel(){
        // Inicialitzem el ViewModel
        this.viewModel = new ViewModelProvider(
                this,
                ((MyApplication) getApplication()).getViewModelFactory())
                .get(CanviarContrassenyaViewModel.class);
    }

    private void observeViewModel() {
        disposables.add(
                viewModel.fetchUserData(client_id)
                        .doOnSubscribe(disposable -> showLoading())
                        .doOnError(this::showError)
                        .doFinally(this::hideLoading)
                        .subscribe(
                                user -> {
                                    this.usuariPO = user;
                                    initComplements(user);
                                }
                        )
        );
    }

    private void initComplements(UsuariPO usuariPO){
        binding.textUsername.setText(usuariPO.getNom());
    }

    private void onCanviarContrasenyaClicked() {
        if (usuariPO == null) return;

        String novaContrasenya = binding.editTextNewPassword.getText().toString().trim();
        String actualContrasenya = usuariPO.getPassword();

        if (novaContrasenya.isEmpty()) {
            Toast.makeText(this, "La nova contrasenya no pot estar buida", Toast.LENGTH_SHORT).show();
            return;
        }

        if (novaContrasenya.equals(actualContrasenya)) {
            Toast.makeText(this, "La nova contrasenya no pot ser igual a l'actual", Toast.LENGTH_SHORT).show();
            return;
        }



        disposables.add(
                viewModel.canviarContrassenya(client_id, novaContrasenya)
                        .subscribe(
                                () -> {
                                    Toast.makeText(this, "Contrasenya actualitzada correctament", Toast.LENGTH_SHORT).show();
                                    finish(); // Opcional: tornar enrere
                                },
                                throwable -> {
                                    Toast.makeText(this, "Error al actualitzar la contrasenya", Toast.LENGTH_LONG).show();
                                    Log.e("UpdatePass", "Error: ", throwable);
                                }
                        )
        );
    }


    private void showLoading() {
        Log.d("MainActivity", "Loading...");
    }

    private void hideLoading() {
        Log.d("MainActivity", "Loading finished");
    }

    private void showError(Throwable error) {
        Log.e("MainActivity", "Error: " + error.getMessage());
    }
}
