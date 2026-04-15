package edu.ub.projecte_2ampi.presentation.adapters;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import edu.ub.projecte_2ampi.R;
import edu.ub.projecte_2ampi.presentation.POS.AssignaturaPO;

public class AssignaturesRecyclerViewAdapter extends RecyclerView.Adapter<
        AssignaturesRecyclerViewAdapter.AssignaturesViewHolder> implements Filterable {

    private List<AssignaturaPO> assignaturaList;
    private List<AssignaturaPO> assignaturaListFull;
    private final OnAssigntuaresClickListener onAssigntuaresClickListener;

    /**
     * Interface per gestionar els clics a les assignatures.
     */
    public interface OnAssigntuaresClickListener {
        void onAssigntuaresClick(AssignaturaPO assignatura);
    }

    /**
     * Constructor de la classe AssignaturesRecycleViewAdapter.
     * @param onAssigntuaresClickListener Listener per gestionar els clics a les assignatures.
     */
    public AssignaturesRecyclerViewAdapter(
            OnAssigntuaresClickListener onAssigntuaresClickListener) {

        super();
        this.onAssigntuaresClickListener = onAssigntuaresClickListener;
        this.assignaturaList = new ArrayList<>();
        this.assignaturaListFull = new ArrayList<>();
    }

    @Override
    public Filter getFilter() {
        return assignaturaFilter;
    }

    /**
     * Filtre per cercar assignatures.
     */
    private final Filter assignaturaFilter = new Filter() {
        /**
         * Filtra la llista d'assignatures en funció del text introduït.
         * @param constraint Text a cercar.
         * @return Resultats del filtre.
         */
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<AssignaturaPO> filteredList = new ArrayList<>();
            if (constraint == null || constraint.length() == 0) {
                filteredList.addAll(assignaturaListFull);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();
                for (AssignaturaPO assignatura : assignaturaListFull) {
                    if (assignatura.getNom().toLowerCase().contains(filterPattern)) {
                        filteredList.add(assignatura);
                    }
                }
            }
            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }

        /**
         * Publica els resultats del filtre.
         * @param constraint Text a cercar.
         * @param results Resultats del filtre.
         */
        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            assignaturaList.clear();
            assignaturaList.addAll((List) results.values);
            notifyDataSetChanged();
        }
    };

    /**
     * Actualitza la llista d'assignatures i notifica el canvi.
     * @param assignaturaList Llista d'assignatures a actualitzar.
     */
    public void setAssignaturesData(List<AssignaturaPO> assignaturaList) {
        this.assignaturaList = assignaturaList;
        this.assignaturaListFull = new ArrayList<>(assignaturaList);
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
    public AssignaturesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.assignatura_rv_item, parent, false);
        return new AssignaturesViewHolder(view,
                position -> onAssigntuaresClickListener.onAssigntuaresClick(
                        assignaturaList.get(position)));
    }

    /**
     * Assigna els valors a la vista de l'element de la llista.
     * @param holder Vista de l'element.
     * @param position Posició de l'element a la llista.
     */
    @Override
    public void onBindViewHolder(@NonNull AssignaturesViewHolder holder, int position) {
        AssignaturaPO assignatura = assignaturaList.get(position);
        String assignaturaName = assignatura.getNom();
        String assignaturaCredits = assignatura.getCredits() + " ECTS";

        holder.assignaturaName.setText(assignaturaName);
        holder.assignaturaCredits.setText(assignaturaCredits);
    }

    @Override
    public int getItemCount() {
        return (assignaturaList == null) ? 0 : assignaturaList.size();
    }

    /**
     * Classe interna per gestionar la vista de l'element de la llista d'assignatures.
     */
    public static class AssignaturesViewHolder extends RecyclerView.ViewHolder {
        private final TextView assignaturaName;
        private final TextView assignaturaCredits;

        /**
         * Interface per gestionar els clics a les assignatures.
         */
        public interface OnAssignaturesClickListener {
            void onAssignaturesClick(int position);
        }

        /**
         * Constructor de la classe AssignaturesViewHolder.
         * @param itemView Vista de l'element.
         * @param onAssignaturesClickListener Listener per gestionar els clics a les assignatures.
         */
        public AssignaturesViewHolder(@NonNull View itemView,
                                      OnAssignaturesClickListener onAssignaturesClickListener) {
            super(itemView);

            assignaturaName = itemView.findViewById(R.id.assignaturaName);
            assignaturaCredits = itemView.findViewById(R.id.assignaturaCredits);

            itemView.setOnClickListener(v ->
                    onAssignaturesClickListener.onAssignaturesClick(getAdapterPosition()));
        }
    }
}
