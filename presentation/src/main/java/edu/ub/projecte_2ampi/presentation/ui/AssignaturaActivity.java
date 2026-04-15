package edu.ub.projecte_2ampi.presentation.ui;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.PopupWindow;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;

import edu.ub.projecte_2ampi.MyApplication;
import edu.ub.projecte_2ampi.R;
import edu.ub.projecte_2ampi.databinding.ActivityAssignaturaBinding;
import edu.ub.projecte_2ampi.presentation.ViewModel.AssignaturaViewModel;
import edu.ub.projecte_2ampi.presentation.adapters.ProfessorsRecyclerViewAdapter;

import io.reactivex.rxjava3.disposables.CompositeDisposable;

public class AssignaturaActivity extends AppCompatActivity {
    private ActivityAssignaturaBinding binding;
    private AssignaturaViewModel assignaturaViewModel;
    private ProfessorsRecyclerViewAdapter rvProfessorsAdapter;
    private final CompositeDisposable disposables = new CompositeDisposable();
    private String client_name;
    private String client_id;
    private String assignatura_id;
    private String client_URL_photo;
    private SharedPreferences prefs;
    private String lastButton;

    private ActivityResultLauncher<Intent> activityLauncher;
    /**
     * Inicialitza l'activitat, configura el binding de la vista i recupera la informació del client
     * de l'intent.
     * @param savedInstanceState l'estat anterior de l'activitat, si n'hi ha.
     */
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAssignaturaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        this.lastButton = "";
        // Recuperem la informació del client de l'intent
        this.client_id = getIntent().getStringExtra("CLIENT_ID");
        this.assignatura_id = getIntent().getStringExtra("ASSIGNATURA_ID");
        this.prefs = getSharedPreferences("BotonsPrefs", MODE_PRIVATE);

        initViewModel();
        observeViewModel();
        initRecyclerView();
        setupActivityLauncher();

    }

    /**
     * Destrueix l'activitat i allibera els recursos.
     */
    @Override
    protected void onDestroy() {
        disposables.clear();
        super.onDestroy();
    }

    /**
     * Guarda l'estat del RecyclerView quan l'activitat es pausa.
     * @param outState l'objecte Bundle on es guardarà l'estat
     */
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putParcelable("recycler_state",
                binding.professorsRv.getLayoutManager().onSaveInstanceState());
    }

    /**
     * Restaura l'estat del RecyclerView quan l'activitat es reinicia.
     * @param savedInstanceState l'objecte Bundle que conté l'estat guardat
     */
    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        Parcelable state = savedInstanceState.getParcelable("recycler_state");
        if (state != null) {
            binding.professorsRv.getLayoutManager().onRestoreInstanceState(state);
        }
    }

    /**
     * Inicialitza el ViewModel de l'activitat.
     */
    private void initViewModel() {
        this.assignaturaViewModel = new ViewModelProvider(
                this,
                ((MyApplication) getApplication()).getViewModelFactory())
                .get(AssignaturaViewModel.class);
    }

    /**
     * Observa el ViewModel per actualitzar la vista quan hi ha canvis.
     */
    private void observeViewModel() {
        String idAssignatura = this.assignatura_id;

        disposables.add(
                assignaturaViewModel.getAssignatura(idAssignatura)
                        .doOnSubscribe(disposable -> showLoading())
                        .doOnError(this::showError)
                        .doFinally(this::hideLoading)
                        .subscribe(assignaturaPO -> {
                            binding.assignaturaNom.setText(assignaturaPO.getNom());
                            binding.assignaturaCredits.setText(assignaturaPO.getCredits() + " ECTS");
                        })
        );

        disposables.add(
                assignaturaViewModel.getProfessorsFromAssignatura(idAssignatura)
                        .doOnSubscribe(disposable -> showLoading())
                        .doOnError(this::showError)
                        .doFinally(this::hideLoading)
                        .subscribe(professors -> {
                            Log.d("PROF_DEBUG", "Professors rebuts: " + professors.size());
                            rvProfessorsAdapter.setProfessors(professors);
                        })
        );

        disposables.add(
                assignaturaViewModel.getUser(this.client_id)
                        .doOnSubscribe(disposable -> showLoading())
                        .doOnError(this::showError)
                        .doFinally(this::hideLoading)
                        .subscribe(user -> {
                            this.client_name = user.getNom() + " " + user.getCognoms();
                            this.client_URL_photo = user.getUrl_foto();

                            initUserInfo();
                            initButtonsListeners();
                        })
        );
    }

    /**
     * Inicialitza el RecyclerView de professors.
     */
    private void initRecyclerView() {
        binding.professorsRv.setLayoutManager(new LinearLayoutManager(this,
                LinearLayoutManager.HORIZONTAL, false));

        rvProfessorsAdapter = new ProfessorsRecyclerViewAdapter(professor -> {
            Intent intent = new Intent(AssignaturaActivity.this,
                    UsuariPerfilActivity.class);
            intent.putExtra("CLIENT_ID", professor.getId());
            startActivity(intent);
            Intent intent1 = new Intent(AssignaturaActivity.this,
                    ValoracioProfessorActivity.class);
            intent1.putExtra("NOM_USR", professor.getNom());
        });

        binding.professorsRv.setAdapter(rvProfessorsAdapter);


        // Config del scroll del RecyclerView
        LinearLayoutManager layoutManager =
                (LinearLayoutManager) binding.professorsRv.getLayoutManager();

        // Scroll cap a l'esquerra
        binding.leftArrowBtn.setOnClickListener(v -> {
            int firstVisible = layoutManager.findFirstVisibleItemPosition();
            if (firstVisible > 0) {
                binding.professorsRv.smoothScrollToPosition(firstVisible - 1);
            }
        });

        // Scroll cap a la dreta
        binding.rightArrowBtn.setOnClickListener(v -> {
            int lastVisible = layoutManager.findLastVisibleItemPosition();
            if (lastVisible < rvProfessorsAdapter.getItemCount() - 1) {
                binding.professorsRv.smoothScrollToPosition(lastVisible + 1);
            }
        });
    }

    private void initUserInfo(){
        binding.userName.setText(this.client_name);
        Glide.with(this).load(this.client_URL_photo).into(binding.userImage);
    }

    private void initButtonsListeners() {
        // Leemos el estado de cada botón para este usuario + asignatura
        boolean botonAvalProfessorsDesactivado = prefs.getBoolean("avalProfessorsDesactivat_"
                + client_id + "_" + assignatura_id, false);
        boolean botonAvalMetodesDesactivado = prefs.getBoolean("avalMetodesDesactivat_"
                + client_id + "_" + assignatura_id, false);
        boolean botonAvalAssignaturaDesactivado = prefs.getBoolean("avalAssignaturaDesactivat_"
                + client_id + "_" + assignatura_id, false);
        boolean botonAvalClassesDesactivado = prefs.getBoolean("avalClassesDesactivat_"
                + client_id + "_" + assignatura_id, false);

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
                intent.putExtra("CLIENT_ID", this.client_id);
                startActivity(intent);
            });

            configuracioCuenta.setOnClickListener(x -> {
                popup.dismiss();
                Intent intent = new Intent(this, ConfiguracioActivity.class);
                intent.putExtra("CLIENT_ID", client_id);
                startActivity(intent);
            });

            cerrarSesion.setOnClickListener(x -> {
                popup.dismiss();
                // Neteja prefs i torna al Login
                getSharedPreferences("login_prefs", MODE_PRIVATE)
                        .edit().clear().apply();
                Intent intent = new Intent(this, LoginActivity.class);
                intent.putExtra("CLIENT_ID", this.client_id);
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

        // Listener de classesCV
        if(!botonAvalClassesDesactivado){
            binding.classesCV.setOnClickListener(v -> {
                Intent intent = new Intent(AssignaturaActivity.this, ValoracioClasseActivity.class);
                intent.putExtra("CLIENT_ID", this.client_id);
                intent.putExtra("ASSIGNATURA_ID", this.assignatura_id);
                intent.putExtra("BUTTON_NAME", "classesCV");


                activityLauncher.launch(intent);
            });
        }else{
            binding.classesCV.setClickable(false);
            binding.classesCV.setFocusable(false);
            binding.classesCV.setBackgroundColor(ContextCompat.getColor(this, R.color.grey));
        }

        // Listener para avalProfessorsCV
        if (!botonAvalProfessorsDesactivado) {
            binding.avalProfessorsCV.setOnClickListener(v -> {
                Intent intent = new Intent(AssignaturaActivity.this, ValoracioProfessorActivity.class);
                intent.putExtra("CLIENT_ID", this.client_id);
                intent.putExtra("ASSIGNATURA_ID", this.assignatura_id);
                intent.putExtra("BUTTON_NAME", "avalProfessorsCV");

                activityLauncher.launch(intent);
            });
        } else {
            binding.avalProfessorsCV.setClickable(false);
            binding.avalProfessorsCV.setFocusable(false);
            binding.avalProfessorsCV.setBackgroundColor(ContextCompat.getColor(this, R.color.grey));
        }

        // Listener para avalMetodesCV
        if (!botonAvalMetodesDesactivado) {
            binding.avalMetodesCV.setOnClickListener(v -> {
                Intent intent = new Intent(AssignaturaActivity.this, ValoracioEvaluationMethodActivity.class);
                intent.putExtra("CLIENT_ID", this.client_id);
                intent.putExtra("ASSIGNATURA_ID", this.assignatura_id);
                intent.putExtra("BUTTON_NAME", "avalMetodesCV");


                activityLauncher.launch(intent);
            });
        } else {
            binding.avalMetodesCV.setClickable(false);
            binding.avalMetodesCV.setFocusable(false);
            binding.avalMetodesCV.setCardBackgroundColor(ContextCompat.getColor(this, R.color.grey));
        }

        // Listener para avalAssignaturaCV
        if (!botonAvalAssignaturaDesactivado) {
            binding.avalAssignaturaCV.setOnClickListener(v -> {
                Intent intent = new Intent(AssignaturaActivity.this, ValoracioAssignaturaActivity.class);
                intent.putExtra("CLIENT_ID", this.client_id);
                intent.putExtra("ASSIGNATURA_ID", this.assignatura_id);
                intent.putExtra("BUTTON_NAME", "avalAssignaturaCV");


                activityLauncher.launch(intent);
            });
        } else {
            binding.avalAssignaturaCV.setClickable(false);
            binding.avalAssignaturaCV.setFocusable(false);
            binding.avalAssignaturaCV.setCardBackgroundColor(ContextCompat.getColor(this, R.color.grey));
        }
    }
    private void setupActivityLauncher() {
        this.activityLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        String buttonName = result.getData().getStringExtra("BUTTON_NAME");

                        if (buttonName != null) {
                            handleActivityResult(buttonName);
                        }
                    }
                }
        );
    }
    private void handleActivityResult(String buttonName) {
        SharedPreferences.Editor editor = prefs.edit();
        int grey = ContextCompat.getColor(this, R.color.grey);

        switch (buttonName) {
            case "classesCV":
                editor.putBoolean("avalClassesDesactivat_" + client_id + "_" + assignatura_id, true);
                disableCard(binding.classesCV, grey);
                break;

            case "avalProfessorsCV":
                editor.putBoolean("avalProfessorsDesactivat_" + client_id + "_" + assignatura_id, true);
                disableCard(binding.avalProfessorsCV, grey);
                break;

            case "avalMetodesCV":
                editor.putBoolean("avalMetodesDesactivat_" + client_id + "_" + assignatura_id, true);
                disableCard(binding.avalMetodesCV, grey);
                break;

            case "avalAssignaturaCV":
                editor.putBoolean("avalAssignaturaDesactivat_" + client_id + "_" + assignatura_id, true);
                disableCard(binding.avalAssignaturaCV, grey);
                Log.d("button aval", "confirm");
                break;
        }

        editor.apply();
    }
    private void disableCard(androidx.cardview.widget.CardView card, int color) {
        card.setClickable(false);
        card.setFocusable(false);
        card.setCardBackgroundColor(color);
    }
    /**
     * Mostra un missatge d'error al logcat.
     * @param error l'error a mostrar
     */
    private void showError(Throwable error) {
        Log.e("AssignaturaActivity", "Error: " + error.getMessage());
    }

    /**
     * Mostra un missatge de càrrega al logcat.
     */
    private void hideLoading() {
        Log.d("AssignaturaActivity", "Loading finished");
    }

    /**
     * Mostra un missatge de càrrega al logcat.
     */
    private void showLoading() {
        Log.d("AssignaturaActivity", "Loading started");
    }

}
