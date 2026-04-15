package edu.ub.projecte_2ampi.presentation.ui.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import edu.ub.projecte_2ampi.MyApplication;
import edu.ub.projecte_2ampi.R;
import edu.ub.projecte_2ampi.databinding.ActivityUsuariPerfilBinding;
import edu.ub.projecte_2ampi.presentation.POS.UsuariPO;
import edu.ub.projecte_2ampi.presentation.ViewModel.UsuariPerfilActivityViewModel;
import edu.ub.projecte_2ampi.presentation.adapters.AssignaturesRecyclerViewAdapter;
import edu.ub.projecte_2ampi.presentation.adapters.ComentarisRecyclerViewAdapter;
import io.reactivex.rxjava3.core.SingleObserver;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.disposables.Disposable;

public class PerfilAlumneFragment extends Fragment {

    private static final String ARG_USUARI = "usuari";
    private UsuariPO usuari;
    private RecyclerView recyclerViewAssignatures;
    private RecyclerView recyclerViewComentaris;
    private AssignaturesRecyclerViewAdapter adapterAssignatura;
    private ComentarisRecyclerViewAdapter adapterComentaris;
    private ActivityUsuariPerfilBinding binding;
    private final CompositeDisposable disposables = new CompositeDisposable();
    private UsuariPerfilActivityViewModel usuariViewModel;
    public static PerfilAlumneFragment newInstance(UsuariPO usuari) {
        PerfilAlumneFragment fragment = new PerfilAlumneFragment();
        Bundle args = new Bundle();
        args.putParcelable(ARG_USUARI, usuari);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            usuari = getArguments().getParcelable(ARG_USUARI);
        }
        this.binding = ActivityUsuariPerfilBinding.inflate(getLayoutInflater());

        usuariViewModel = new ViewModelProvider(
                this,
                ((MyApplication) requireActivity().getApplication()).getViewModelFactory()
        ).get(UsuariPerfilActivityViewModel.class);

    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_perfil_alumne, container, false);

        TextView nombre = view.findViewById(R.id.textViewNom);
        TextView data = view.findViewById(R.id.data);
        ImageView pfp = view.findViewById(R.id.imageViewPerfil);
        recyclerViewAssignatures = view.findViewById(R.id.recyclerViewAssignatures);
        recyclerViewComentaris = view.findViewById(R.id.recyclerViewComentaris);
        TextView curs = view.findViewById(R.id.textViewCurs);
        Glide.with(this)
                .load(usuari.getUrl_foto())
                .into(pfp);
        Log.d("PerfilFragment", "Usuari ID: " + usuari.getId());
        if (usuari != null) {
            nombre.setText(usuari.getNom() + " " + usuari.getCognoms());
            data.setText("Data de naxiement: " + usuari.getData_naixement());


            setupRecyclerView();
            fetchAssignatures();
            fetchComentaris();
            usuariViewModel.getCursUsuariUseCase(usuari.getId())
                    .subscribe(new SingleObserver<Integer>() {
                        @Override
                        public void onSubscribe(Disposable d) {
                            // Opcional: puedes guardar el Disposable si necesitas cancelarlo
                        }

                        @Override
                        public void onSuccess(Integer cursObtingut) {
                            curs.setText("Actualment cursant: " + cursObtingut);
                        }

                        @Override
                        public void onError(Throwable e) {
                            Log.e("PerfilFragment", "Error al obtenir el curs", e);
                            curs.setText("Curs no disponible");
                        }
                    });

            curs.setText(usuari.getData_naixement());

        } else {
            nombre.setText("Usuari no disponible");
        }

        return view;
    }
    private void fetchAssignatures() {
        disposables.add(
                usuariViewModel.fetchAssignaturesForUser(usuari.getId())
                        .subscribe(
                                assignatures -> adapterAssignatura.setAssignaturesData(assignatures),
                                throwable -> throwable.printStackTrace()
                        )
        );
    }

    private void setupRecyclerView() {
        adapterAssignatura = new AssignaturesRecyclerViewAdapter(assignatura -> {
            // Aquí pots implementar què passa quan es clica una assignatura (TODO)
        });
        adapterComentaris = new ComentarisRecyclerViewAdapter(usuariViewModel, disposables,
                comentari -> {
                    // Aquí podemos implementar qué pasa cuando se clica una asignatura
                    Log.d("Click", "Comentari clicat: " + comentari.getComentari());
                },true
        );

        recyclerViewAssignatures.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewAssignatures.setAdapter(adapterAssignatura);

        recyclerViewComentaris.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewComentaris.setAdapter(adapterComentaris);

    }
    private void fetchComentaris() {
        disposables.add(
                usuariViewModel.getComentarisByAlumne(usuari.getId())
                        .subscribe(
                                comentaris -> {
                                    Log.d("Perfil Alumne", "Comentaris rebuts: " + comentaris.size());

                                    adapterComentaris.setComentarisData(comentaris);

                                },
                                throwable -> {
                                    throwable.printStackTrace();
                                    Log.e("PerfilProfessor", "Error en carregar comentaris", throwable);
                                }
                        )
        );
    }

}