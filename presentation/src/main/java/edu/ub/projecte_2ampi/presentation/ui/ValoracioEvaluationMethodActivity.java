package edu.ub.projecte_2ampi.presentation.ui;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.google.android.material.slider.Slider;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import edu.ub.projecte_2ampi.MyApplication;
import edu.ub.projecte_2ampi.R;
import edu.ub.projecte_2ampi.databinding.ActivityValorarMetodeAvaluacioBinding;
import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import edu.ub.projecte_2ampi.presentation.POS.PreguntaPO;
import edu.ub.projecte_2ampi.presentation.POS.ValoracioNumericaPO;
import edu.ub.projecte_2ampi.presentation.ViewModel.ValoracioEvaluationMethodViewModel;

import io.reactivex.rxjava3.disposables.CompositeDisposable;

public class ValoracioEvaluationMethodActivity extends AppCompatActivity {
    private ActivityValorarMetodeAvaluacioBinding binding;
    private ValoracioEvaluationMethodViewModel vem_viewModel;
    private CompositeDisposable disposables = new CompositeDisposable();
    private String assignatura_id;
    private String user_id;
    private HashMap<String, List<PreguntaPO>> metodesAvaluacio;
    private Iterator<String> iteratorMetodes;
    private String metodeActual;
    private String coordinador_id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityValorarMetodeAvaluacioBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        this.assignatura_id = getIntent().getStringExtra("ASSIGNATURA_ID");
        this.user_id = getIntent().getStringExtra("CLIENT_ID");

        initViewModel();
        observeViewModel();
    }

    @Override
    protected void onDestroy() {
        disposables.clear();
        super.onDestroy();
    }

    private void initViewModel() {
        vem_viewModel = new ViewModelProvider(
                this,
                ((MyApplication) getApplication()).getViewModelFactory())
                .get(ValoracioEvaluationMethodViewModel.class);
    }

    private void observeViewModel() {
        disposables.add(vem_viewModel.getUserById(user_id)
                .doOnSubscribe(disposable -> showLoading())
                .doOnError(this::showError)
                .doFinally(this::hideLoading)
                .subscribe(
                        user -> {
                            binding.userName.setText(user.getNom() + " " + user.getCognoms());
                            Glide.with(this).load(user.getUrl_foto()).into(binding.userImage);
                        },
                        this::showError
                ));
        disposables.add(
                vem_viewModel.getCoordinadorFromAssignatura(this.assignatura_id, "coordinador")
                        .doOnSubscribe(disposable -> showLoading())
                        .doOnError(this::showError)
                        .doFinally(this::hideLoading)
                        .subscribe(professors -> {
                                    binding.coordinadorAssignatura.setText("Coordinador: " +
                                            professors.get(0).getNom() + " " +
                                            professors.get(0).getCognoms());
                                    this.coordinador_id = professors.get(0).getId();
                                },
                                this::showError
                        )
        );

        // No podem fer recycler view ja que els sliders no funcionen correctament amb ell
        disposables.add(
                vem_viewModel.getPreguntesByEM(String.valueOf(TipusValoracio.METODE_AVALUACIO))
                        .doOnSubscribe(disposable -> showLoading())
                        .doOnError(this::showError)
                        .doFinally(this::hideLoading)
                        .subscribe(metodes -> {
                            this.metodesAvaluacio = metodes;
                            this.iteratorMetodes = metodes.keySet().iterator();

                            initalInitButtonsListeners();
                            mostrarSeguentMetode();
                        }, this::showError)
        );

        disposables.add(
                vem_viewModel.getAssignatura(assignatura_id)
                        .doOnSubscribe(disposable -> showLoading())
                        .doOnError(this::showError)
                        .doFinally(this::hideLoading)
                        .subscribe(assignaturaPO -> {
                            binding.assignaturaNom.setText(assignaturaPO.getNom());
                        })
        );
    }

    private void mostrarSeguentMetode() {
        binding.sliderContainer.removeAllViews();
        if (iteratorMetodes.hasNext()) {
            metodeActual = iteratorMetodes.next();

            TextView zonaMetode = new TextView(this);
            zonaMetode.setText("Mètode d'Avaluació: " + metodeActual);
            zonaMetode.setTextSize(14);
            zonaMetode.setTypeface(null, Typeface.BOLD);
            binding.sliderContainer.addView(zonaMetode);

            List<PreguntaPO> preguntes = metodesAvaluacio.get(metodeActual);
            for (PreguntaPO pregunta : preguntes) {
                TextView zonaPregunta = new TextView(this);
                zonaPregunta.setText(pregunta.getText());
                zonaPregunta.setTextSize(16);

                Slider slider = new Slider(this);
                slider.setValueFrom(0);
                slider.setValueTo(10);
                slider.setStepSize(0.1f);
                slider.setValue(5);
                
                binding.sliderContainer.addView(zonaPregunta);
                binding.sliderContainer.addView(slider);
            }
            initListeners();
            initButtonsListeners();
        }else {
            // Mostrar el Toast
            Toast.makeText(this, "Has completat totes les valoracions!",
                    Toast.LENGTH_SHORT).show();

            // Retardar la tancada de l'activitat per permetre que es vegi el Toast
            new Handler().postDelayed(() -> {
                Intent resultIntent = new Intent();
                resultIntent.putExtra("BUTTON_NAME", getIntent().getStringExtra("BUTTON_NAME")); // devuelve el nombre del botón
                setResult(RESULT_OK, resultIntent);
                Log.d("Button name", getIntent().getStringExtra("BUTTON_NAME"));
                finish();
            }, Toast.LENGTH_SHORT);
        }
    }

    private void initalInitButtonsListeners(){
        // Listener per al botó d'informació de l'usuari
        binding.userInfo.setOnClickListener(v -> {
            // Crea el PopupWindow
            View popupView = getLayoutInflater().inflate(R.layout.dialog_menu_desplegable, null);
            final PopupWindow popup = new PopupWindow(
                    popupView,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    true
            );

            // Assigna fons i habilita tancar al tocar fora
            popup.setBackgroundDrawable(
                    ContextCompat.getDrawable(this, R.drawable.rounded_background)
            );
            popup.setOutsideTouchable(true);
            popup.setElevation(8f);

            // Inicialitza els listeners dins del popup
            LinearLayout miPerfil = popupView.findViewById(R.id.mi_perfil);
            LinearLayout configuracioCuenta = popupView.findViewById(R.id.configuracion_cuenta);
            LinearLayout cerrarSesion = popupView.findViewById(R.id.cerrar_sesion);

            miPerfil.setOnClickListener(x -> {
                popup.dismiss();
                // Llença l’activitat de perfil
                Intent intent = new Intent(this, UsuariPerfilActivity.class);
                intent.putExtra("CLIENT_ID", this.user_id);
                startActivity(intent);
            });

            configuracioCuenta.setOnClickListener(x -> {
                popup.dismiss();
                Intent intent = new Intent(this, ConfiguracioActivity.class);
                intent.putExtra("CLIENT_ID", user_id);
                startActivity(intent);
            });

            cerrarSesion.setOnClickListener(x -> {
                popup.dismiss();
                // Neteja prefs i torna al Login
                getSharedPreferences("login_prefs", MODE_PRIVATE)
                        .edit().clear().apply();
                Intent intent = new Intent(this, LoginActivity.class);
                intent.putExtra("CLIENT_ID", this.user_id);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            });

            // Mostra el popup just sota la ShapeableImageView
            // Amb un petit offset vertical de 10dp (convertit a pixels)
            int offsetY = (int) TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_DIP,
                    10,
                    getResources().getDisplayMetrics()
            );
            popup.showAsDropDown(binding.userImage, 0, offsetY);
        });
    }
    private void initButtonsListeners() {
        binding.btnEnviarValoracio.setOnClickListener(v -> {
            List<ValoracioNumericaPO> valoracions = new ArrayList<>();
            List<PreguntaPO> preguntes = metodesAvaluacio.get(metodeActual);
            if (preguntes == null) return;

            int preguntaIndex = 0;
            for (int i = 0; i < binding.sliderContainer.getChildCount(); i++) {
                if (binding.sliderContainer.getChildAt(i) instanceof Slider) {
                    Slider slider = (Slider) binding.sliderContainer.getChildAt(i);
                    float valoracio = slider.getValue();

                    if (preguntaIndex >= preguntes.size()) break;
                    PreguntaPO preguntaPO = preguntes.get(preguntaIndex++);

                    int subtipus = 0;

                    if(metodeActual.equals("1r Parcial")){
                        subtipus = 1;
                    }else if(metodeActual.equals("2n Parcial")){
                        subtipus = 2;
                    }else if(metodeActual.equals("Projecte")){
                        subtipus = 3;
                    }

                    valoracions.add(new ValoracioNumericaPO(
                            this.user_id,
                            preguntaPO.getId(),
                            "METODE_AVALUACIO",
                            valoracio,
                            this.coordinador_id,
                            this.assignatura_id,
                            subtipus
                    ));
                }
            }

            for (ValoracioNumericaPO valoracio : valoracions) {
                vem_viewModel.guardarValoracio(valoracio);
            }

            mostrarSeguentMetode(); // Passa al següent
        });
    }

    // Mètode per canviar de color els sliders segons el valor
    private void initListeners() {
        for (int i = 0; i < binding.sliderContainer.getChildCount(); i++) {
            if (binding.sliderContainer.getChildAt(i) instanceof Slider) {
                Slider slider = (Slider) binding.sliderContainer.getChildAt(i);

                slider.addOnChangeListener((s, value, fromUser) -> {
                    int nota = Math.round(value);

                    int color;
                    if (nota <= 3) {
                        color = Color.parseColor("#FF4C4C");
                    } else if (nota <= 6) {
                        color = Color.parseColor("#FFA500");
                    } else if (nota <= 8) {
                        color = Color.parseColor("#FFD700");
                    } else {
                        color = Color.parseColor("#4CAF50");
                    }

                    slider.setThumbTintList(ColorStateList.valueOf(color));
                    slider.setTrackActiveTintList(ColorStateList.valueOf(color));
                });
            }
        }
    }

    private void showError(Throwable error) {
        Log.e("ValoracioEvaluationMethodActivity", "Error: " + error.getMessage());
    }

    private void hideLoading() {
        Log.d("ValoracioEvaluationMethodActivity", "Loading finished");
    }

    private void showLoading() {
        Log.d("ValoracioEvaluationMethodActivity", "Loading started");
    }
}
