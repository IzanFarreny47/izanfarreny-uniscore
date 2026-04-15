package edu.ub.projecte_2ampi.presentation.ui;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import edu.ub.projecte_2ampi.MyApplication;
import edu.ub.projecte_2ampi.R;
import edu.ub.projecte_2ampi.databinding.ActivityRuletaBinding;
import edu.ub.projecte_2ampi.presentation.POS.AssignaturaPO;
import edu.ub.projecte_2ampi.presentation.ViewModel.RuletaAssignaturesViewModel;
import io.reactivex.rxjava3.disposables.CompositeDisposable;


public class RuletaAssignaturesActivity extends AppCompatActivity {
    private ActivityRuletaBinding binding;
    private RuletaAssignaturesViewModel viewModel;
    private String userId;
    private String userStatus;
    private View ruletaContainer;
    private View bola;

    Button btnEasterEgg;
    private float ruletaFinalRotation = 0f;
    private float bolaFinalRotation = 0f;
    private final ArrayList<Integer> nombres = new ArrayList<>(List.of(
            0, 32, 15, 19, 4, 21, 2, 25, 17, 34, 6, 27, 13, 36, 11, 30, 8, 23,
            10, 5, 24, 16, 33, 1, 20, 14, 31, 9, 22, 18, 29, 7, 28, 12, 35, 3, 26
    ));

    private boolean isSpinning = false;
    private List<AssignaturaPO> assignatures;
    private HashMap<String, ArrayList<Integer>> assignaturesMap = new HashMap<>();
    private CompositeDisposable disposables = new CompositeDisposable();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRuletaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ruletaContainer = binding.ruletaContainer;
        bola = binding.bola;
        btnEasterEgg = binding.ee;

        Intent intent = getIntent();
        this.userId = intent.getStringExtra("CLIENT_ID");
        this.userStatus = intent.getStringExtra("CLIENT_STATUS");

        initViewModel();
        observeViewModel();
    }
    private void initViewModel() {
        this.viewModel = new ViewModelProvider(
                this,
                ((MyApplication) getApplication()).getViewModelFactory())
                .get(RuletaAssignaturesViewModel.class);
    }
    private void observeViewModel() {
        disposables.add(
                viewModel.fetchAssignaturesForUser(this.userId)
                        .doOnSubscribe(disposable -> showLoading())
                        .doOnError(this::showError)
                        .subscribe(
                                assignatures -> {
                                            hideLoading();
                                            this.assignatures = assignatures;
                                            createSeccions();
                                            ruletaContainer.setOnClickListener(
                                                    v -> startRotation());


                                    btnEasterEgg.setOnClickListener(v -> {
                                        Intent intent = new Intent(this, SimpleSolitaireActivity.class);
                                        startActivity(intent);
                                    });
                                        },
                                this::showError
                        )
        );
    }
    private void createSeccions() {
        if (assignatures == null || assignatures.isEmpty()) {
            Log.e("RuletaAssignaturesActivity", "No assignatures found");
            return;
        }

        int base = nombres.size() / assignatures.size();
        int extra = nombres.size() % assignatures.size();

        int index = 0;
        for (int i = 0; i < assignatures.size(); i++) {
            int cantidad = base + (i < extra ? 1 : 0);
            ArrayList<Integer> assignaturaNombres = new ArrayList<>(
                    nombres.subList(index, index + cantidad));
            assignaturesMap.put(assignatures.get(i).getNom(), assignaturaNombres);
            index += cantidad;
        }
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
     * Inicia la rotació de la ruleta i la bola.
     */
    private void startRotation() {
        if (isSpinning) return;
        isSpinning = true;

        // Rotació final aleatòria de la ruleta: entre 25 i 37 voltes
        ruletaFinalRotation = 360f * ((int) (Math.random() * 13) + 25);

        // Desfasament aleatori per a la bola
        float bolaRandomOffset = (float) (Math.random() * 360);

        ObjectAnimator rotateRuleta = ObjectAnimator.ofFloat(
                ruletaContainer,
                "rotation",
                0f,
                ruletaFinalRotation
        );
        rotateRuleta.setDuration(5000);
        rotateRuleta.setInterpolator(new AccelerateDecelerateInterpolator());

        // Posició inicial de la bola (a dalt)
        float centerX = ruletaContainer.getWidth() / 2f - bola.getWidth() / 2f;
        float centerY = ruletaContainer.getHeight() / 2f - bola.getHeight() / 2f;
        float initialRadius = 300f;

        bola.setX((float) (centerX + initialRadius * Math.cos(Math.toRadians(0))));
        bola.setY((float) (centerY + initialRadius * Math.sin(Math.toRadians(0))));

        // Animació circular de la bola
        ValueAnimator bolaAnimator = ValueAnimator.ofFloat(0, 1);
        bolaAnimator.setDuration(5000);
        bolaAnimator.setInterpolator(new AccelerateDecelerateInterpolator());

        bolaAnimator.addUpdateListener(animation -> {
            float t = (float) animation.getAnimatedValue();

            // Angle de rotació de la bola amb desacceleració
            float angle = 360f * 10 * (1 - t) + bolaRandomOffset;
            double radians = Math.toRadians(angle);

            float maxRadius = 300f;
            float radius = maxRadius * (1 - 0.30f * t);

            float x = (float) (centerX + radius * Math.cos(radians));
            float y = (float) (centerY + radius * Math.sin(radians));

            bola.setX(x);
            bola.setY(y);
        });

        // Llançar animacions
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(rotateRuleta, bolaAnimator);
        animatorSet.start();

        // Accions al final
        ruletaContainer.postDelayed(() -> {
            isSpinning = false;

            float anglePerNumber = 360f / nombres.size();
            float bolaAngle = (bolaRandomOffset % 360f + 360f) % 360f;
            float ruletaAngle = (ruletaFinalRotation % 360f + 360f) % 360f;

            // L’angle de la ruleta just sota la bola
            float angleRelatiu = (bolaAngle - ruletaAngle + 360f) % 360f;

            int index = (int)(angleRelatiu / anglePerNumber);
            // Existeix un offset de 10 números entre la bola i la ruleta
            int indexCorregit = (index + nombres.size() + 10) % nombres.size();
            int numeroGuanyador = nombres.get(indexCorregit);


            String assignaturaGuanyadora = null;
            for (String nom : assignaturesMap.keySet()) {
                if (assignaturesMap.get(nom).contains(numeroGuanyador)) {
                    assignaturaGuanyadora = nom;
                    break;
                }
            }

            Log.d("Ruleta", "Número guanyador: " + numeroGuanyador + " - Assignatura: " + assignaturaGuanyadora);

            String id = null;
            for (AssignaturaPO assignatura : assignatures) {
                if (assignatura.getNom().equals(assignaturaGuanyadora)) {
                    id = assignatura.getId();
                    break;
                }
            }
            Toast.makeText(this, "Assignatura guanyadora: "
                    + assignaturaGuanyadora, Toast.LENGTH_SHORT).show();

            String finalId = id; // per a l'startActivity
            ruletaContainer.postDelayed(() -> {
                Intent intent;
                if(this.userStatus.equals("estudiant")) {
                    intent = new Intent(this, AssignaturaActivity.class);
                } else {
                    intent = new Intent(this, AssignaturaProfessorActivity.class);
                }
                intent.putExtra("CLIENT_ID", userId);
                intent.putExtra("ASSIGNATURA_ID", finalId);
                startActivity(intent);
                finish();
            }, 3500);
        }, 6700); // Lliurament de resultat després de l'animació
    }


    private void showLoading() {
        Log.d("RuletaAssignaturesActivity", "Loading...");
    }

    private void hideLoading() {
        Log.d("RuletaAssignaturesActivity", "Loading finished");
    }

    private void showError(Throwable error) {
        Log.e("RuletaAssignaturesActivity", "Error: " + error.getMessage());
    }
}
