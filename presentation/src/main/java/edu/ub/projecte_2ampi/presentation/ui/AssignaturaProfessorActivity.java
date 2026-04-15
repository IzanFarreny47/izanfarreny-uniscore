package edu.ub.projecte_2ampi.presentation.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;

import edu.ub.projecte_2ampi.MyApplication;
import edu.ub.projecte_2ampi.R;
import edu.ub.projecte_2ampi.databinding.ActivityAssignaturaProfessorBinding;
import edu.ub.projecte_2ampi.presentation.ViewModel.AssignaturaProfessorViewModel;
import edu.ub.projecte_2ampi.presentation.ViewModel.AssignaturaViewModel;
import edu.ub.projecte_2ampi.presentation.adapters.ProfessorsRecyclerViewAdapter;

import io.reactivex.rxjava3.disposables.CompositeDisposable;

public class AssignaturaProfessorActivity extends AppCompatActivity {
    private ActivityAssignaturaProfessorBinding binding;
    private AssignaturaProfessorViewModel assignaturaViewModel;
    private ProfessorsRecyclerViewAdapter rvProfessorsAdapter;
    private final CompositeDisposable disposables = new CompositeDisposable();
    private String client_name;
    private String client_id;
    private String assignatura_id;
    private String client_URL_photo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAssignaturaProfessorBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Recuperar información del intent
        this.client_id = getIntent().getStringExtra("CLIENT_ID");
        this.assignatura_id = getIntent().getStringExtra("ASSIGNATURA_ID");

        initViewModel();
        observeViewModel();
        initRecyclerView();
    }

    @Override
    protected void onDestroy() {
        disposables.clear();
        super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putParcelable("recycler_state",
                binding.professorsRv.getLayoutManager().onSaveInstanceState());
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        Parcelable state = savedInstanceState.getParcelable("recycler_state");
        if (state != null) {
            binding.professorsRv.getLayoutManager().onRestoreInstanceState(state);
        }
    }

    private void initViewModel() {
        this.assignaturaViewModel = new ViewModelProvider(
                this,
                ((MyApplication) getApplication()).getViewModelFactory())
                .get(AssignaturaProfessorViewModel.class);
    }

    private void observeViewModel() {
        String idAssignatura = this.assignatura_id;

        // Obtener información de la asignatura
        disposables.add(
                assignaturaViewModel.getAssignatura(idAssignatura)
                        .doOnSubscribe(disposable -> showLoading())
                        .doOnError(this::showError)
                        .doFinally(this::hideLoading)
                        .subscribe(assignaturaPO -> {
                            binding.assignaturaNom.setText(assignaturaPO.getNom());
                            binding.assignaturaCredits.setText(assignaturaPO.getCredits() + " Crèdits");
                        })
        );

        // Obtener profesores de la asignatura
        disposables.add(
                assignaturaViewModel.getProfessorsFromAssignatura(idAssignatura)
                        .doOnSubscribe(disposable -> showLoading())
                        .doOnError(this::showError)
                        .doFinally(this::hideLoading)
                        .subscribe(professors -> {
                            rvProfessorsAdapter.setProfessors(professors);
                        })
        );

        // Obtener información del usuario
        disposables.add(
                assignaturaViewModel.getUser(this.client_id)
                        .doOnSubscribe(disposable -> showLoading())
                        .doOnError(this::showError)
                        .doFinally(this::hideLoading)
                        .subscribe(user -> {
                            this.client_name = user.getNom() + " " + user.getCognoms();
                            this.client_URL_photo = user.getUrl_foto();

                            initUserInfo();
                            initMenuListener();
                            loadStatistics(); // Cargar estadísticas
                        })
        );
    }

    private void initRecyclerView() {
        binding.professorsRv.setLayoutManager(new LinearLayoutManager(this,
                LinearLayoutManager.HORIZONTAL, false));

        rvProfessorsAdapter = new ProfessorsRecyclerViewAdapter(professor -> {
            Intent intent = new Intent(this, UsuariPerfilActivity.class);
            intent.putExtra("CLIENT_ID", professor.getId());
            startActivity(intent);
        });

        binding.professorsRv.setAdapter(rvProfessorsAdapter);

        // Configuración del scroll horizontal
        LinearLayoutManager layoutManager = (LinearLayoutManager) binding.professorsRv.getLayoutManager();

        binding.leftArrowBtn.setOnClickListener(v -> {
            int firstVisible = layoutManager.findFirstVisibleItemPosition();
            if (firstVisible > 0) {
                binding.professorsRv.smoothScrollToPosition(firstVisible - 1);
            }
        });

        binding.rightArrowBtn.setOnClickListener(v -> {
            int lastVisible = layoutManager.findLastVisibleItemPosition();
            if (lastVisible < rvProfessorsAdapter.getItemCount() - 1) {
                binding.professorsRv.smoothScrollToPosition(lastVisible + 1);
            }
        });
        binding.btnEstadistiques.setOnClickListener(v -> {
            Intent intent = new Intent(this, EstadistiquesActivity.class);
            intent.putExtra("CLIENT_ID", this.client_id);
            intent.putExtra("ASSIGNATURA_ID", this.assignatura_id);
            intent.putExtra("ASSIGNATURA_NOM", binding.assignaturaNom.getText());
            intent.putExtra("NOM_PROFESSOR", this.client_name);
            startActivity(intent);
        });
    }

    private void initUserInfo() {
        binding.userName.setText(this.client_name);
        Glide.with(this).load(this.client_URL_photo).into(binding.userImage);
    }

    private void initMenuListener() {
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
    }


    private void loadStatistics() {
        // Obtener estadísticas de valoración para la asignatura
        disposables.add(
                assignaturaViewModel.getValoracioMitjaAssignatura(assignatura_id)
                        .doOnSubscribe(disposable -> showLoading())
                        .doOnError(this::showError)
                        .subscribe(
                                mitja -> {
                                    // Maneja la valoración aquí
                                    binding.mediaAssignatura.setText(String.format("%.1f/10", mitja));
                                },
                                throwable -> {
                                    // Aquí manejas el error, por ejemplo mostrando un mensaje al usuario
                                    Log.e("Valoraciones", "Error al obtener valoraciones", throwable);

                                }
                        )
        );

        // Obtener estadísticas de valoración para el profesor actual en esta asignatura
        disposables.add(
                assignaturaViewModel.getValoracioMitjaProfessor(client_id, assignatura_id)
                        .doOnSubscribe(disposable -> showLoading())
                        .doOnError(this::showError)
                        .subscribe(mitja -> {
                            binding.mediaProfessor.setText(String.format("%.1f/10", mitja));
                        },throwable -> {
                                    // Aquí manejas el error, por ejemplo mostrando un mensaje al usuario
                                    Log.e("Valoraciones", "Error al obtener valoraciones", throwable);

                                }

                        )
        );

        // Obtener estadísticas de valoración para las clases
        disposables.add(
                assignaturaViewModel.getValoracioMitjaClasses(assignatura_id)
                        .doOnSubscribe(disposable -> showLoading())
                        .doOnError(this::showError)
                        .subscribe(mitja -> {
                            binding.mediaClasses.setText(String.format("%.1f/10", mitja));
                        },
                                throwable -> {
                                    // Aquí manejas el error, por ejemplo mostrando un mensaje al usuario
                                    Log.e("Valoraciones", "Error al obtener valoraciones", throwable);

                                })
        );

        // Obtener estadísticas de valoración para los métodos de evaluación
        disposables.add(
                assignaturaViewModel.getValoracioMitjaMetodes(assignatura_id)
                        .doOnSubscribe(disposable -> showLoading())
                        .doOnError(this::showError)
                        .subscribe(mitja -> {
                            binding.mediaMetodes.setText(String.format("%.1f/10", mitja));
                        },throwable -> {
                            // Aquí manejas el error, por ejemplo mostrando un mensaje al usuario
                            Log.e("Valoraciones", "Error al obtener valoraciones", throwable);

                        })
        );
    }



    private void showError(Throwable error) {
        Log.e("AssignaturaProfActivity", "Error: " + error.getMessage());
    }

    private void hideLoading() {
        Log.d("AssignaturaProfActivity", "Loading finished");
    }

    private void showLoading() {
        Log.d("AssignaturaProfActivity", "Loading started");
    }
}