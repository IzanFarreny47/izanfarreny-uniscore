package edu.ub.projecte_2ampi.presentation.ui;

import android.content.Intent;
import android.media.MediaPlayer;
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
import androidx.appcompat.widget.SearchView;

import com.bumptech.glide.Glide;

import edu.ub.projecte_2ampi.MyApplication;
import edu.ub.projecte_2ampi.R;
import edu.ub.projecte_2ampi.databinding.ActivityMainBinding;
import edu.ub.projecte_2ampi.presentation.POS.UsuariPO;
import edu.ub.projecte_2ampi.presentation.ViewModel.MainViewModel;
import edu.ub.projecte_2ampi.presentation.adapters.AssignaturesRecyclerViewAdapter;

import io.reactivex.rxjava3.disposables.CompositeDisposable;

public class MainActivity extends AppCompatActivity {
    /* Attributes */
    private ActivityMainBinding binding;
    private MainViewModel mainViewModel;
    private AssignaturesRecyclerViewAdapter rvAssignaturesAdapter;
    private final CompositeDisposable disposables = new CompositeDisposable();
    private String client_id;
    private String client_name;
    private String client_photo_url;
    private String client_status;
    private String status;

    /**
     * Inicializa l'activitat, configura el binding de la vista i recupera la informació del client
     * de l'intent.
     * @param savedInstanceState l'estat anterior de l'activitat, si n'hi ha.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Inicialitzem l'activitat
        super.onCreate(savedInstanceState);

        // Inicialitzem el binding de la vista
        this.binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(this.binding.getRoot());

        // Recuperem la informació del client de l'intent
        this.client_id = getIntent().getStringExtra("CLIENT_ID");
        this.status = getIntent().getStringExtra("STATUS");

        // Configuració de l'activitat
        initViewModel();
        observeViewModel();
        initRecyclerView();
        initListeners();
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
                binding.recyclerViewAssignatures.getLayoutManager().onSaveInstanceState());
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
            binding.recyclerViewAssignatures.getLayoutManager().onRestoreInstanceState(state);
        }
    }

    /**
     * Inicialitza el ViewModel de l'activitat.
     */
    private void initViewModel(){
        // Inicialitzem el ViewModel
        this.mainViewModel = new ViewModelProvider(
                this,
                ((MyApplication) getApplication()).getViewModelFactory())
                .get(MainViewModel.class);
    }

    /**
     * Observa els canvis en el ViewModel i actualitza la UI en conseqüència.
     */
    private void observeViewModel() {
        disposables.add(
                mainViewModel.fetchUserData(client_id)
                        .doOnSubscribe(disposable -> showLoading())
                        .doOnError(this::showError)
                        .doFinally(this::hideLoading)
                        .subscribe(
                                user ->{
                                    initUiComplements(user);
                                }
                        )
        );

        disposables.add(
                mainViewModel.fetchAssignaturesForUser(client_id)
                        .doOnSubscribe(disposable -> showLoading())
                        .doOnError(this::showError)
                        .subscribe(
                                assignatures ->
                                        rvAssignaturesAdapter.setAssignaturesData(assignatures)
                        )
        );
    }

    /**
     * Inicialitza els listeners del View.
     */
    private void initListeners() {
        binding.searchViewAssignatures.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                rvAssignaturesAdapter.getFilter().filter(newText);
                return false;
            }
        });

        // Listener per al botó de la barra de cerca
        binding.searchViewAssignatures.setOnClickListener(v ->
                binding.searchViewAssignatures.setIconified(false));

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
    /**
     * Mostra un missatge de benvinguda a l'usuari amb una animació fade-out,
     * ajusta el volum de la música de fons i reprodueix un so de benvinguda.
     */
    private void initUiComplements(UsuariPO user) {
        binding.userName.setText(user.getNom() + " " + user.getCognoms());
        client_name = user.getNom() + " " + user.getCognoms();
        client_photo_url = user.getUrl_foto();
        client_status = user.getStatus();

        binding.benvingudaEt.setText("Benvingut/da " + user.getNom() + " " + user.getCognoms() +
                "\n a UniScore!");
        Glide.with(this).load(this.client_photo_url).into(binding.userImage);

        // Listener per al botó de la ruleta
        binding.ruletaFab.setOnClickListener(v -> {
            Toast.makeText(this, "Deixem l'elecció a la sort...",
                    Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, RuletaAssignaturesActivity.class);
            intent.putExtra("CLIENT_ID", this.client_id);
            intent.putExtra("CLIENT_STATUS", this.client_status);
            startActivity(intent);
        });

        // Configuració de MediaPlayer
        MediaPlayer mediaPlayer = MediaPlayer.create(this, R.raw.welcome_sound);
        mediaPlayer.start();
        mediaPlayer.setOnCompletionListener(MediaPlayer::release);


    }

    /**
     * Inicialitza el RecyclerView.
     */
    private void initRecyclerView(){
        binding.recyclerViewAssignatures.setLayoutManager(new LinearLayoutManager(this));

        rvAssignaturesAdapter = new AssignaturesRecyclerViewAdapter(assignatura -> {
            Intent intent;
            if ("professor".equals(this.status)) {
                // Si es profesor, va a la nueva activity de estadísticas
                Log.d("MAIN", "INICIANDO AssignaturaProfessorActivity");
                intent = new Intent(this, AssignaturaProfessorActivity.class);
                intent.putExtra("ASSIGNATURA_ID", assignatura.getId());
                intent.putExtra("CLIENT_ID", client_id);

                startActivity(intent);
            } else if ("estudiant".equals(this.status)){
                // Si es alumno, va a la activity normal de asignatura
                intent = new Intent(this, AssignaturaActivity.class);
                intent.putExtra("ASSIGNATURA_ID", assignatura.getId());
                intent.putExtra("CLIENT_ID", client_id);

                startActivity(intent);
            }Log.e("Putada", "status:" + this.status);

        });

        binding.recyclerViewAssignatures.setAdapter(rvAssignaturesAdapter);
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