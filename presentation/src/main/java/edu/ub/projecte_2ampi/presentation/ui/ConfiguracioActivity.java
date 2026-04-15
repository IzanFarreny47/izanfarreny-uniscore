package edu.ub.projecte_2ampi.presentation.ui;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import edu.ub.projecte_2ampi.databinding.ActivitySettingsBinding;

public class ConfiguracioActivity extends AppCompatActivity {
    private ActivitySettingsBinding binding;
    private String clientId;

    /**
     * Inicialitza l'activitat, configura el binding de la vista i recupera la informació del client
     * de l'intent.
     *
     * @param savedInstanceState l'estat anterior de l'activitat, si n'hi ha.
     */
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        this.clientId = getIntent().getStringExtra("CLIENT_ID");
        initSwitch(this);
        initChangePasswordButton();
    }

    /**
     * Inicialitza el switch per activar o desactivar el mode obscur.
     */
    private void initSwitch(Context context) {
        // Inicialitzar el switch per al mode obscur
        boolean isDarkMode = getDarkModeState(context);
        binding.switchDarkMode.setChecked(isDarkMode);
        updateAppTheme(isDarkMode);

        // Configurar el listener per canviar el mode obscur quan es canvia l'estat del switch
        binding.switchDarkMode.setOnClickListener(v -> {
            boolean isChecked = binding.switchDarkMode.isChecked();
            saveDarkModeState(context, isChecked);
            updateAppTheme(isChecked);
        });
    }

    /**
     * Inicialitza el botó per canviar la contrasenya i configura el seu listener.
     */
    private void initChangePasswordButton() {
        binding.buttonChangePassword.setOnClickListener(v -> {
            // Inicia l'activitat per canviar la contrasenya
            Intent intent = new Intent(ConfiguracioActivity.this, CanviarContrassenyaActivity.class);
            intent.putExtra("CLIENT_ID", clientId);
            startActivity(intent);
        });
    }

    /**
     * Obté l'estat del mode obscur des de les preferències compartides.
     */
    private boolean getDarkModeState(Context context) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("dark_mode_prefs", Context.MODE_PRIVATE);
        return sharedPreferences.getBoolean("dark_mode" + clientId, false);
    }

    /**
     * Desa l'estat del mode obscur en les preferències compartides.
     */
    private void saveDarkModeState(Context context, boolean isChecked) {
        SharedPreferences sharedPreferences = context.getSharedPreferences("dark_mode_prefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("dark_mode" + clientId, isChecked);
        editor.apply();
    }

    /**
     * Aplica el mode (clar o obscur) a l'aplicació.
     */
    private void updateAppTheme(boolean isDarkMode) {
        if (isDarkMode) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }

}
