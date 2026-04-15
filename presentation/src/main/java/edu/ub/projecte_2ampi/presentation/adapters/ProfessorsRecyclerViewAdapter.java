package edu.ub.projecte_2ampi.presentation.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

import edu.ub.projecte_2ampi.R;
import edu.ub.projecte_2ampi.presentation.POS.ProfessorPO;

public class ProfessorsRecyclerViewAdapter extends RecyclerView.Adapter<
        ProfessorsRecyclerViewAdapter.ProfessorsViewHolder> {
    /* Atributs */
    private List<ProfessorPO> professorsList;
    private final OnProfessorClickListener onProfessorClickListener;

    /**
     * Interface per gestionar els clics.
     */
    public interface OnProfessorClickListener {
        void onClick(ProfessorPO professor);
    }

    /* Constructor */
    /**
     * Constructor de l'adapter.
     */
    public ProfessorsRecyclerViewAdapter(OnProfessorClickListener listener) {
        this.professorsList = new ArrayList<>();
        this.onProfessorClickListener = listener;
    }

    /* Metodes */
    /**
     * Assigna la llista de professors a l'adapter.
     * @param professors Llista de professors.
     */
    public void setProfessors(List<ProfessorPO> professors) {
        this.professorsList = professors;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProfessorsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater
                .from(parent.getContext())
                .inflate(R.layout.professor_rv_item, parent, false);
        return new ProfessorsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProfessorsViewHolder holder, int position) {
        ProfessorPO professor = professorsList.get(position);
        holder.nameText.setText(professor.getNom());
        holder.deptText.setText(professor.getDepartament());

        Glide.with(holder.itemView.getContext())
                .load(professor.getUrl_foto())
                .into(holder.imageView);

        holder.itemView.setOnClickListener(v -> onProfessorClickListener.onClick(professor));
    }

    @Override
    public int getItemCount() {
        return (professorsList == null) ? 0 : professorsList.size();
    }

    public static class ProfessorsViewHolder extends RecyclerView.ViewHolder {
        TextView nameText;
        TextView deptText;
        ImageView imageView;

        public ProfessorsViewHolder(@NonNull View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.professorName);
            deptText = itemView.findViewById(R.id.professorDept);
            imageView = itemView.findViewById(R.id.professorImage);
        }
    }
}
