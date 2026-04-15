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
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.google.android.material.slider.Slider;

import java.util.ArrayList;
import java.util.List;

import edu.ub.projecte_2ampi.MyApplication;
import edu.ub.projecte_2ampi.R;
import edu.ub.projecte_2ampi.databinding.ActivityValorarAssignaturaBinding;
import edu.ub.projecte_2ampi.presentation.POS.PreguntaPO;
import edu.ub.projecte_2ampi.presentation.POS.ValoracioNumericaPO;
import edu.ub.projecte_2ampi.presentation.ViewModel.ValoracioAssignaturesViewModel;
import edu.ub.projecte_2ampi.presentation.adapters.AssignaturesRecyclerViewAdapter;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

public class ValoracioAssignaturaActivity extends AppCompatActivity {

    private ActivityValorarAssignaturaBinding binding;
    private ValoracioAssignaturesViewModel viewModel;
    private CompositeDisposable disposables = new CompositeDisposable();
    private String idAlumne;
    private String assignaturaId;
    private String coordinadorId;
    private List<Slider> sliders = new ArrayList<>();
    private List<PreguntaPO> preguntasList = new ArrayList<>();
    private AssignaturesRecyclerViewAdapter assignaturesRecyclerViewAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityValorarAssignaturaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Get data from Intent
        this.idAlumne = getIntent().getStringExtra("CLIENT_ID");
        assignaturaId = getIntent().getStringExtra("ASSIGNATURA_ID");

        initViewModel();
        setupCoordinador();

        setupListeners();
        initRecyclerView();

        initListeners();
    }

    private void initViewModel() {
        viewModel = new ViewModelProvider(
                this,
                ((MyApplication) getApplication()).getViewModelFactory())
                .get(ValoracioAssignaturesViewModel.class);
    }

    private void setupCoordinador(){
        disposables.add(this.viewModel.getUserById(this.idAlumne)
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
                viewModel.getCoordinadorDeAssignatura(assignaturaId)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .doOnSubscribe(disposable -> showLoading())
                        .doFinally(this::hideLoading)
                        .subscribe(
                                coordinadors -> {
                                    if (coordinadors != null && !coordinadors.isEmpty()) {
                                        this.coordinadorId = coordinadors.get(0).getId();
                                        setupDynamicSliders();
                                        initListeners();
                                    } else {
                                        Toast.makeText(this, "No coordinador found", Toast.LENGTH_SHORT).show();
                                    }
                                    setupDynamicSliders();
                                    initListeners();
                                },
                                throwable -> {
                                    Log.e("ValoracioAssignatura", "Error loading coordinador: ", throwable);
                                    Toast.makeText(this, "Error loading coordinador", Toast.LENGTH_SHORT).show();
                                }

                        )
        );
    }
    private void setupDynamicSliders() {
        disposables.add(
                viewModel.getPreguntes("ASSIGNATURA")
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .doOnSubscribe(disposable -> showLoading())
                        .doFinally(this::hideLoading)
                        .subscribe(
                                preguntas -> {
                                    this.preguntasList = preguntas;
                                    binding.sliderContainer.removeAllViews();
                                    sliders.clear();

                                    // Section title
                                    TextView tituloSeccion = new TextView(this);
                                    tituloSeccion.setText("Valorar asignatura");
                                    tituloSeccion.setTextSize(16);
                                    tituloSeccion.setTypeface(null, Typeface.BOLD);
                                    tituloSeccion.setTextColor(Color.parseColor("#333333"));
                                    tituloSeccion.setPadding(0, 0, 0, 16);
                                    binding.sliderContainer.addView(tituloSeccion);

                                    for (PreguntaPO pregunta : preguntas) {
                                        // Question TextView
                                        TextView preguntaTextView = new TextView(this);
                                        preguntaTextView.setText(pregunta.getText());
                                        preguntaTextView.setTextSize(16);
                                        preguntaTextView.setTextColor(Color.parseColor("#333333"));
                                        preguntaTextView.setPadding(0, 16, 0, 8);

                                        // Slider
                                        Slider slider = new Slider(this);
                                        slider.setValueFrom(0);
                                        slider.setValueTo(10);
                                        slider.setStepSize(0.1f);
                                        slider.setValue(5);

                                        binding.sliderContainer.addView(preguntaTextView);
                                        binding.sliderContainer.addView(slider);

                                        sliders.add(slider);
                                    }

                                    initListeners();
                                },
                                throwable -> {
                                    Log.e("ValoracioAssignatura", "Error loading questions: ", throwable);
                                    Toast.makeText(this, "Error loading questions", Toast.LENGTH_SHORT).show();
                                }
                        )
        );
    }



    private void setupListeners() {
        binding.btnEnviarValoracio.setOnClickListener(v -> {
            enviarValoracion();

        });

        binding.userInfo.setOnClickListener(v -> {
            Intent intent = new Intent(this, UsuariPerfilActivity.class);
            intent.putExtra("USER_ID", idAlumne);
            startActivity(intent);
        });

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
                intent.putExtra("CLIENT_ID", this.idAlumne);
                startActivity(intent);
            });

            configuracioCuenta.setOnClickListener(x -> {
                popup.dismiss();
                Intent intent = new Intent(this, ConfiguracioActivity.class);
                intent.putExtra("CLIENT_ID", idAlumne);
                startActivity(intent);
            });

            cerrarSesion.setOnClickListener(x -> {
                popup.dismiss();
                // Neteja prefs i torna al Login
                getSharedPreferences("login_prefs", MODE_PRIVATE)
                        .edit().clear().apply();
                Intent intent = new Intent(this, LoginActivity.class);
                intent.putExtra("CLIENT_ID", this.idAlumne);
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

    private void enviarValoracion() {
        showLoading();

        List<Completable> completables = new ArrayList<>();

        for (int i = 0; i < sliders.size(); i++) {
            if (i >= preguntasList.size()) break;

            float valoracio = sliders.get(i).getValue();
            PreguntaPO preguntaPO = preguntasList.get(i);

            ValoracioNumericaPO valoracioPO = new ValoracioNumericaPO(
                    this.idAlumne,
                    preguntaPO.getId(),
                    "ASSIGNATURA",
                    valoracio,
                    this.coordinadorId,
                    this.assignaturaId,
                    0
            );

            completables.add(viewModel.guardarValoracioAssignatura(valoracioPO));
        }

        // Combine all completables and execute them
        disposables.add(
                Completable.merge(completables)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe(
                                () -> {
                                    Toast.makeText(this, "Evaluaciones enviadas correctamente", Toast.LENGTH_SHORT).show();
                                    new Handler().postDelayed(() -> {
                                        Intent resultIntent = new Intent();
                                        resultIntent.putExtra("BUTTON_NAME", getIntent().getStringExtra("BUTTON_NAME")); // devuelve el nombre del botón
                                        setResult(RESULT_OK, resultIntent);
                                        Log.d("Button name", getIntent().getStringExtra("BUTTON_NAME"));
                                        finish();
                                    }, Toast.LENGTH_SHORT);
                                },
                                error -> {
                                    Log.e("ValoracioAssignatura", "Error submitting evaluations", error);
                                    Toast.makeText(this, "Error al enviar evaluaciones", Toast.LENGTH_SHORT).show();
                                    hideLoading();
                                }
                        )
        );
    }

    private void showLoading() {
        binding.btnEnviarValoracio.setEnabled(false);
        binding.btnEnviarValoracio.setText("Enviando...");
    }

    private void hideLoading() {
        binding.btnEnviarValoracio.setEnabled(true);
        binding.btnEnviarValoracio.setText("Enviar valoración");
    }

    private void showError(Throwable error) {
        Log.e("ValoracioAssignaturaActivity", "Error: " + error.getMessage());
    }

    @Override
    protected void onDestroy() {
        disposables.clear();
        super.onDestroy();
    }

    private void initRecyclerView() {
        assignaturesRecyclerViewAdapter = new AssignaturesRecyclerViewAdapter(assignaturaPO -> {
            // Lògica de clic
        });

        binding.professorsRv.setAdapter(assignaturesRecyclerViewAdapter);
        binding.professorsRv.setLayoutManager(new LinearLayoutManager(this));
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
}