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
import edu.ub.projecte_2ampi.presentation.POS.ComentariPO;
import edu.ub.projecte_2ampi.presentation.POS.UsuariPO;
import edu.ub.projecte_2ampi.presentation.adapters.AssignaturesRecyclerViewAdapter;
import edu.ub.projecte_2ampi.presentation.adapters.ComentarisRecyclerViewAdapter;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import edu.ub.projecte_2ampi.presentation.ViewModel.UsuariPerfilActivityViewModel;
public class PerfilProfessorFragment extends Fragment {

    private static final String ARG_USUARI = "usuari";
    private UsuariPO usuari;
    private UsuariPerfilActivityViewModel usuariViewModel;
    private RecyclerView recyclerViewAssignatures;
    private RecyclerView recyclerViewComentaris;
    private AssignaturesRecyclerViewAdapter adapterAssignatura;
    private ComentarisRecyclerViewAdapter adapterComentaris;
    private final CompositeDisposable disposables = new CompositeDisposable();
    private ActivityUsuariPerfilBinding binding;
    public static PerfilProfessorFragment newInstance(UsuariPO usuari) {
        PerfilProfessorFragment fragment = new PerfilProfessorFragment();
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
        View view = inflater.inflate(R.layout.fragment_perfil_professor, container, false);

        TextView nombre = view.findViewById(R.id.textViewNom);
        TextView departament = view.findViewById(R.id.textViewDepartament);
        TextView valoracio = view.findViewById(R.id.textViewValoracioGeneral);
        ImageView pfp = view.findViewById(R.id.imageViewPerfil);

        recyclerViewAssignatures = view.findViewById(R.id.recyclerViewAssignatures);

        recyclerViewComentaris = view.findViewById(R.id.recyclerViewComentaris);

        if (usuari != null) {
            nombre.setText(usuari.getNom() + " " + usuari.getCognoms());


            disposables.add(
                    usuariViewModel.getValoracioProfessor(usuari.getId())
                            .subscribe(
                                    valoracioProfessor -> {

                                        valoracio.setText("Valoració: " + String.format("%.2f ⭐", valoracioProfessor));
                                    },
                                    throwable -> {

                                        valoracio.setText("Valoració no disponible");
                                        throwable.printStackTrace();
                                    }
                            )
            );
            disposables.add(
                    usuariViewModel.getDepartamentProfe(usuari.getId())
                            .subscribe(
                                    departamentProfessor -> {

                                        departament.setText(departamentProfessor);
                                    },
                                    throwable -> {

                                        departament.setText("departament no disponible");
                                        throwable.printStackTrace();
                                    }
                            )
            );

            Glide.with(this)
                    .load(usuari.getUrl_foto())
                    .into(pfp);
            setupRecyclerView();
            fetchAssignatures();
            fetchComentaris();
        } else {
            nombre.setText("Usuari no disponible");
        }


        return view;
    }



    private void setupRecyclerView() {
        adapterAssignatura = new AssignaturesRecyclerViewAdapter(assignatura -> {
            // Aquí podem implementar què passa quan es clica una assignatura (TODO)
        });
        adapterComentaris = new ComentarisRecyclerViewAdapter(usuariViewModel, disposables,
                comentari -> {
                    // Aquí podemos implementar qué pasa cuando se clica una asignatura
                    Log.d("Click", "Comentari clicat: " + comentari.getComentari());
                },false
        );
        recyclerViewAssignatures.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewAssignatures.setAdapter(adapterAssignatura);

        recyclerViewComentaris.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewComentaris.setAdapter(adapterComentaris);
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

    private void fetchComentaris() {
        disposables.add(
                usuariViewModel.getComentarisByProfessor(usuari.getId())
                        .subscribe(
                                comentaris -> {
                                    Log.d("PerfilProfessor", "Comentaris rebuts: " + comentaris.size());

                                    adapterComentaris.setComentarisData(comentaris);

                                },
                                throwable -> {
                                    throwable.printStackTrace();
                                    Log.e("PerfilProfessor", "Error en carregar comentaris", throwable);
                                }
                        )
        );
    }

    @Override
    public void onDestroyView() {
        disposables.clear(); // neteja observables
        super.onDestroyView();
    }
}
