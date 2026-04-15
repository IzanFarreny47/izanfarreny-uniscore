package edu.ub.projecte_2ampi.presentation.ui;

import android.annotation.SuppressLint;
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
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.google.android.material.slider.Slider;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import edu.ub.projecte_2ampi.MyApplication;
import edu.ub.projecte_2ampi.R;
import edu.ub.projecte_2ampi.databinding.ActivityValorarProfessorBinding;
import edu.ub.projecte_2ampi.domain.valueObjects.TipusValoracio;
import edu.ub.projecte_2ampi.presentation.POS.ComentariPO;
import edu.ub.projecte_2ampi.presentation.POS.PreguntaPO;
import edu.ub.projecte_2ampi.presentation.POS.ProfessorPO;
import edu.ub.projecte_2ampi.presentation.POS.ValoracioNumericaPO;
import edu.ub.projecte_2ampi.presentation.ViewModel.ValoracioProfessorsViewModel;
import edu.ub.projecte_2ampi.presentation.adapters.ProfessorsRecyclerViewAdapter;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class ValoracioProfessorActivity extends AppCompatActivity {
    private ValoracioProfessorsViewModel valoracioProfessorsViewModel;
    private ProfessorsRecyclerViewAdapter rvProfessorsAdapter;
    private final CompositeDisposable disposables = new CompositeDisposable();
    private ActivityValorarProfessorBinding binding;
    private List<String> professorsList;
    private List<PreguntaPO> llistaPreguntes;
    private Iterator<String> professorIterator;
    private String professorActual; // ID del professor actual

    private String nomProfessorActual;
    private String assignatura_id;
    private String user_id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityValorarProfessorBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        this.assignatura_id = getIntent().getStringExtra("ASSIGNATURA_ID");
        this.user_id = getIntent().getStringExtra("CLIENT_ID");

        initViewModel();
        observeViewModel();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        disposables.clear();
    }

    private void initViewModel() {
        valoracioProfessorsViewModel = new ViewModelProvider(
                this,
                ((MyApplication) getApplication()).getViewModelFactory()
        ).get(ValoracioProfessorsViewModel.class);
    }

    private void observeViewModel() {
        disposables.add(this.valoracioProfessorsViewModel.getUserById(this.user_id)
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
                valoracioProfessorsViewModel.getProfessorsFromAssignatura(assignatura_id)
                        .doOnSubscribe(disposable -> showLoading())
                        .doOnError(this::showError)
                        .doFinally(this::hideLoading)
                        .subscribe(professors -> {
                            professorsList = new ArrayList<>();
                            for (ProfessorPO professor : professors) {
                                professorsList.add(professor.getId());
                            }
                            Log.d("PROF_DEBUG", "Professors: " + professorsList);
                            professorIterator = professorsList.iterator();
                            initalInitButtonsListeners();
                            Log.d("PROF_DEBUG", "Professors rebuts: " + professors.size());
                            rvProfessorsAdapter.setProfessors(professors);
                        }, this::showError)
        );

        disposables.add(
                valoracioProfessorsViewModel.getPreguntes(TipusValoracio.PROFESSORAT)
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(preguntes -> {
                            llistaPreguntes = new ArrayList<>();
                            for (PreguntaPO pregunta : preguntes) {
                                llistaPreguntes.add(pregunta);
                            }
                            mostrarSeguentProfessor();
                        }, this::showError)
        );

        disposables.add(
                valoracioProfessorsViewModel.getProfessorFromID(professorActual)
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(professor -> {
                            this.nomProfessorActual = professor;
                            Log.d("PROF_DEBUG", "Nom del professor: " + professor);
                        }, this::showError)
        );
    }

    private void mostrarSeguentProfessor() {
        binding.sliderContainer.removeAllViews();
        if (professorIterator.hasNext()) {
            professorActual = professorIterator.next();
            Log.d("PROF_DEBUG", "Professor actual: " + professorActual);


            valoracioProfessorsViewModel.getProfessorFromID(professorActual)
                    .subscribe(nomProfessor -> {
                        // Aquí puedes usar el nombre del profesor
                        nomProfessorActual = nomProfessor;
                    }, throwable -> {
                        // Manejo de errores
                        Log.e("Error", "Error al obtener el nombre del profesor", throwable);
                    });

            TextView zonaNomProfe = new TextView(this);
            zonaNomProfe.setText(this.nomProfessorActual);
            zonaNomProfe.setTextSize(16);



            binding.sliderContainer.addView(zonaNomProfe);

            for (PreguntaPO pregunta : llistaPreguntes) {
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

            initListeners(); // Colors dels sliders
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
            }, Toast.LENGTH_SHORT);// Ajusta el temps del delay segons la durada del Toast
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
        binding.btnEnviarValoracio.setOnClickListener(v -> enviarValoracioProfessorat());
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
        Log.e("ValoracioProfessorActivity", "Error: " + error.getMessage());
    }

    private void showLoading() {
        Log.d("ValoracioProfessorActivity", "Loading started");
    }

    private void hideLoading() {
        Log.d("ValoracioProfessorActivity", "Loading finished");
    }

    private void enviarValoracioProfessorat() {
        boolean comentari_valid = true;
        showLoading();

        List<Completable> completables = new ArrayList<>();

        int sliderNum = 0;
        for (int i = 0; i < binding.sliderContainer.getChildCount(); i++) {
            if (binding.sliderContainer.getChildAt(i) instanceof com.google.android.material.slider.Slider) {
                com.google.android.material.slider.Slider slider = (com.google.android.material.slider.Slider) binding.sliderContainer.getChildAt(i);
                float valoracio = slider.getValue();

                if (sliderNum >= llistaPreguntes.size()) break;
                PreguntaPO pregunta = llistaPreguntes.get(sliderNum++);

                ValoracioNumericaPO valoracioPO = new ValoracioNumericaPO(
                        this.user_id,
                        pregunta.getId(),
                        "PROFESSORAT",
                        valoracio,
                        professorActual,
                        assignatura_id,
                        0
                );

                completables.add(valoracioProfessorsViewModel.guardarValoracio(valoracioPO));
            }
        }

        // Afegim el comentari com un Completable extra
        String comentari = binding.comentarisInput.getText().toString().trim();
        ComentariPO comentariPO = new ComentariPO(
                professorActual,
                getIntent().getStringExtra("ASSIGNATURA_ID"),
                getIntent().getStringExtra("CLIENT_ID"),
                comentari
        );

        comentari_valid = valoracioProfessorsViewModel.comprovaMissatge(comentariPO);

        if(comentari_valid==true){
            Log.d("Comentari", "Comentari valid: " + comentari);
            completables.add(
                    valoracioProfessorsViewModel.ValoracioAmbComentari(comentariPO)
                            .doOnComplete(() -> binding.comentarisInput.setText("")) // ✅ Solo si se ha guardado bien
            );
        }else {
            Log.d("Comentari", "Comentari invalid: " + comentari);
            Toast.makeText(this, "El comentari conté llenguatge groller", Toast.LENGTH_SHORT).show();
            hideLoading();
            return;
        }


        // Execució combinada
        disposables.add(
                Completable.merge(completables)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(
                                () -> {
                                    Toast.makeText(this, "Valoracions enviades correctament", Toast.LENGTH_SHORT).show();
                                    mostrarSeguentProfessor();
                                    hideLoading();
                                },
                                error -> {
                                    Log.e("ValoracioProfessorat", "Error en enviar valoracions", error);
                                    Toast.makeText(this, "Error al enviar les valoracions", Toast.LENGTH_SHORT).show();
                                    hideLoading();
                                }
                        )
        );
    }

}
