package edu.ub.projecte_2ampi.presentation.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.lifecycle.ViewModelProvider;

import edu.ub.projecte_2ampi.MyApplication;
import edu.ub.projecte_2ampi.databinding.ActivityLoginBinding;
import edu.ub.projecte_2ampi.presentation.ViewModel.LoginViewModel;

import io.reactivex.rxjava3.disposables.CompositeDisposable;


/**
 * Classe LoginActivity
 * Aquesta activitat gestiona el procés d'autenticació dels usuaris.
 *
 * - Mostra un formulari de login on l'usuari introdueix el seu correu i contrasenya.
 * - Utilitza el ViewModel corresponent per validar les credencials.
 * - En cas d'èxit, inicia la MainActivity i passa l'objecte Usuari.
 * - En cas d'error, registra el missatge d'error al log.
 */
public class LoginActivity extends AppCompatActivity {
    private CheckBox cbRememberMe;
    private ActivityLoginBinding binding;
    private Button btnLogin;
    private LoginViewModel loginViewModel;
    private CompositeDisposable disposables = new CompositeDisposable();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        this.binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(this.binding.getRoot());
        SharedPreferences prefs = getSharedPreferences("login_prefs", MODE_PRIVATE);
        boolean rememberMe = prefs.getBoolean("remember_me", false);

        if (rememberMe) {
            String clientId = prefs.getString("client_id", null);
            String status = prefs.getString("status", null);// si lo necesitas
            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.putExtra("CLIENT_ID", clientId);
            intent.putExtra("STATUS", status);

            startActivity(intent);
            finish();
            return;
        }

        initViewModel();
        initListenersAndObserveViewModel();
    }

    /**
     * Destrueix l'activitat i allibera els recursos associats al ViewModel.
     */
    @Override
    protected void onDestroy() {
        super.onDestroy();
        disposables.clear();
    }

    /**
     * Guarda l'estat del RecyclerView quan l'activitat es pausa.
     * @param outState l'objecte Bundle on es guardarà l'estat
     */
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
    }

    /**
     * Restaura l'estat del RecyclerView quan l'activitat es reinicia.
     * @param savedInstanceState l'objecte Bundle que conté l'estat guardat
     */
    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
    }

    /**
     * Inicialitza el ViewModel de l'activitat.
     */
    private void initViewModel(){
        // Inicialitzem el ViewModel
        this.loginViewModel = new ViewModelProvider(
                this,
                ((MyApplication) getApplication()).getViewModelFactory()).get(LoginViewModel.class);
    }

    private void initListenersAndObserveViewModel(){
        binding.btnLogIn.setOnClickListener(view ->{
            String email = binding.etLoginEmail.getText().toString();
            String password = binding.etLoginPassword.getText().toString();

            // Login incorrecte o altre error
            disposables.add(
                    loginViewModel.logIn(email, password)
                            .doOnSubscribe(disposable -> showLoading())
                            .doOnError(this::showError)
                            .doFinally(this::hideLoading)
                            .subscribe(
                                    user ->{
                                        // Login correcte
                                        if (binding.checkBox.isChecked()) {
                                            getSharedPreferences("login_prefs", MODE_PRIVATE)
                                                    .edit()
                                                    .putBoolean("remember_me", true)
                                                    .putString("client_id", user.getId())
                                                    .putString("status", user.getStatus())// solo si lo necesitas
                                                    .apply();
                                        }
                                        Intent intent = new Intent(LoginActivity.this,
                                                MainActivity.class);
                                        intent.putExtra("CLIENT_ID", user.getId());
                                        intent.putExtra("STATUS", user.getStatus());

                                        startActivity(intent);

                                        finish();
                                        boolean isDark = getDarkModeState(this, user.getId());
                                        updateAppTheme(isDark);
                                    },
                                    this::showError
                            )
            );
        });
    }

    private void showLoading() {
        Log.d("LoginActivity", "Loading...");
    }

    private void hideLoading() {
        Log.d("LoginActivity", "Loading finished");
    }

    private void showError(Throwable error) {
        Log.e("LoginActivity", "Error: " + error.getMessage());
        Toast.makeText(this, "Correu o contrasenya incorrecta",
                Toast.LENGTH_LONG).show();
    }

    private void updateAppTheme(boolean isDarkMode) {
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }
    private boolean getDarkModeState(Context context, String clientId) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("dark_mode_prefs", Context.MODE_PRIVATE);
        return sharedPreferences.getBoolean("dark_mode" + clientId, false);
    }
}
