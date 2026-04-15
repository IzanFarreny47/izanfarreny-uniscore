package edu.ub.projecte_2ampi.presentation.adapters;

import android.annotation.SuppressLint;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

import edu.ub.projecte_2ampi.MyApplication;
import edu.ub.projecte_2ampi.R;
import edu.ub.projecte_2ampi.features.repository.UserRepository;
import edu.ub.projecte_2ampi.presentation.POS.ComentariPO;
import edu.ub.projecte_2ampi.presentation.POS.ComentariPO;
import edu.ub.projecte_2ampi.presentation.POS.ProfessorPO;
import edu.ub.projecte_2ampi.presentation.ViewModel.UsuariPerfilActivityViewModel;
import io.reactivex.rxjava3.disposables.CompositeDisposable;


public class ComentarisRecyclerViewAdapter extends RecyclerView.Adapter<
        ComentarisRecyclerViewAdapter.ComentarisViewHolder> {

    private List<ComentariPO> ComentariList;

    private final UsuariPerfilActivityViewModel usuariViewModel;
    
    private final CompositeDisposable disposables;
    private final boolean erase;
    private final OnComentarisClickListener onComentarisClickListener;
    private final boolean hasViewModel;
    /**
     * Interface per gestionar els clics a les Comentaris.
     */
    public interface OnComentarisClickListener {
        void onComentarisClick(ComentariPO Comentari);
    }

    /**
     * Constructor de la classe ComentarisRecycleViewAdapter.
     * @param onComentarisClickListener Listener per gestionar els clics a les Comentaris.
     */
    
    public ComentarisRecyclerViewAdapter(UsuariPerfilActivityViewModel usuariViewModel, CompositeDisposable disposables,
                                         ComentarisRecyclerViewAdapter.OnComentarisClickListener onComentarisClickListener, boolean erase) {

        super();
        this.erase = erase;
        this.disposables = disposables;
        
        
        this.usuariViewModel = usuariViewModel;

        if(usuariViewModel != null){
            this.hasViewModel = true;
        }else{
            this.hasViewModel = false;
        }
        this.onComentarisClickListener = onComentarisClickListener;
        this.ComentariList = new ArrayList<>();
        

    }



    /**
     * Filtre per cercar Comentaris.
     */


    /**
     * Actualitza la llista d'Comentaris i notifica el canvi.
     * @param ComentariList Llista d'Comentaris a actualitzar.
     */
    public void setComentarisData(List<ComentariPO> ComentariList) {
        this.ComentariList = ComentariList;

        notifyDataSetChanged();
    }

    /**
     * Crea una nova vista per a l'element de la llista.
     * @param parent Vista pare.
     * @param viewType Tipus de vista.
     * @return Vista creada.
     */
    @NonNull
    @Override
    public ComentarisViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.comentari_rv_item, parent, false);
        return new ComentarisViewHolder(view,
                position -> onComentarisClickListener.onComentarisClick(
                        ComentariList.get(position)));
    }


    /**
     * Assigna els valors a la vista de l'element de la llista.
     * @param holder Vista de l'element.
     * @param position Posició de l'element a la llista.
     */
    @SuppressLint("CheckResult")
    @Override
    public void onBindViewHolder(@NonNull ComentarisViewHolder holder, int position) {
        ComentariPO Comentari = ComentariList.get(position);

        // Verifica que el Comentari no sea nulo
        if (Comentari != null) {
            Log.d("ComentariRecyclerView", "Comentari:" + Comentari.getComentari() + Comentari.getId() + Comentari.getId_alumne() + Comentari.getId_assignatura() +
                    Comentari.getId_professor());

            String alumneId = Comentari.getId_alumne();
            String ComentariText = Comentari.getComentari();
            String assignaturaId = Comentari.getId_assignatura();
            if (hasViewModel) {
                disposables.add(
                        usuariViewModel.getCursUsuariUseCase(alumneId)
                                .subscribe(
                                        curs -> holder.curs.setText("CURS: " + curs),
                                        throwable -> Log.e("Adapter", "Error obtenint curs: " + throwable.getMessage())
                                )
                );


            }else {
                holder.curs.setText("CURS no disponible");
            }
            if (hasViewModel) {
                disposables.add(
                        usuariViewModel.getAssignaturaByUserIdAndAssignaturaId(alumneId, assignaturaId)
                                .subscribe(
                                        assignatura -> holder.assignatura.setText("Assignatura: " + assignatura.getNom()),
                                        throwable -> Log.e("Adapter", "Error obtenint Assignatura: " + throwable.getMessage())
                                )
                );


            }else {
                holder.assignatura.setText("Assignatura no disponible");
            }
            if (hasViewModel) {
                disposables.add(
                        usuariViewModel.getUserById(alumneId)
                                .subscribe(
                                        user -> {
                                            // Set the user name
                                            holder.alumneId.setText(user.getNom() + " " + user.getCognoms());

                                            // Get the URL of the user and load the image using Glide
                                            String imageUrl = user.getUrl_foto();
                                            if (imageUrl != null && !imageUrl.isEmpty()) {
                                                Glide.with(holder.profileImageView.getContext())
                                                        .load(imageUrl)
                                                        .placeholder(R.drawable.mordekaiser)  // Asegúrate de tener este drawable
                                                        .into(holder.profileImageView);
                                            } else {
                                                holder.profileImageView.setImageResource(R.drawable.mordekaiser);  // Imagen por defecto
                                            }
                                        },
                                        throwable -> Log.e("Adapter", "Error obteniendo usuario: " + throwable.getMessage())
                                )
                );
            }else {
                holder.alumneId.setText("Alumne no disponible");
            }


            // Si tienes el texto del comentario, lo mostramos
            if (ComentariText != null) {
                holder.ComentariText.setText(ComentariText);
            } else {
                holder.ComentariText.setText("Comentario no disponible");
            }

            if(erase){
                holder.profileImageView.setVisibility(View.GONE);
                holder.alumneId.setVisibility(View.GONE);


                ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) holder.ComentariText.getLayoutParams();
                params.topMargin = 0;
                holder.ComentariText.setLayoutParams(params);
                holder.ComentariText.setTextSize(16);
            }






        }
    }


    @Override
    public int getItemCount() {
        return (ComentariList == null) ? 0 : ComentariList.size();
    }

    /**
     * Classe interna per gestionar la vista de l'element de la llista d'Comentaris.
     */
    public static class ComentarisViewHolder extends RecyclerView.ViewHolder {
        private final TextView alumneId;
        private final TextView ComentariText;

        private final TextView curs;

        private final TextView assignatura;
        private ImageView profileImageView;

        /**
         * Interface per gestionar els clics a les Comentaris.
         */
        public interface OnComentarisClickListener {
            void onComentarisClick(int position);
        }

        /**
         * Constructor de la classe ComentarisViewHolder.
         * @param itemView Vista de l'element.
         * @param onComentarisClickListener Listener per gestionar els clics a les Comentaris.
         */
        public ComentarisViewHolder(@NonNull View itemView,
                                      OnComentarisClickListener onComentarisClickListener) {
            super(itemView);

            alumneId = itemView.findViewById(R.id.user_name_comentari);
            ComentariText = itemView.findViewById(R.id.comentari_comentari);
            profileImageView = itemView.findViewById(R.id.image_profile_comentari);
            curs = itemView.findViewById(R.id.curs_comentari);
            assignatura = itemView.findViewById(R.id.assignatura_comentari);

            itemView.setOnClickListener(v ->
                    onComentarisClickListener.onComentarisClick(getAdapterPosition()));
        }
    }



}
